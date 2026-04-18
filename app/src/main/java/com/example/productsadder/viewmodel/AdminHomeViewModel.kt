package com.example.productsadder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class Statistik(
    val jumlahPesanan: Int = 0,
    val jumlahProduk: Int = 0,
    val jumlahUser: Int = 0
)

@HiltViewModel
class AdminHomeViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _statistik = MutableStateFlow(Statistik())
    val statistik: StateFlow<Statistik> = _statistik

    private val _dataChart = MutableStateFlow<Map<String, Int>>(emptyMap())
    val dataChart: StateFlow<Map<String, Int>> = _dataChart

    fun fetchStatistikHariIni() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            var jumlahPesanan = 0
            var jumlahProduk = 0
            var jumlahUser = 0

            val orderSnapshot = firestore.collection("orders")
                .whereEqualTo("orderStatus", "completed")
                .get().await()

            orderSnapshot.documents.forEach { doc ->
                val dateStr = doc.getString("date")
                if (dateStr == today) {
                    jumlahPesanan++
                    val products = doc.get("products") as? List<*> ?: emptyList<Any>()
                    jumlahProduk += products.size
                }
            }

            val userSnapshot = firestore.collection("user").get().await()
            userSnapshot.documents.forEach { doc ->
                val timestamp = doc.getDate("createdAt")
                if (timestamp != null) {
                    val formatted = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(timestamp)
                    if (formatted == today) {
                        jumlahUser++
                    }
                }
            }

            _statistik.emit(Statistik(jumlahPesanan, jumlahProduk, jumlahUser))
        }
    }

    fun fetchProdukTerjualMingguan() {
        viewModelScope.launch {
            val result = mutableMapOf<String, Int>()
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }

            val snapshot = firestore.collection("orders")
                .whereEqualTo("orderStatus", "completed")
                .get().await()

            for (doc in snapshot.documents) {
                val dateStr = doc.getString("date")
                val productList = doc.get("products") as? List<Map<String, Any>> ?: continue

                if (dateStr != null) {
                    val date = sdf.parse(dateStr)
                    if (date != null && !date.before(startDate.time)) {
                        val key = sdf.format(date)
                        val jumlahProduk = productList.sumOf {
                            (it["quantity"] as? Long)?.toInt() ?: 1
                        }
                        val current = if (result.containsKey(key)) result[key]!! else 0
                        result[key] = current + jumlahProduk
                    }
                }
            }

            // Pastikan tetap tampil 7 hari meskipun 0
            for (i in 0..6) {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -i) }
                val key = sdf.format(cal.time)
                if (!result.containsKey(key)) {
                    result[key] = 0
                }
            }

            _dataChart.emit(result.toSortedMap())
        }
    }

}

package com.example.productsadder.viewmodel

import androidx.lifecycle.ViewModel
import com.example.productsadder.models.Order
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class KelolaPesananViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _pesananList = MutableStateFlow<List<Order>>(emptyList())
    val pesananList: StateFlow<List<Order>> = _pesananList

    private var allOrders: List<Order> = emptyList()

    fun getAllOrders() {
        firestore.collection("orders")
            .get()
            .addOnSuccessListener { snapshot ->
                allOrders = snapshot.toObjects(Order::class.java)
                _pesananList.value = allOrders
            }
    }

    fun filterOrdersByStatus(status: String) {
        _pesananList.value = if (status == "Semua") allOrders
        else allOrders.filter { it.orderStatus == status }
    }

    fun deleteOrder(orderId: String) {
        firestore.collection("orders").document(orderId)
            .delete()
            .addOnSuccessListener {
                getAllOrders() // Refresh list
            }
    }
}

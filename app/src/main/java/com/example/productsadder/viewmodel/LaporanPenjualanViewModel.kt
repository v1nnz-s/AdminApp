package com.example.productsadder.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsadder.models.Order
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class LaporanPenjualanViewModel @Inject constructor() : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _allOrders = mutableListOf<Order>()

    private val _filteredOrders = MutableLiveData<List<Order>>()
    val filteredOrders: LiveData<List<Order>> = _filteredOrders

    private val _totalRevenue = MutableLiveData<Double>()
    val totalRevenue: LiveData<Double> = _totalRevenue

    private val _totalOrders = MutableLiveData<Int>()
    val totalOrders: LiveData<Int> = _totalOrders

    fun loadAllOrders() {
        viewModelScope.launch {
            db.collection("orders")
                .whereEqualTo("orderStatus", "completed")
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener { result ->
                    _allOrders.clear()
                    var revenue = 0.0
                    for (doc in result) {
                        val order = doc.toObject(Order::class.java)
                        _allOrders.add(order)
                        revenue += order.totalPrice
                    }
                    _filteredOrders.value = _allOrders
                    _totalRevenue.value = revenue
                    _totalOrders.value = _allOrders.size
                }
        }
    }

    fun filterOrdersByDate(date: Date) {
        val sdf = java.text.SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val target = sdf.format(date)
        val filtered = _allOrders.filter {
            sdf.format(it.date) == target
        }
        _filteredOrders.value = filtered
        _totalRevenue.value = filtered.sumOf { it.totalPrice }
        _totalOrders.value = filtered.size
    }
}

package com.example.productsadder.models

import java.util.*

data class Pesanan(
    val id: String,
    val orderId: String,
    val userId: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val shippingAddress: String,
    val items: List<Map<String, Any>>,
    val totalAmount: Double,
    var status: String,
    val orderDate: Date,
    val notes: String
)
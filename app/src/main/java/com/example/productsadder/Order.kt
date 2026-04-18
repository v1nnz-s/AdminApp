package com.example.productsadder

import com.example.productsadder.models.Order
import java.util.Collections.emptyList

data class Order(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val items: List<Order> = emptyList(),
    val totalAmount: Double = 0.0,
    val status: String = "pending", // pending, processing, shipped, delivered, cancelled
    val orderDate: Long = System.currentTimeMillis(),
    val shippingAddress: String = ""
)
package com.example.productsadder

data class ProductSales(
    val productId: String = "",
    val productName: String = "",
    val totalSold: Int = 0,
    val totalRevenue: Double = 0.0
)
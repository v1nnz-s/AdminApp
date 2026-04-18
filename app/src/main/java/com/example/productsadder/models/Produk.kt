package com.example.productsadder.models

data class Produk(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val offerPercentage: Int = 0,
    val images: List<String> = emptyList(),
    val category: String = "",
    val colors: List<String> = emptyList(),
    val sizes: List<String>? = null
)

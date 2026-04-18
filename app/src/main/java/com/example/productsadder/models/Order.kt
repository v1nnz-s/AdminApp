package com.example.productsadder.models

import com.example.jayaabadi.data.CartProduct
import java.text.SimpleDateFormat
import java.util.*

data class Order(
    val orderId: Long = 0L,
    val totalPrice: Double = 0.0,
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()),
    val orderStatus: String = "",
    val products: List<CartProduct> = emptyList(),
    val address: Address = Address(),
    var firebaseId: String = ""
)

data class Address(
    val name: String = "",
)

package com.example.productsadder.models

data class User(
    var uid: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val imagePath: String = ""
) {
    val fullName: String
        get() = "$firstName $lastName"
}

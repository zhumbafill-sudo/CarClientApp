package com.example.myapplication

data class Customer(
    val customerID: Int = 0,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val province: String? = null
)
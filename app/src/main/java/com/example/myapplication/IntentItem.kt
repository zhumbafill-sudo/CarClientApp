package com.example.myapplication

data class IntentItem(
    val intentID: Int,
    val customerID: Int,
    val customerName: String = "",
    val carID: Int,
    val carName: String,
    val intentDate: String,
    val status: String
)

data class IntentRequest(
    val customerID: Int,
    val carID: Int
)
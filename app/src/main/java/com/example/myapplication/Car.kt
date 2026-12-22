package com.example.myapplication

data class Car(
    val carID: Int = 0,
    val brand: String,
    val model: String,
    val color: String? = null,
    val price: Double = 0.0,
    val stock: Int = 0
)
package com.example.myapplication

data class User(
    val userID: Int,
    val login: String,
    val role: String,
    val customerID: Int? = null,
    val customerName: String? = null,
    val fullName: String? = null
)

data class LoginRequest(
    val login: String,
    val password: String
)

data class RegisterRequest(
    val login: String,
    val password: String,
    val role: String,
    val fullName: String,
    val phone: String? = null,
    val email: String? = null,
    val province: String? = null
)
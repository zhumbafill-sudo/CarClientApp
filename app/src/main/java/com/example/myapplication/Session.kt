package com.example.myapplication

import android.content.Context

object Session {
    var currentUser: User? = null

    fun save(context: Context, user: User) {
        currentUser = user
        val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("userID", user.userID)
            .putString("login", user.login)
            .putString("role", user.role)
            .putInt("customerID", user.customerID ?: -1)
            .putString("customerName", user.customerName)
            .putString("fullName", user.fullName)
            .apply()
    }

    fun load(context: Context): User? {
        val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        val login = prefs.getString("login", null) ?: return null
        val user = User(
            userID = prefs.getInt("userID", 0),
            login = login,
            role = prefs.getString("role", "customer")!!,
            customerID = prefs.getInt("customerID", -1).takeIf { it != -1 },
            customerName = prefs.getString("customerName", null),
            fullName = prefs.getString("fullName", null)
        )
        currentUser = user
        return user
    }

    fun clear(context: Context) {
        currentUser = null
        context.getSharedPreferences("session", Context.MODE_PRIVATE).edit().clear().apply()
    }
}
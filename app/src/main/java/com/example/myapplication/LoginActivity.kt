package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.LoginRequest
import com.example.myapplication.RetrofitInstance
import com.example.myapplication.Session
import com.example.myapplication.User
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        title = "Вход"

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvHint = findViewById<TextView>(R.id.tvHint)

        // Подсказка с тестовыми данными (можно убрать на защите)
        tvHint.text = "Тест: manager1 / 12345 (сотрудник)\n" +
                "Тест: client1 / 12345 (покупатель)"

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val user = RetrofitInstance.api.login(LoginRequest(login, password))
                    Session.save(this@LoginActivity, user)
                    Toast.makeText(
                        this@LoginActivity,
                        "Добро пожаловать, ${user.fullName ?: user.customerName ?: user.login}",
                        Toast.LENGTH_SHORT
                    ).show()
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } catch (e: HttpException) {
                    val body = e.response()?.errorBody()?.string()
                    Toast.makeText(this@LoginActivity, "Ошибка: $body", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this@LoginActivity, "Ошибка входа: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
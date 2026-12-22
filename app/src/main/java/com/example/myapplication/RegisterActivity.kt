package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import com.example.myapplication.RegisterRequest
import com.example.myapplication.RetrofitInstance
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        title = "Регистрация"

        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val rbCustomer = findViewById<RadioButton>(R.id.rbCustomer)
        val rbEmployee = findViewById<RadioButton>(R.id.rbEmployee)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etProvince = findViewById<EditText>(R.id.etProvince)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBack = findViewById<Button>(R.id.btnBackToLogin)

        // Для сотрудника поля клиента (телефон/email/регион) не нужны
        fun updateFieldsVisibility() {
            val isCustomer = rbCustomer.isChecked
            val vis = if (isCustomer) View.VISIBLE else View.GONE
            etPhone.visibility = vis
            etEmail.visibility = vis
            etProvince.visibility = vis
        }
        rgRole.setOnCheckedChangeListener { _, _ -> updateFieldsVisibility() }
        updateFieldsVisibility()

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString()

            if (fullName.isEmpty() || login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните ФИО, логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = if (rbEmployee.isChecked) "employee" else "customer"

            val req = RegisterRequest(
                login = login,
                password = password,
                role = role,
                fullName = fullName,
                phone = etPhone.text.toString().ifBlank { null },
                email = etEmail.text.toString().ifBlank { null },
                province = etProvince.text.toString().ifBlank { null }
            )

            lifecycleScope.launch {
                try {
                    RetrofitInstance.api.register(req)
                    Toast.makeText(this@RegisterActivity, "Регистрация успешна", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: HttpException) {
                    val body = e.response()?.errorBody()?.string()
                    Toast.makeText(this@RegisterActivity, "Ошибка 400: $body", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this@RegisterActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        btnBack.setOnClickListener { finish() }
    }
}
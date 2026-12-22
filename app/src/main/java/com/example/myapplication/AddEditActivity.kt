package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import com.example.myapplication.Customer
import com.example.myapplication.RetrofitInstance
import kotlinx.coroutines.launch

class AddEditActivity : AppCompatActivity() {

    private var editId: Int = 0  // 0 = добавление, >0 = редактирование

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etProvince = findViewById<EditText>(R.id.etProvince)
        val btnSave = findViewById<Button>(R.id.btnSave)

        editId = intent.getIntExtra("customerID", 0)
        if (editId != 0) {
            title = "Редактирование клиента"
            etName.setText(intent.getStringExtra("name") ?: "")
            etPhone.setText(intent.getStringExtra("phone") ?: "")
            etEmail.setText(intent.getStringExtra("email") ?: "")
            etProvince.setText(intent.getStringExtra("province") ?: "")
        } else {
            title = "Новый клиент"
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val customer = Customer(
                customerID = editId,
                name = name,
                phone = etPhone.text.toString().ifBlank { null },
                email = etEmail.text.toString().ifBlank { null },
                province = etProvince.text.toString().ifBlank { null }
            )

            lifecycleScope.launch {
                try {
                    if (editId == 0) {
                        val created = RetrofitInstance.api.createCustomer(customer)
                        Toast.makeText(
                            this@AddEditActivity,
                            "Клиент добавлен.\nЛогин: client${created.customerID}\nПароль: 12345",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        RetrofitInstance.api.updateCustomer(editId, customer)
                        Toast.makeText(this@AddEditActivity, "Сохранено", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@AddEditActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
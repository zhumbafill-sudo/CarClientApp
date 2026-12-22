package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import com.example.myapplication.Car
import com.example.myapplication.RetrofitInstance
import kotlinx.coroutines.launch

class AddEditCarActivity : AppCompatActivity() {

    private var editId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_car)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val etBrand = findViewById<EditText>(R.id.etBrand)
        val etModel = findViewById<EditText>(R.id.etModel)
        val etColor = findViewById<EditText>(R.id.etColor)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etStock = findViewById<EditText>(R.id.etStock)
        val btnSave = findViewById<Button>(R.id.btnSave)

        editId = intent.getIntExtra("carID", 0)
        if (editId != 0) {
            title = "Редактирование автомобиля"
            etBrand.setText(intent.getStringExtra("brand") ?: "")
            etModel.setText(intent.getStringExtra("model") ?: "")
            etColor.setText(intent.getStringExtra("color") ?: "")
            etPrice.setText(intent.getDoubleExtra("price", 0.0).toString())
            etStock.setText(intent.getIntExtra("stock", 0).toString())
        } else {
            title = "Новый автомобиль"
        }

        btnSave.setOnClickListener {
            val brand = etBrand.text.toString().trim()
            val model = etModel.text.toString().trim()
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
            val stock = etStock.text.toString().toIntOrNull() ?: 0

            if (brand.isEmpty() || model.isEmpty()) {
                Toast.makeText(this, "Введите марку и модель", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val car = Car(
                carID = editId,
                brand = brand,
                model = model,
                color = etColor.text.toString().ifBlank { null },
                price = price,
                stock = stock
            )

            lifecycleScope.launch {
                try {
                    if (editId == 0) {
                        RetrofitInstance.api.createCar(car)
                    } else {
                        RetrofitInstance.api.updateCar(editId, car)
                    }
                    Toast.makeText(this@AddEditCarActivity, "Сохранено", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@AddEditCarActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
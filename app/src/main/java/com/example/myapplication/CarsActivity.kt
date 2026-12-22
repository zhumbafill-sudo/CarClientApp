package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.Car
import com.example.myapplication.RetrofitInstance
import com.example.myapplication.Session
import kotlinx.coroutines.launch

class CarsActivity : AppCompatActivity() {

    private lateinit var adapter: CarAdapter
    private lateinit var tvEmpty: TextView
    private lateinit var etBrandFilter: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cars)
        title = "Автомобили"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val user = Session.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tvEmpty = findViewById(R.id.tvEmpty)
        etBrandFilter = findViewById(R.id.etBrandFilter)

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)

        // Адаптер: клик — оформить заявку, долгий клик — меню сотрудника
        adapter = CarAdapter(
            onClick = { car ->
                if (user.role == "customer") {
                    // Покупатель оформляет заявку на выбранный автомобиль
                    val intent = Intent(this, CreateIntentActivity::class.java).apply {
                        putExtra("carID", car.carID)
                        putExtra("carName", "${car.brand} ${car.model}")
                    }
                    startActivity(intent)
                } else {
                    // Сотрудник: короткий клик тоже открывает оформление заявки на клиента
                    val intent = Intent(this, CreateIntentActivity::class.java).apply {
                        putExtra("carID", car.carID)
                        putExtra("carName", "${car.brand} ${car.model}")
                    }
                    startActivity(intent)
                }
            },
            onLongClick = { car ->
                if (Session.currentUser?.role == "employee") {
                    showCarActionsDialog(car)
                }
            }
        )
        rv.adapter = adapter

        // Кнопка добавления — только для сотрудника
        val btnAdd = findViewById<Button>(R.id.btnAddCar)
        if (user.role == "employee") {
            btnAdd.visibility = View.VISIBLE
            btnAdd.setOnClickListener {
                startActivity(Intent(this, AddEditCarActivity::class.java))
            }
        } else {
            btnAdd.visibility = View.GONE
        }

        // Фильтр по марке
        etBrandFilter.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                loadCars(s?.toString()?.trim() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        findViewById<Button>(R.id.btnRefresh).setOnClickListener {
            loadCars(etBrandFilter.text.toString().trim())
        }

        loadCars("")
    }

    private fun loadCars(brand: String) {
        tvEmpty.text = getString(R.string.loading)
        tvEmpty.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val list = if (brand.isBlank()) {
                    RetrofitInstance.api.getCars()
                } else {
                    RetrofitInstance.api.getCarsByBrand(brand)
                }
                adapter.update(list)
                if (list.isEmpty()) {
                    tvEmpty.text = "Автомобили не найдены"
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                tvEmpty.text = "Ошибка: ${e.message}"
                tvEmpty.visibility = View.VISIBLE
                Toast.makeText(this@CarsActivity, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCarActionsDialog(car: Car) {
        val items = arrayOf("Редактировать", "Удалить")
        AlertDialog.Builder(this)
            .setTitle("${car.brand} ${car.model}")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        val intent = Intent(this, AddEditCarActivity::class.java).apply {
                            putExtra("carID", car.carID)
                            putExtra("brand", car.brand)
                            putExtra("model", car.model)
                            putExtra("color", car.color)
                            putExtra("price", car.price)
                            putExtra("stock", car.stock)
                        }
                        startActivity(intent)
                    }
                    1 -> showDeleteDialog(car)
                }
            }
            .show()
    }

    private fun showDeleteDialog(car: Car) {
        AlertDialog.Builder(this)
            .setTitle("Удалить автомобиль?")
            .setMessage("${car.brand} ${car.model}")
            .setPositiveButton("Да") { _, _ -> deleteCar(car.carID) }
            .setNegativeButton("Нет", null)
            .show()
    }

    private fun deleteCar(id: Int) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.deleteCar(id)
                Toast.makeText(this@CarsActivity, "Автомобиль удалён", Toast.LENGTH_SHORT).show()
                loadCars(etBrandFilter.text.toString().trim())
            } catch (e: Exception) {
                Toast.makeText(this@CarsActivity, "Ошибка удаления: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
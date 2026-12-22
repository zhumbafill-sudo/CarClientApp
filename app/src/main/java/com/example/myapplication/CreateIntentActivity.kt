package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import com.example.myapplication.Customer
import com.example.myapplication.IntentRequest
import com.example.myapplication.RetrofitInstance
import com.example.myapplication.Session
import kotlinx.coroutines.launch

class CreateIntentActivity : AppCompatActivity() {

    private var carID: Int = 0
    private var customers: List<Customer> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_intent)
        title = "Оформить заявку"

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Данные об автомобиле из CarsActivity
        carID = intent.getIntExtra("carID", 0)
        val carName = intent.getStringExtra("carName") ?: ""

        val tvCarLabel = findViewById<TextView>(R.id.tvCarLabel)
        val spinner = findViewById<Spinner>(R.id.spinnerCustomer)
        val btnCreate = findViewById<Button>(R.id.btnCreateIntent)

        val user = Session.currentUser
        if (user == null) {
            Toast.makeText(this, "Сессия истекла, войдите снова", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (user.role == "employee") {
            // Сотрудник: показывает авто и выбирает клиента из списка
            tvCarLabel.text = "Автомобиль: $carName"
            spinner.visibility = View.VISIBLE

            loadCustomers(spinner)

            btnCreate.setOnClickListener {
                if (customers.isEmpty()) {
                    Toast.makeText(this, "Нет клиентов для оформления заявки", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val customer = customers[spinner.selectedItemPosition]
                createIntent(customer.customerID)
            }
        } else {
            // Покупатель: заявка от своего имени, выбор клиента не нужен
            val displayName = user.customerName ?: user.login
            tvCarLabel.text = "Автомобиль: $carName\nПокупатель: $displayName"
            spinner.visibility = View.GONE

            btnCreate.setOnClickListener {
                val cid = user.customerID
                if (cid == null) {
                    Toast.makeText(this, "Профиль покупателя не привязан к клиенту", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                createIntent(cid)
            }
        }
    }

    private fun loadCustomers(spinner: Spinner) {
        lifecycleScope.launch {
            try {
                customers = RetrofitInstance.api.getCustomers()
                val names = customers.map { "${it.name} (${it.province ?: "—"})" }
                spinner.adapter = ArrayAdapter(
                    this@CreateIntentActivity,
                    android.R.layout.simple_spinner_item,
                    names
                ).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@CreateIntentActivity,
                    "Ошибка загрузки клиентов: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun createIntent(customerID: Int) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.createIntent(IntentRequest(customerID, carID))
                Toast.makeText(this@CreateIntentActivity, "Заявка создана", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@CreateIntentActivity,
                    "Ошибка создания заявки: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
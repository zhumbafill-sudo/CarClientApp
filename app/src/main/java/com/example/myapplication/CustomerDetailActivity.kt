package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.RetrofitInstance
import kotlinx.coroutines.launch

class CustomerDetailActivity : AppCompatActivity() {

    private lateinit var adapter: CustomerIntentAdapter
    private lateinit var tvNoIntents: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_detail)
        title = "Карточка клиента"

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val customerID = intent.getIntExtra("customerID", 0)
        val name = intent.getStringExtra("name") ?: ""
        val phone = intent.getStringExtra("phone") ?: "—"
        val email = intent.getStringExtra("email") ?: "—"
        val province = intent.getStringExtra("province") ?: "—"

        findViewById<TextView>(R.id.tvCustomerName).text = name
        findViewById<TextView>(R.id.tvCustomerPhone).text = "Телефон: $phone"
        findViewById<TextView>(R.id.tvCustomerEmail).text = "Email: $email"
        findViewById<TextView>(R.id.tvCustomerProvince).text = "Регион: $province"

        tvNoIntents = findViewById(R.id.tvNoIntents)
        val rv = findViewById<RecyclerView>(R.id.rvIntents)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = CustomerIntentAdapter()
        rv.adapter = adapter

        loadIntents(customerID)
    }

    private fun loadIntents(customerID: Int) {
        tvNoIntents.visibility = View.GONE
        lifecycleScope.launch {
            try {
                val list = RetrofitInstance.api.getIntentsByCustomer(customerID)
                adapter.update(list)
                if (list.isEmpty()) {
                    tvNoIntents.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Toast.makeText(this@CustomerDetailActivity, "Ошибка загрузки заявок: ${e.message}", Toast.LENGTH_SHORT).show()
                tvNoIntents.visibility = View.VISIBLE
            }
        }
    }
}
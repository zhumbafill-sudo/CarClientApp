package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.myapplication.R
import com.example.myapplication.Customer
import com.example.myapplication.RetrofitInstance
import com.example.myapplication.Session
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: CustomerAdapter
    private lateinit var tvEmpty: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var swipeRefresh: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Проверка сессии
        val user = Session.load(this)
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 2. Приветствие с ФИО / именем
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        if (user.role == "employee") {
            val name = user.fullName ?: user.login
            title = "Сотрудник — $name"
            tvWelcome.text = "Сотрудник: $name"
        } else {
            val displayName = user.customerName ?: user.login
            title = "Покупатель — $displayName"
            tvWelcome.text = "Покупатель: $displayName (${user.login})"
        }

        // 3. Виджеты
        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        etSearch = findViewById(R.id.etSearch)
        progressBar = findViewById(R.id.progressBar)
        swipeRefresh = findViewById(R.id.swipeRefresh)

        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnCars = findViewById<Button>(R.id.btnCars)
        val btnIntents = findViewById<Button>(R.id.btnIntents)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val llStats = findViewById<LinearLayout>(R.id.llStats)
        val tvStatCustomers = findViewById<TextView>(R.id.tvStatCustomers)
        val tvStatCars = findViewById<TextView>(R.id.tvStatCars)
        val tvStatIntents = findViewById<TextView>(R.id.tvStatIntents)
        val tvStatBought = findViewById<TextView>(R.id.tvStatBought)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // 4. Адаптер клиентов
        adapter = CustomerAdapter(
            onClick = { customer ->
                // Короткий клик — карточка клиента с его заявками
                val intent = Intent(this, CustomerDetailActivity::class.java).apply {
                    putExtra("customerID", customer.customerID)
                    putExtra("name", customer.name)
                    putExtra("phone", customer.phone)
                    putExtra("email", customer.email)
                    putExtra("province", customer.province)
                }
                startActivity(intent)
            },
            onLongClick = { customer ->
                // Долгий клик — меню действий (только сотрудник)
                if (Session.currentUser?.role == "employee") {
                    showActionsDialog(customer)
                }
            }
        )
        recyclerView.adapter = adapter

        // 5. Ролевая видимость и статистика
        if (user.role == "employee") {
            btnAdd.visibility = View.VISIBLE
            btnCars.visibility = View.VISIBLE
            btnIntents.visibility = View.VISIBLE
            recyclerView.visibility = View.VISIBLE
            etSearch.visibility = View.VISIBLE
            llStats.visibility = View.VISIBLE

            btnAdd.setOnClickListener {
                startActivity(Intent(this, AddEditActivity::class.java))
            }

            // Поиск по имени
            etSearch.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    val q = s?.toString()?.trim() ?: ""
                    if (q.isEmpty()) loadCustomers() else searchCustomers(q)
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            // Статистика
            lifecycleScope.launch {
                try {
                    val s = RetrofitInstance.api.getStats()
                    tvStatCustomers.text = "Клиентов\n${s.customers}"
                    tvStatCars.text = "Авто\n${s.cars}"
                    tvStatIntents.text = "Заявок\n${s.intents}"
                    tvStatBought.text = "Куплено\n${s.bought}"
                } catch (_: Exception) { }
            }
        } else {
            // Покупатель: скрываем список клиентов, поиск, добавление и статистику
            btnAdd.visibility = View.GONE
            etSearch.visibility = View.GONE
            llStats.visibility = View.GONE
            btnCars.visibility = View.VISIBLE
            btnIntents.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            tvEmpty.text = "Вы вошли как покупатель: ${user.customerName ?: user.login}\n" +
                    "Откройте «Автомобили», чтобы оформить заявку."
        }

        btnCars.setOnClickListener {
            startActivity(Intent(this, CarsActivity::class.java))
        }
        btnIntents.setOnClickListener {
            startActivity(Intent(this, IntentsActivity::class.java))
        }
        btnLogout.setOnClickListener {
            Session.clear(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // 6. Обновление свайпом
        swipeRefresh.setOnRefreshListener {
            if (Session.currentUser?.role == "employee") {
                loadCustomers()
            }
            swipeRefresh.isRefreshing = false
        }
    }

    override fun onResume() {
        super.onResume()
        if (Session.currentUser?.role == "employee") {
            loadCustomers()
        }
    }

    private fun loadCustomers() {
        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val list = RetrofitInstance.api.getCustomers()
                adapter.update(list)
                progressBar.visibility = View.GONE
                if (list.isEmpty()) {
                    tvEmpty.text = "Нет данных о клиентах"
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvEmpty.text = "Ошибка загрузки: ${e.message}"
                tvEmpty.visibility = View.VISIBLE
            }
        }
    }

    private fun searchCustomers(q: String) {
        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val list = RetrofitInstance.api.searchCustomers(q)
                adapter.update(list)
                progressBar.visibility = View.GONE
                if (list.isEmpty()) {
                    tvEmpty.text = "Клиенты не найдены"
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvEmpty.text = "Ошибка поиска: ${e.message}"
                tvEmpty.visibility = View.VISIBLE
            }
        }
    }

    private fun showActionsDialog(customer: Customer) {
        val items = arrayOf("Редактировать", "Удалить")
        AlertDialog.Builder(this)
            .setTitle(customer.name)
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        val intent = Intent(this, AddEditActivity::class.java).apply {
                            putExtra("customerID", customer.customerID)
                            putExtra("name", customer.name)
                            putExtra("phone", customer.phone)
                            putExtra("email", customer.email)
                            putExtra("province", customer.province)
                        }
                        startActivity(intent)
                    }
                    1 -> showDeleteDialog(customer)
                }
            }
            .show()
    }

    private fun showDeleteDialog(customer: Customer) {
        AlertDialog.Builder(this)
            .setTitle("Удалить клиента?")
            .setMessage(customer.name)
            .setPositiveButton("Да") { _, _ -> deleteCustomer(customer.customerID) }
            .setNegativeButton("Нет", null)
            .show()
    }

    private fun deleteCustomer(id: Int) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.deleteCustomer(id)
                Toast.makeText(this@MainActivity, "Клиент удалён", Toast.LENGTH_SHORT).show()
                loadCustomers()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Ошибка удаления: ${e.message}", Toast.LENGTH_LONG).show()
                loadCustomers()
            }
        }
    }
}
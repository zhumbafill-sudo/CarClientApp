package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.IntentItem
import com.example.myapplication.RetrofitInstance
import com.example.myapplication.Session
import kotlinx.coroutines.launch

class IntentsActivity : AppCompatActivity() {

    private lateinit var adapter: IntentAdapter
    private lateinit var tvEmpty: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var spinnerStatus: Spinner

    private val statuses = arrayOf("Все", "Новая", "Рассмотрен", "В кредит", "Куплен", "Отклонён")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intents)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val user = Session.currentUser
        title = if (user?.role == "employee") {
            "Все заявки"
        } else {
            "Мои заявки — ${user?.customerName ?: user?.login ?: ""}"
        }

        tvEmpty = findViewById(R.id.tvEmpty)
        progressBar = findViewById(R.id.progressBar)
        spinnerStatus = findViewById(R.id.spinnerStatus)

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)

        // Адаптер: клик — смена статуса (сотрудник), долгий клик — удаление/отмена
        adapter = IntentAdapter(
            onClick = { item ->
                if (Session.currentUser?.role == "employee") {
                    showStatusDialog(item)
                }
            },
            onLongClick = { item ->
                val role = Session.currentUser?.role
                if (role == "employee") {
                    AlertDialog.Builder(this)
                        .setTitle("Удалить заявку?")
                        .setMessage("${item.customerName} → ${item.carName}")
                        .setPositiveButton("Да") { _, _ -> deleteIntent(item.intentID) }
                        .setNegativeButton("Нет", null)
                        .show()
                } else if (role == "customer" && item.status == "Новая") {
                    AlertDialog.Builder(this)
                        .setTitle("Отменить заявку?")
                        .setMessage(item.carName)
                        .setPositiveButton("Да") { _, _ -> cancelIntent(item.intentID) }
                        .setNegativeButton("Нет", null)
                        .show()
                }
            }
        )
        rv.adapter = adapter

        // Фильтр по статусу — только для сотрудника
        if (user?.role == "employee") {
            spinnerStatus.visibility = View.VISIBLE
            spinnerStatus.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                statuses
            ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

            spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                    loadIntents(statuses[pos])
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        } else {
            spinnerStatus.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        loadIntents("Все")
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadIntents(status: String = "Все") {
        val user = Session.currentUser
        if (user == null) {
            tvEmpty.text = "Сессия истекла"
            tvEmpty.visibility = View.VISIBLE
            return
        }

        progressBar.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val list = if (user.role == "employee") {
                    if (status == "Все") RetrofitInstance.api.getIntents()
                    else RetrofitInstance.api.getIntentsByStatus(status)
                } else {
                    val cid = user.customerID
                    if (cid == null) {
                        progressBar.visibility = View.GONE
                        tvEmpty.text = "Профиль не привязан к клиенту"
                        tvEmpty.visibility = View.VISIBLE
                        return@launch
                    }
                    RetrofitInstance.api.getIntentsByCustomer(cid)
                }

                adapter.update(list)
                progressBar.visibility = View.GONE

                if (list.isEmpty()) {
                    tvEmpty.text = if (user.role == "employee") "Заявок пока нет" else "У вас пока нет заявок"
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvEmpty.text = "Ошибка: ${e.message}"
                tvEmpty.visibility = View.VISIBLE
            }
        }
    }

    private fun showStatusDialog(item: IntentItem) {
        val statusesDialog = arrayOf("Новая", "Рассмотрен", "В кредит", "Куплен", "Отклонён")
        AlertDialog.Builder(this)
            .setTitle("Статус заявки: ${item.customerName}")
            .setItems(statusesDialog) { _, which ->
                updateStatus(item.intentID, statusesDialog[which])
            }
            .show()
    }

    private fun updateStatus(id: Int, newStatus: String) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.updateIntentStatus(id, mapOf("status" to newStatus))
                Toast.makeText(this@IntentsActivity, "Статус: $newStatus", Toast.LENGTH_SHORT).show()
                loadIntents(getCurrentStatusFilter())
            } catch (e: Exception) {
                Toast.makeText(this@IntentsActivity, "Ошибка смены статуса: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun deleteIntent(id: Int) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.deleteIntent(id)
                Toast.makeText(this@IntentsActivity, "Заявка удалена", Toast.LENGTH_SHORT).show()
                loadIntents(getCurrentStatusFilter())
            } catch (e: Exception) {
                Toast.makeText(this@IntentsActivity, "Ошибка удаления: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun cancelIntent(id: Int) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.cancelIntent(id)
                Toast.makeText(this@IntentsActivity, "Заявка отменена", Toast.LENGTH_SHORT).show()
                loadIntents("Все")
            } catch (e: Exception) {
                Toast.makeText(this@IntentsActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun getCurrentStatusFilter(): String {
        return if (spinnerStatus.visibility == View.VISIBLE) {
            statuses[spinnerStatus.selectedItemPosition]
        } else "Все"
    }
}
package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.IntentItem
import java.text.SimpleDateFormat
import java.util.Locale

class CustomerIntentAdapter(
    private var list: List<IntentItem> = emptyList()
) : RecyclerView.Adapter<CustomerIntentAdapter.VH>() {

    fun update(newList: List<IntentItem>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer_intent, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val i = list[position]
        holder.tvCar.text = "Автомобиль: ${i.carName}"
        holder.tvStatus.text = "Статус: ${i.status}"
        holder.tvDate.text = "Дата: ${formatDate(i.intentDate)}"

        val color = statusColor(i.status)
        holder.tvStatus.setTextColor(color)
    }

    override fun getItemCount() = list.size

    private fun statusColor(status: String): Int {
        return when (status.lowercase()) {
            "куплен" -> 0xFF0A7D2E.toInt()
            "в кредит" -> 0xFF1E64C8.toInt()
            "рассмотрен" -> 0xFFB8860B.toInt()
            "отклонён" -> 0xFFC0392B.toInt()
            else -> 0xFF666666.toInt()
        }
    }

    private fun formatDate(raw: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = parser.parse(raw.take(19))
            val fmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            fmt.format(date!!)
        } catch (_: Exception) {
            raw.take(10)
        }
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvCar: TextView = view.findViewById(R.id.tvIntentCarName)
        val tvStatus: TextView = view.findViewById(R.id.tvIntentStatus)
        val tvDate: TextView = view.findViewById(R.id.tvIntentDate)
    }
}
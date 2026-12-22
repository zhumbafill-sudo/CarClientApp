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

class IntentAdapter(
    private var list: List<IntentItem> = emptyList(),
    private val onClick: (IntentItem) -> Unit,
    private val onLongClick: (IntentItem) -> Unit
) : RecyclerView.Adapter<IntentAdapter.VH>() {

    fun update(newList: List<IntentItem>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_intent, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val i = list[position]

        holder.tvClient.text = i.customerName
        holder.tvCar.text = "Автомобиль: ${i.carName}"
        holder.tvMeta.text = "Статус: ${i.status} · ${formatDate(i.intentDate)}"

        val color = statusColor(i.status)
        holder.tvMeta.setTextColor(color)
        holder.viewStripe.setBackgroundColor(color)

        holder.itemView.setOnClickListener { onClick(i) }
        holder.itemView.setOnLongClickListener {
            onLongClick(i)
            true
        }
    }

    override fun getItemCount() = list.size

    private fun statusColor(status: String): Int {
        return when (status.lowercase()) {
            "куплен" -> 0xFF4CAF50.toInt()      // приглушённый зелёный
            "в кредит" -> 0xFF4A6572.toInt()    // приглушённый синий
            "рассмотрен" -> 0xFFB8860B.toInt()  // охра
            "отклонён" -> 0xFFC62828.toInt()    // приглушённый красный
            else -> 0xFF757575.toInt()          // серый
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
        val tvClient: TextView = view.findViewById(R.id.tvIntentClient)
        val tvCar: TextView = view.findViewById(R.id.tvIntentCar)
        val tvMeta: TextView = view.findViewById(R.id.tvIntentMeta)
        val viewStripe: View = view.findViewById(R.id.viewStatusStripe)
    }
}
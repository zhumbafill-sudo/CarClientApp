package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.Car
import java.util.Locale

class CarAdapter(
    private var list: List<Car> = emptyList(),
    private val onClick: (Car) -> Unit,
    private val onLongClick: (Car) -> Unit
) : RecyclerView.Adapter<CarAdapter.VH>() {

    fun update(newList: List<Car>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_car, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = list[position]
        holder.tvCarName.text = "${c.brand} ${c.model}"
        holder.tvCarInfo.text = "Цвет: ${c.color ?: "—"} · В наличии: ${c.stock}"
        holder.tvCarPrice.text = String.format(Locale.getDefault(), "Цена: %.0f ₽", c.price)
        holder.itemView.setOnClickListener { onClick(c) }
        holder.itemView.setOnLongClickListener {
            onLongClick(c)
            true
        }
    }

    override fun getItemCount() = list.size

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvCarName: TextView = view.findViewById(R.id.tvCarName)
        val tvCarInfo: TextView = view.findViewById(R.id.tvCarInfo)
        val tvCarPrice: TextView = view.findViewById(R.id.tvCarPrice)
    }
}
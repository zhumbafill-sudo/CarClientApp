package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.Customer

class CustomerAdapter(
    private var list: List<Customer> = emptyList(),
    private val onClick: (Customer) -> Unit,
    private val onLongClick: (Customer) -> Unit
) : RecyclerView.Adapter<CustomerAdapter.VH>() {

    fun update(newList: List<Customer>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = list[position]
        holder.tvName.text = c.name
        holder.tvPhone.text = c.phone ?: "—"
        holder.tvProvince.text = c.province ?: "—"
        holder.itemView.setOnClickListener { onClick(c) }
        holder.itemView.setOnLongClickListener {
            onLongClick(c)
            true
        }
    }

    override fun getItemCount() = list.size

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPhone: TextView = view.findViewById(R.id.tvPhone)
        val tvProvince: TextView = view.findViewById(R.id.tvProvince)
    }
}
package com.example.reski

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(private val list: List<Mood>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private var selectedPosition = -1

    fun getSelectedMood(): Mood? {
        return if (selectedPosition != -1) list[selectedPosition] else null
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item = list[position]

        holder.text.text =
            "${item.date}\n${item.mood}\n${item.note}"

        holder.itemView.setOnClickListener {
            selectedPosition = position
            notifyDataSetChanged()
        }

        holder.itemView.setBackgroundColor(
            if (position == selectedPosition)
                0xFFE0E0E0.toInt()
            else
                0x00000000
        )
    }
}

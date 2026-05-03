package com.example.brewautomationmobile.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.data.BrewSessionHistory
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(
    private val sessions: List<BrewSessionHistory>
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHistoryRecipeName)
        val tvDate: TextView = view.findViewById(R.id.tvHistoryDate)
        val tvStatus: TextView = view.findViewById(R.id.tvHistoryStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val session = sessions[position]

        // Дістаємо назву рецепту (якщо рецепт був видалений, покажемо "Невідомий рецепт")
        holder.tvName.text = session.recipe?.name ?: "Невідомий рецепт"

        // C# повертає дату у форматі ISO. Робимо її красивою
        try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val date = parser.parse(session.startTime)
            holder.tvDate.text = "Старт: ${formatter.format(date!!)}"
        } catch (e: Exception) {
            holder.tvDate.text = "Старт: ${session.startTime}" // Якщо помилка - показуємо як є
        }

        holder.tvStatus.text = "Статус: ${session.status}"

        // Колір статусу
        if (session.status == "в процесі") {
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50")) // Зелений
        } else {
            holder.tvStatus.setTextColor(Color.GRAY)
        }
    }

    override fun getItemCount(): Int = sessions.size
}
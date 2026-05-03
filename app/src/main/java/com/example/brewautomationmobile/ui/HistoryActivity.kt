package com.example.brewautomationmobile.ui

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.api.RetrofitClient
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val btnBack = findViewById<Button>(R.id.btnBackHistory)
        btnBack.setOnClickListener {
            finish()
        }

        recyclerView = findViewById(R.id.recyclerViewHistory)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadHistory()
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMySessions()
                if (response.isSuccessful && response.body() != null) {
                    val sessions = response.body()!!
                    val adapter = HistoryAdapter(sessions)
                    recyclerView.adapter = adapter
                } else {
                    Toast.makeText(this@HistoryActivity, "Помилка завантаження", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HistoryActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
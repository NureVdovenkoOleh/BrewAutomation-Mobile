package com.example.brewautomationmobile.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.api.RetrofitClient
import com.example.brewautomationmobile.api.TokenManager
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val tvSub = findViewById<TextView>(R.id.tvSubscriptionStatus)
        val btnLogout = findViewById<Button>(R.id.btnLogoutProfile)
        val btnBack = findViewById<Button>(R.id.btnBackProfile)

        // Завантажуємо дані профілю
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getUserProfile()
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!
                    tvEmail.text = profile.email
                    tvSub.text = "Тариф: ${profile.subscription}"
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Помилка завантаження", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack.setOnClickListener { finish() }

        btnLogout.setOnClickListener {
            TokenManager.token = null
            TokenManager.activeSessionId = null
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
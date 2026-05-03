package com.example.brewautomationmobile.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.api.RetrofitClient
import com.example.brewautomationmobile.data.RegisterRequest
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvError = findViewById<TextView>(R.id.tvError)

        btnRegister.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            tvError.text = ""

            // Базові перевірки
            if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                tvError.text = "Будь ласка, заповніть всі поля!"
                tvError.setTextColor(Color.RED)
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                tvError.text = "Паролі не збігаються!"
                tvError.setTextColor(Color.RED)
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.register(RegisterRequest(email, password, confirmPassword))

                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "Реєстрація успішна! Тепер увійдіть.", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        tvError.text = "Помилка реєстрації (Код: ${response.code()})"
                        tvError.setTextColor(Color.RED)
                    }
                } catch (e: Exception) {
                    tvError.text = "Помилка мережі: ${e.localizedMessage}"
                    tvError.setTextColor(Color.RED)
                }
            }
        }
    }
}
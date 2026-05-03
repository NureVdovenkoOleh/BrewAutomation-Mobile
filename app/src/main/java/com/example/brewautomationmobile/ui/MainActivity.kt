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
import com.example.brewautomationmobile.api.TokenManager
import com.example.brewautomationmobile.data.LoginRequest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val tvError = findViewById<TextView>(R.id.tvError)

        // Що робить кнопка ВХІД
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()

            // Очищаємо попередню помилку
            tvError.text = ""

            if (email.isBlank() || password.isBlank()) {
                tvError.text = "Будь ласка, заповніть всі поля!"
                tvError.setTextColor(Color.RED)
                return@setOnClickListener
            }

            // Відправляємо запит
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.login(LoginRequest(email, password))

                    if (response.isSuccessful) {
                        TokenManager.token = response.body()!!.token
                        Toast.makeText(this@MainActivity, "Вхід успішний!", Toast.LENGTH_SHORT).show()

                        // ПЕРЕХІД НА ГОЛОВНУ СТОРІНКУ
                        val intent = android.content.Intent(this@MainActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        tvError.text = "Невірний логін або пароль (Код: ${response.code()})"
                        tvError.setTextColor(Color.RED)
                    }
                } catch (e: Exception) {
                    // Виведемо реальну причину: наприклад, "Connection refused" або "Cleartext not permitted"
                    tvError.text = "Помилка: ${e.localizedMessage}"
                    tvError.setTextColor(Color.RED)
                    e.printStackTrace()
                }
            }
        }

        btnRegister.setOnClickListener {
            // Створюємо "намір" перейти з цього екрану (this) на екран реєстрації
            val intent = android.content.Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}
package com.example.brewautomationmobile.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.api.RetrofitClient
import com.example.brewautomationmobile.api.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val tvConnectionStatus = findViewById<TextView>(R.id.tvConnectionStatus)
        val tvRecipeName = findViewById<TextView>(R.id.tvRecipeName)
        val tvCurrentStep = findViewById<TextView>(R.id.tvCurrentStep)
        val pbProcess = findViewById<ProgressBar>(R.id.pbProcess)
        val tvCurrentTemp = findViewById<TextView>(R.id.tvCurrentTemp)
        val tvTargetTemp = findViewById<TextView>(R.id.tvTargetTemp)
        val tvProgressText = findViewById<TextView?>(R.id.tvProgressText)

        val btnHistory = findViewById<Button>(R.id.btnOpenHistory)
        val btnStop = findViewById<Button>(R.id.btnEmergencyStop)
        val btnRecipes = findViewById<Button>(R.id.btnOpenRecipes)
        val btnProfile = findViewById<Button>(R.id.btnProfile)

        tvConnectionStatus.text = "⏳ З'єднання з сервером..."
        tvConnectionStatus.setTextColor(Color.GRAY)

        btnStop.visibility = View.GONE

        lifecycleScope.launch {
            while (isActive) {
                try {
                    if (TokenManager.activeSessionId == null) {
                        val activeRes = RetrofitClient.instance.getActiveSession()
                        if (activeRes.isSuccessful && activeRes.body() != null) {
                            // Сервер сказав, що є активна варка! Запам'ятовуємо її
                            TokenManager.activeSessionId = activeRes.body()!!.sessionId
                        }
                    }

                    val sessionId = TokenManager.activeSessionId

                    if (sessionId != null) {
                        // Отримуємо статус конкретної сесії варіння
                        val response = RetrofitClient.instance.getBrewStatus(sessionId)

                        if (response.isSuccessful && response.body() != null) {
                            val status = response.body()!!

                            tvRecipeName.text = "Сесія варіння #$sessionId"
                            tvCurrentStep.text = "Етап: ${status.currentStepName}"
                            pbProcess.isIndeterminate = true // Анімація завантаження
                            tvProgressText?.text = "Залишилось: ${status.timeRemainingInStep} хв"
                            tvCurrentTemp.text = "${status.currentTemperature}°C"
                            tvTargetTemp.text = "${status.targetTemperature}°C"

                            if (status.status == "в процесі") {
                                tvConnectionStatus.text = if (status.isHeaterOn) "● Нагрів увімкнено \uD83D\uDD25" else "● Обладнання онлайн"
                                tvConnectionStatus.setTextColor(Color.parseColor("#4CAF50"))

                                btnStop.visibility = View.VISIBLE
                            } else {
                                tvConnectionStatus.text = "● Процес завершено"
                                tvConnectionStatus.setTextColor(Color.BLUE)
                                pbProcess.isIndeterminate = false
                                pbProcess.progress = 100

                                btnStop.visibility = View.GONE

                                TokenManager.activeSessionId = null
                            }
                        } else if (response.code() == 404) {
                            TokenManager.activeSessionId = null
                        }
                    } else {
                        // Якщо sessionId == null і сервер підтвердив, що нічого немає
                        tvRecipeName.text = "Немає активного процесу"
                        tvCurrentStep.text = "Броварня в режимі очікування"
                        pbProcess.isIndeterminate = false
                        pbProcess.progress = 0
                        tvProgressText?.text = "--"
                        tvCurrentTemp.text = "--°C"
                        tvTargetTemp.text = "--°C"

                        tvConnectionStatus.text = "● Обладнання онлайн (Вільне)"
                        tvConnectionStatus.setTextColor(Color.parseColor("#4CAF50"))

                        btnStop.visibility = View.GONE
                    }
                } catch (e: Exception) {
                    tvRecipeName.text = "Офлайн"
                    tvCurrentStep.text = "Перевірте підключення до сервера"
                    pbProcess.isIndeterminate = false
                    pbProcess.progress = 0
                    tvProgressText?.text = "--"
                    tvCurrentTemp.text = "--°C"
                    tvTargetTemp.text = "--°C"

                    tvConnectionStatus.text = "❌ Немає зв'язку з бекендом"
                    tvConnectionStatus.setTextColor(Color.RED)

                    btnStop.visibility = View.GONE
                }

                delay(3000)
            }
        }

        btnStop.setOnClickListener {
            val sessionId = TokenManager.activeSessionId
            if (sessionId != null) {
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.stopBrewing(sessionId)
                        if (response.isSuccessful) {
                            Toast.makeText(this@HomeActivity, "Варку зупинено!", Toast.LENGTH_LONG).show()
                            TokenManager.activeSessionId = null
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@HomeActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnRecipes.setOnClickListener {
            val intent = android.content.Intent(this@HomeActivity, RecipesActivity::class.java)
            startActivity(intent)
        }

        btnHistory.setOnClickListener {
            val intent = android.content.Intent(this@HomeActivity, HistoryActivity::class.java)
            startActivity(intent)
        }

        btnProfile.text = "Мій Профіль"
        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
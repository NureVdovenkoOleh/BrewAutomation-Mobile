package com.example.brewautomationmobile.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView // <-- Додали імпорт
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.api.RetrofitClient
import com.example.brewautomationmobile.data.CreateRecipeRequest
import com.example.brewautomationmobile.data.RecipeStep
import kotlinx.coroutines.launch

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var llStepsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_recipe)

        val etName = findViewById<EditText>(R.id.etRecipeName)
        val etDesc = findViewById<EditText>(R.id.etRecipeDescription)
        llStepsContainer = findViewById(R.id.llStepsContainer)
        val btnAddStep = findViewById<Button>(R.id.btnAddStep)
        val btnSave = findViewById<Button>(R.id.btnSaveRecipe)
        val tvScreenTitle = findViewById<TextView>(R.id.tvScreenTitle)
        val btnBack = findViewById<Button>(R.id.btnBackFromAdd)

        btnBack.setOnClickListener {
            finish()
        }

        val recipeId = intent.getIntExtra("RECIPE_ID", -1)
        val isEditMode = recipeId != -1

        if (isEditMode) {
            tvScreenTitle.text = "Редагування рецепта"
            btnSave.text = "Зберегти зміни"

            etName.setText(intent.getStringExtra("RECIPE_NAME"))
            etDesc.setText(intent.getStringExtra("RECIPE_DESC"))

            val stepsJson = intent.getStringExtra("RECIPE_STEPS")
            if (stepsJson != null) {
                val type = object : com.google.gson.reflect.TypeToken<List<RecipeStep>>() {}.type
                val steps: List<RecipeStep> = com.google.gson.Gson().fromJson(stepsJson, type)

                for (step in steps) {
                    addNewStepView(step)
                }
            }
        } else {
            addNewStepView(null)
        }

        btnAddStep.setOnClickListener {
            addNewStepView(null)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val desc = etDesc.text.toString()

            if (name.isBlank() || desc.isBlank()) {
                Toast.makeText(this, "Заповніть назву та опис!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val stepsList = mutableListOf<RecipeStep>()

            for (i in 0 until llStepsContainer.childCount) {
                val stepView = llStepsContainer.getChildAt(i)
                val etTemp = stepView.findViewById<EditText>(R.id.etStepTemp)
                val etTime = stepView.findViewById<EditText>(R.id.etStepTime)

                val temp = etTemp.text.toString().toIntOrNull() ?: 0
                val time = etTime.text.toString().toIntOrNull() ?: 0

                stepsList.add(RecipeStep(stepOrder = i + 1, targetTemperature = temp, durationMinutes = time))
            }

            val newRequest = CreateRecipeRequest(
                name = name,
                description = desc,
                steps = stepsList
            )

            lifecycleScope.launch {
                try {
                    val response = if (isEditMode) {
                        RetrofitClient.instance.updateRecipe(recipeId, newRequest)
                    } else {
                        RetrofitClient.instance.createRecipe(newRequest)
                    }

                    if (response.isSuccessful) {
                        val msg = if (isEditMode) "Рецепт оновлено!" else "Рецепт з ${stepsList.size} кроками додано!"
                        Toast.makeText(this@AddRecipeActivity, msg, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@AddRecipeActivity, "Помилка: ${response.code()}", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@AddRecipeActivity, "Сервер недоступний", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun addNewStepView(existingStep: RecipeStep?) {
        val stepView = layoutInflater.inflate(R.layout.item_add_step, llStepsContainer, false)

        val btnRemove = stepView.findViewById<Button>(R.id.btnRemoveStep)
        val etTemp = stepView.findViewById<EditText>(R.id.etStepTemp)
        val etTime = stepView.findViewById<EditText>(R.id.etStepTime)

        if (existingStep != null) {
            etTemp.setText(existingStep.targetTemperature.toString())
            etTime.setText(existingStep.durationMinutes.toString())
        }

        btnRemove.setOnClickListener {
            llStepsContainer.removeView(stepView)
        }

        llStepsContainer.addView(stepView)
    }
}
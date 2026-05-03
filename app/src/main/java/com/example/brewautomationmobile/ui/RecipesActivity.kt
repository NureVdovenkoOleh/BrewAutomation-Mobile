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
import com.example.brewautomationmobile.api.TokenManager
import com.example.brewautomationmobile.data.Recipe
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class RecipesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipes)

        // --- НОВЕ: Налаштовуємо кнопку "Назад" ---
        val btnBack = findViewById<Button>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish() // Закриває цей екран і повертає на Головний
        }
        // -----------------------------------------

        // Налаштовуємо список
        recyclerView = findViewById(R.id.recyclerViewRecipes)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val fabAddRecipe = findViewById<FloatingActionButton>(R.id.fabAddRecipe)
        fabAddRecipe.setOnClickListener {
            val intent = android.content.Intent(this, AddRecipeActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadRecipesFromServer()
    }

    private fun loadRecipesFromServer() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getAllRecipes()

                if (response.isSuccessful && response.body() != null) {
                    val recipes = response.body()!!

                    if (recipes.isEmpty()) {
                        Toast.makeText(this@RecipesActivity, "Список рецептів порожній", Toast.LENGTH_SHORT).show()
                    }

                    val adapter = RecipeAdapter(recipes,
                        onItemClick = { selectedRecipe ->
                            showStartBrewDialog(selectedRecipe)
                        },
                        onDeleteClick = { recipeToDelete ->
                            showDeleteDialog(recipeToDelete)
                        },
                        onEditClick = { recipeToEdit ->
                            val intent = android.content.Intent(this@RecipesActivity, AddRecipeActivity::class.java)
                            intent.putExtra("RECIPE_ID", recipeToEdit.id)
                            intent.putExtra("RECIPE_NAME", recipeToEdit.name)
                            intent.putExtra("RECIPE_DESC", recipeToEdit.description)

                            val gson = com.google.gson.Gson()
                            intent.putExtra("RECIPE_STEPS", gson.toJson(recipeToEdit.recipeSteps))

                            startActivity(intent)
                        }
                    )
                    recyclerView.adapter = adapter

                } else {
                    Toast.makeText(this@RecipesActivity, "Помилка сервера: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RecipesActivity, "Немає зв'язку з бекендом: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showStartBrewDialog(recipe: Recipe) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Запуск процесу")
            .setMessage("Ви впевнені, що хочете почати варіння за рецептом «${recipe.name}»?")
            .setPositiveButton("Запустити") { _, _ ->
                startProcessOnServer(recipe.id)
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun showDeleteDialog(recipe: Recipe) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Видалення")
            .setMessage("Видалити рецепт «${recipe.name}»?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.deleteRecipe(recipe.id!!)
                        if (response.isSuccessful) {
                            Toast.makeText(this@RecipesActivity, "Рецепт видалено!", Toast.LENGTH_SHORT).show()

                            loadRecipesFromServer()
                        } else {
                            Toast.makeText(this@RecipesActivity, "Помилка видалення: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@RecipesActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun startProcessOnServer(recipeId: Int?) {
        if (recipeId == null) return

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.startBrewing(recipeId)
                if (response.isSuccessful && response.body() != null) {

                    TokenManager.activeSessionId = response.body()!!.sessionId

                    Toast.makeText(this@RecipesActivity, "Процес запущено!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@RecipesActivity, "Помилка (можливо ліміт Free): ${response.code()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RecipesActivity, "Помилка мережі", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
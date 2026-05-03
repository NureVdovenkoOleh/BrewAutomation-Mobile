package com.example.brewautomationmobile.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.brewautomationmobile.R
import com.example.brewautomationmobile.data.Recipe

class RecipeAdapter(
    private val recipes: List<Recipe>,
    private val onItemClick: (Recipe) -> Unit,
    private val onDeleteClick: (Recipe) -> Unit,
    private val onEditClick: (Recipe) -> Unit // ДОДАЛИ НОВИЙ КОЛБЕК
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvRecipeName)
        val tvStyle: TextView = view.findViewById(R.id.tvRecipeStyle)
        val tvDuration: TextView = view.findViewById(R.id.tvRecipeDuration)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteRecipe)
        val btnEdit: Button = view.findViewById(R.id.btnEditRecipe) // ДОДАЛИ КНОПКУ РЕДАГУВАННЯ
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.tvName.text = recipe.name
        holder.tvStyle.text = recipe.description

        val totalTime = recipe.recipeSteps?.sumOf { it.durationMinutes } ?: 0
        holder.tvDuration.text = "⏱ $totalTime хв"

        holder.itemView.setOnClickListener { onItemClick(recipe) }
        holder.btnDelete.setOnClickListener { onDeleteClick(recipe) }
        holder.btnEdit.setOnClickListener { onEditClick(recipe) }
    }

    override fun getItemCount(): Int = recipes.size
}
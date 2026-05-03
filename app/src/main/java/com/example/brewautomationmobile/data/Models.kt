package com.example.brewautomationmobile.data

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserProfile(
    val email: String,
    val subscription: String
)

data class LoginResponse(
    val token: String,
    val message: String? = null
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val confirmPassword: String
)

data class BrewSession(
    @SerializedName("sessionId") val sessionId: Int,
    val status: String
)

data class BrewSessionHistory(
    @SerializedName("sessionId") val sessionId: Int,
    val startTime: String,
    val status: String,
    val recipe: Recipe?
)

data class ActiveSessionResponse(
    val sessionId: Int
)

data class BrewStatus(
    val status: String,
    val currentStepName: String,
    val targetTemperature: Float,
    val currentTemperature: Float,
    val timeElapsedMinutes: Double,
    val timeRemainingInStep: Double,
    val isHeaterOn: Boolean
)

data class Recipe(
    @SerializedName("recipeId")
    val id: Int? = null,

    val name: String,
    val description: String,

    @SerializedName(value = "steps", alternate = ["recipeSteps"])
    val recipeSteps: List<RecipeStep>
)

data class RecipeStep(
    val stepOrder: Int,
    val targetTemperature: Int,
    val durationMinutes: Int
)

data class CreateRecipeRequest(
    val name: String,
    val description: String,
    val steps: List<RecipeStep>
)
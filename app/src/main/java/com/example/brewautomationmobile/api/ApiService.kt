package com.example.brewautomationmobile.api

import com.example.brewautomationmobile.data.ActiveSessionResponse
import com.example.brewautomationmobile.data.BrewSession
import com.example.brewautomationmobile.data.BrewSessionHistory
import com.example.brewautomationmobile.data.BrewStatus
import com.example.brewautomationmobile.data.CreateRecipeRequest
import com.example.brewautomationmobile.data.LoginRequest
import com.example.brewautomationmobile.data.LoginResponse
import com.example.brewautomationmobile.data.Recipe
import com.example.brewautomationmobile.data.RegisterRequest
import com.example.brewautomationmobile.data.UserProfile
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("api/Auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    @POST("api/Auth/register") // Переконайтеся, що на C# у вас саме така адреса
    suspend fun register(@Body request: RegisterRequest): Response<Unit>

    @GET("api/Auth/profile") // Створіть такий метод на C# (нижче дам код)
    suspend fun getUserProfile(): Response<UserProfile>

    @GET("api/Recipe")
    suspend fun getAllRecipes(): Response<List<Recipe>>

    @PUT("api/Recipe/{id}")
    suspend fun updateRecipe(@Path("id") id: Int, @Body request: CreateRecipeRequest): Response<Unit>

    @POST("api/Recipe")
    suspend fun createRecipe(@Body request: CreateRecipeRequest): Response<Unit>

    @DELETE("api/Recipe/{id}")
    suspend fun deleteRecipe(@Path("id") id: Int): Response<Unit>

    @POST("api/BrewSession/start/{recipeId}")
    suspend fun startBrewing(@Path("recipeId") recipeId: Int): Response<BrewSession>

    @GET("api/BrewSession/{id}/status")
    suspend fun getBrewStatus(@Path("id") sessionId: Int): Response<BrewStatus>

    @GET("api/BrewSession/active")
    suspend fun getActiveSession(): Response<ActiveSessionResponse>

    @POST("api/BrewSession/{id}/stop")
    suspend fun stopBrewing(@Path("id") sessionId: Int): Response<Unit>

    @GET("api/BrewSession")
    suspend fun getMySessions(): Response<List<BrewSessionHistory>>
}
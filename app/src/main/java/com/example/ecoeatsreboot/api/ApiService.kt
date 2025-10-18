package com.example.ecoeatsreboot.api

import com.example.ecoeatsreboot.models.ClassificationResponse
import com.example.ecoeatsreboot.models.RecipeRequest
import com.example.ecoeatsreboot.models.RecipeResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("classify")
    suspend fun classifyIngredient(@Body request: Map<String, String>): Response<ClassificationResponse>

    @POST("recipes")
    suspend fun getRecipes(@Body request: RecipeRequest): Response<RecipeResponse>
}

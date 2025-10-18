package com.example.ecoeatsreboot.api

import com.example.ecoeatsreboot.models.RecipeRequest
import com.example.ecoeatsreboot.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ApiRepository {
    private val apiService = RetrofitClient.apiService

    suspend fun classifyIngredient(ingredientText: String): Resource<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.classifyIngredient(mapOf("text" to ingredientText))
                if (response.isSuccessful) {
                    response.body()?.let {
                        Resource.Success(it.ingredient)
                    } ?: Resource.Error("Empty response from server")
                } else {
                    Resource.Error("Error: ${response.code()} - ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getRecipes(ingredients: List<String>, restrictions: List<String>): Resource<List<com.example.ecoeatsreboot.models.Recipe>> {
        return withContext(Dispatchers.IO) {
            try {
                val request = RecipeRequest(ingredients, restrictions)
                val response = apiService.getRecipes(request)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Resource.Success(it.recipes)
                    } ?: Resource.Error("Empty response from server")
                } else {
                    Resource.Error("Error: ${response.code()} - ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
}
package com.example.ecoeatsreboot.database

import androidx.lifecycle.LiveData
import com.example.ecoeatsreboot.models.Recipe

class RecipeRepository(private val recipeDao: RecipeDao) {

    val savedRecipes: LiveData<List<Recipe>> = recipeDao.getSavedRecipes()
    val recentRecipes: LiveData<List<Recipe>> = recipeDao.getRecentRecipes()

    suspend fun insertRecipe(recipe: Recipe): Long {
        return recipeDao.insertRecipe(recipe)
    }

    suspend fun updateRecipe(recipe: Recipe) {
        recipeDao.updateRecipe(recipe)
    }

    suspend fun deleteRecipe(recipe: Recipe) {
        recipeDao.deleteRecipe(recipe)
    }

    suspend fun getRecipeById(recipeId: Int): Recipe? {
        return recipeDao.getRecipeById(recipeId)
    }

    suspend fun saveRecipe(recipe: Recipe) {
        val savedRecipe = recipe.copy(isSaved = true)
        recipeDao.updateRecipe(savedRecipe)
    }

    suspend fun unsaveRecipe(recipe: Recipe) {
        val unsavedRecipe = recipe.copy(isSaved = false)
        recipeDao.updateRecipe(unsavedRecipe)
    }
}
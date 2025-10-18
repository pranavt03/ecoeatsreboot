package com.example.ecoeatsreboot.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.ecoeatsreboot.models.Recipe

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: Recipe): Long

    @Update
    suspend fun updateRecipe(recipe: Recipe)

    @Delete
    suspend fun deleteRecipe(recipe: Recipe)

    @Query("SELECT * FROM recipes WHERE isSaved = 1 ORDER BY timestamp DESC")
    fun getSavedRecipes(): LiveData<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    suspend fun getRecipeById(recipeId: Int): Recipe?

    @Query("DELETE FROM recipes WHERE isSaved = 0")
    suspend fun deleteUnsavedRecipes()

    @Query("SELECT * FROM recipes ORDER BY timestamp DESC LIMIT 10")
    fun getRecentRecipes(): LiveData<List<Recipe>>
}
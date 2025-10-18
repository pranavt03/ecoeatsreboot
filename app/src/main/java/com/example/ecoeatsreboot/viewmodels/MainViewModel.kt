package com.example.ecoeatsreboot.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.ecoeatsreboot.api.ApiRepository
import com.example.ecoeatsreboot.database.AppDatabase
import com.example.ecoeatsreboot.database.RecipeRepository
import com.example.ecoeatsreboot.models.Recipe
import com.example.ecoeatsreboot.utils.PreferenceManager
import com.example.ecoeatsreboot.utils.Resource
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val apiRepository = ApiRepository()
    private val recipeRepository: RecipeRepository
    private val preferenceManager = PreferenceManager(application)

    private val _classificationResult = MutableLiveData<Resource<String>>()
    val classificationResult: LiveData<Resource<String>> = _classificationResult

    private val _recipes = MutableLiveData<Resource<List<Recipe>>>()
    val recipes: LiveData<Resource<List<Recipe>>> = _recipes

    private val _selectedIngredients = MutableLiveData<MutableList<String>>(mutableListOf())
    val selectedIngredients: LiveData<MutableList<String>> = _selectedIngredients

    private val _dietaryRestrictions = MutableLiveData<List<String>>()
    val dietaryRestrictions: LiveData<List<String>> = _dietaryRestrictions

    val savedRecipes: LiveData<List<Recipe>>

    init {
        val recipeDao = AppDatabase.getDatabase(application).recipeDao()
        recipeRepository = RecipeRepository(recipeDao)
        savedRecipes = recipeRepository.savedRecipes

        // Load saved dietary restrictions
        _dietaryRestrictions.value = preferenceManager.getDietaryRestrictions()

        // Load saved selected ingredients
        val savedIngredients = preferenceManager.getSelectedIngredients()
        if (savedIngredients.isNotEmpty()) {
            _selectedIngredients.value = savedIngredients.toMutableList()
        }
    }

    fun classifyIngredient(text: String) {
        viewModelScope.launch {
            _classificationResult.value = Resource.Loading()
            val result = apiRepository.classifyIngredient(text)
            _classificationResult.value = result

            // Add to selected ingredients if successful
            if (result is Resource.Success && result.data != null) {
                addIngredient(result.data)
            }
        }
    }

    fun addIngredient(ingredient: String) {
        val current = _selectedIngredients.value ?: mutableListOf()
        if (!current.contains(ingredient)) {
            current.add(ingredient)
            _selectedIngredients.value = current
            preferenceManager.saveSelectedIngredients(current)
        }
    }

    fun removeIngredient(ingredient: String) {
        val current = _selectedIngredients.value ?: mutableListOf()
        current.remove(ingredient)
        _selectedIngredients.value = current
        preferenceManager.saveSelectedIngredients(current)
    }

    fun clearIngredients() {
        _selectedIngredients.value = mutableListOf()
        preferenceManager.clearSelectedIngredients()
    }

    fun updateDietaryRestrictions(restrictions: List<String>) {
        _dietaryRestrictions.value = restrictions
        preferenceManager.saveDietaryRestrictions(restrictions)
    }

    fun generateRecipes() {
        val ingredients = _selectedIngredients.value ?: return
        if (ingredients.isEmpty()) {
            _recipes.value = Resource.Error("Please add at least one ingredient")
            return
        }

        viewModelScope.launch {
            _recipes.value = Resource.Loading()
            val restrictions = _dietaryRestrictions.value ?: emptyList()
            val result = apiRepository.getRecipes(ingredients, restrictions)

            // Save recipes to database
            if (result is Resource.Success && result.data != null) {
                result.data.forEach { recipe ->
                    recipeRepository.insertRecipe(recipe)
                }
            }

            _recipes.value = result
        }
    }

    fun saveRecipe(recipe: Recipe) {
        viewModelScope.launch {
            val savedRecipe = recipe.copy(isSaved = true)
            recipeRepository.updateRecipe(savedRecipe)
        }
    }

    fun unsaveRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.unsaveRecipe(recipe)
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipe)
        }
    }

    fun resetClassificationResult() {
        _classificationResult.value = Resource.Loading()
    }
}
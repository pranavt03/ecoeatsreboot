package com.example.ecoeatsreboot.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferenceManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("EcoEatsPrefs", Context.MODE_PRIVATE)

    private val gson = Gson()

    fun saveDietaryRestrictions(restrictions: List<String>) {
        val json = gson.toJson(restrictions)
        sharedPreferences.edit().putString("dietary_restrictions", json).apply()
    }

    fun getDietaryRestrictions(): List<String> {
        val json = sharedPreferences.getString("dietary_restrictions", null) ?: return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveSelectedIngredients(ingredients: List<String>) {
        val json = gson.toJson(ingredients)
        sharedPreferences.edit().putString("selected_ingredients", json).apply()
    }

    fun getSelectedIngredients(): List<String> {
        val json = sharedPreferences.getString("selected_ingredients", null) ?: return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearSelectedIngredients() {
        sharedPreferences.edit().remove("selected_ingredients").apply()
    }
}
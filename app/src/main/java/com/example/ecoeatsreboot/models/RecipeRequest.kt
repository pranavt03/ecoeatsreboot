package com.example.ecoeatsreboot.models

data class RecipeRequest(
    val ingredients: List<String>,
    val dietaryRestrictions: List<String> = emptyList()
)
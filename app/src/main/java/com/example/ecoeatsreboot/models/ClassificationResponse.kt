package com.example.ecoeatsreboot.models

data class ClassificationResponse(
    val ingredient: String,
    val category: String,
    val confidence: Float
)
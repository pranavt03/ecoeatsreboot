package com.example.ecoeatsreboot.models

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.yourapp.ingredientscanner.database.Converters
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "recipes")
@TypeConverters(Converters::class)
data class Recipe(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val prepTime: String?,
    val cookTime: String?,
    val servings: String?,
    val imageUrl: String?,
    val isSaved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable
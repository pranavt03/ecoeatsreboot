package com.example.ecoeatsreboot.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Ingredient(
    val name: String,
    val category: String? = null
) : Parcelable


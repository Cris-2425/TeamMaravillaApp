package com.example.teammaravillaapp.model


data class Recipe(
    val id: Int,
    val title: String,
    val productIds: List<String>,
    val instructions: String,
    val imageRes: Int? = null,
    val imageUrl: String? = null
)
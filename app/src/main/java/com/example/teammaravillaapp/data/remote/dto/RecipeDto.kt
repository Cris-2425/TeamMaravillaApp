package com.example.teammaravillaapp.data.remote.dto

data class RecipeDto(val id: Int, val title: String, val imageUrl: String?,
    val productIds: List<String>, val instructions: String)

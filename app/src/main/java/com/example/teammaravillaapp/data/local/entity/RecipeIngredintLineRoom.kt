package com.example.teammaravillaapp.data.local.entity

/** Resultado de una consulta de ingredientes; no es una entidad persistida. */
data class RecipeIngredientLineRoom(
    val productId: String,
    val name: String,
    val category: String,
    val imageUrl: String?,
    val imageRes: Int?,
    val quantity: Double?,
    val unit: String?,
    val position: Int
)
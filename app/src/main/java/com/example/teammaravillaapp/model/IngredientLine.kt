package com.example.teammaravillaapp.model

data class IngredientLine(
    val product: Product,
    val quantity: Double? = null,
    val unit: String? = null,
    val position: Int
)
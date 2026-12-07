package com.example.teammaravillaapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index

/** Tabla intermedia entre recetas y productos; conserva cantidad, unidad y posición. */
@Entity(
    tableName = "recipe_ingredients",
    primaryKeys = ["recipeId", "productId"],
    indices = [Index("recipeId"), Index("productId")]
)
data class RecipeIngredientsCrossRef(
    val recipeId: Int,
    val productId: String,
    val quantity: Double? = null,
    val unit: String? = null,
    val position: Int = 0
)
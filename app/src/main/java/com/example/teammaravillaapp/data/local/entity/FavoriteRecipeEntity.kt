package com.example.teammaravillaapp.data.local.entity

import androidx.room.Entity

@Entity(tableName = "favorite_recipes", primaryKeys = ["ownerId", "recipeId"])
data class FavoriteRecipeEntity(val recipeId: Int, val ownerId: String = "")

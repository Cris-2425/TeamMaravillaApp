package com.example.teammaravillaapp.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class RecipeWithProductsRoom(
    @Embedded val recipe: RecipeEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = RecipeIngredientsCrossRef::class,
            parentColumn = "recipeId",
            entityColumn = "productId"
        )
    )
    val products: List<ProductEntity>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val refs: List<RecipeIngredientsCrossRef> = emptyList()
)
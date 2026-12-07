package com.example.teammaravillaapp.data.local.mapper

import com.example.teammaravillaapp.data.local.entity.RecipeIngredientLineRoom
import com.example.teammaravillaapp.data.local.entity.RecipeWithProductsRoom
import com.example.teammaravillaapp.data.remote.mapper.toProductCategoryOrDefault
import com.example.teammaravillaapp.model.IngredientLine
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.Recipe
import com.example.teammaravillaapp.model.RecipeWithIngredients

fun RecipeWithProductsRoom.toDomain(): RecipeWithIngredients =
    RecipeWithIngredients(
        recipe = Recipe(
            id = recipe.id,
            title = recipe.title,
            imageRes = recipe.imageRes,
            instructions = recipe.instructions,
            imageUrl = recipe.imageUrl,
            productIds = refs.sortedBy { it.position }.map { it.productId }
        ),
        ingredients = refs.sortedBy { it.position }.mapNotNull { ref -> products.find { it.id == ref.productId }?.toDomain() }
    )

fun RecipeIngredientLineRoom.toDomain(): IngredientLine =
    IngredientLine(
        product = Product(
            id = productId,
            name = name,
            imageRes = imageRes,
            category = category.toProductCategoryOrDefault(),
            imageUrl = imageUrl
        ),
        quantity = quantity,
        unit = unit,
        position = position
    )
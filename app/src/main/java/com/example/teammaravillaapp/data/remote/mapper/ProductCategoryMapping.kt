package com.example.teammaravillaapp.data.remote.mapper

import com.example.teammaravillaapp.model.ProductCategory


/** Las categorías desconocidas o vacías se asignan a OTHER. */
fun String?.toProductCategoryOrDefault(): ProductCategory {
    val key = this.normalizeKey() ?: return ProductCategory.OTHER
    return when (key) {
        "fruits", "fruit" -> ProductCategory.FRUITS
        "vegetables", "vegetable", "veggies" -> ProductCategory.VEGETABLES
        "dairy" -> ProductCategory.DAIRY
        "bakery" -> ProductCategory.BAKERY
        "meat" -> ProductCategory.MEAT
        "fish", "seafood" -> ProductCategory.FISH
        "drinks", "drink", "beverages" -> ProductCategory.DRINKS
        "pasta" -> ProductCategory.PASTA
        "rice" -> ProductCategory.RICE
        "cleaning" -> ProductCategory.CLEANING
        "other" -> ProductCategory.OTHER
        else -> ProductCategory.OTHER
    }
}

private fun String?.normalizeKey(): String? =
    this?.trim()
        ?.lowercase()
        ?.replace(" ", "_")
        ?.replace("-", "_")
        ?.takeIf { it.isNotBlank() }
package com.example.teammaravillaapp.model


data class Product(
    val id: String,
    val name: String,
    val imageRes: Int? = null,
    val category: ProductCategory = ProductCategory.OTHER,
    val imageUrl: String? = null
)
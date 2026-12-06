package com.example.teammaravillaapp.data.local.mapper

import com.example.teammaravillaapp.model.Product

fun mergeProductCatalog(incoming: List<Product>, stored: List<Product>, seed: List<Product>): List<Product> {
    require(incoming.all { it.id.isNotBlank() && it.name.isNotBlank() })
    require(incoming.map { it.id }.distinct().size == incoming.size)
    val old = stored.associateBy { it.id }
    val drawings = seed.associateBy { it.id }
    return incoming.map { product -> product.copy(
        imageRes = drawings[product.id]?.imageRes ?: old[product.id]?.imageRes ?: product.imageRes,
        imageUrl = product.imageUrl
    ) }
}

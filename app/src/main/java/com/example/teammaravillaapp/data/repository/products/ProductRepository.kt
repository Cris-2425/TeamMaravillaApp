package com.example.teammaravillaapp.data.repository.products

import com.example.teammaravillaapp.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    /** Emite los productos almacenados en Room. */
    fun observeProducts(): Flow<List<Product>>

    suspend fun getLocalProducts(): List<Product>

    suspend fun refreshProducts(): Result<Unit>

    /** Actualiza únicamente el catálogo local. */
    suspend fun upsert(product: Product)

    suspend fun deleteById(id: String)

    suspend fun saveProducts(products: List<Product>)

    suspend fun seedIfEmpty()

    suspend fun forceSeed(): Result<Unit>
}
package com.example.teammaravillaapp.data.local.repository.products

import com.example.teammaravillaapp.data.local.dao.ProductDao
import com.example.teammaravillaapp.data.local.mapper.toDomain
import com.example.teammaravillaapp.data.local.mapper.toEntity
import com.example.teammaravillaapp.data.seed.ProductData
import com.example.teammaravillaapp.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class RoomProductRepository @Inject constructor(
    private val dao: ProductDao
) {


    fun observeProducts(): Flow<List<Product>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }


    suspend fun getProducts(): List<Product> =
        dao.getAll().map { it.toDomain() }


    suspend fun saveProducts(products: List<Product>) {
        val merged = com.example.teammaravillaapp.data.local.mapper.mergeProductCatalog(
            products, dao.getAll().map { it.toDomain() }, ProductData.allProducts)
        dao.upsertAll(merged.map { it.toEntity() })
    }

    suspend fun upsert(product: Product) = saveProducts(listOf(product))

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }


    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.upsertAll(ProductData.allProducts.map { it.toEntity() })
        } else {
            rehydrateImagesFromSeed()
        }
    }


    suspend fun rehydrateImagesFromSeed() {
        val seedById = ProductData.allProducts.associateBy { it.id }
        val current = dao.getAll()

        val fixed = current.map { e ->
            val seed = seedById[e.id]
            if (e.imageRes == null && seed?.imageRes != null) {
                e.copy(imageRes = seed.imageRes)
            } else e
        }

        dao.upsertAll(fixed)
    }
}

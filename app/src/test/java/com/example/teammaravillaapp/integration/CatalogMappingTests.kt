package com.example.teammaravillaapp.integration

import com.example.teammaravillaapp.data.remote.dto.*
import com.example.teammaravillaapp.data.remote.mapper.toDomain
import com.example.teammaravillaapp.data.local.mapper.mergeProductCatalog
import com.example.teammaravillaapp.data.sync.mapper.*
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.ProductCategory
import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class CatalogMappingTests {
    @Test fun backendProductIdIsNeverDerivedFromName() {
        val dto = Gson().fromJson("""{"id":"stable-42","name":"Otro nombre","category":"DAIRY","imageUrl":null}""", ProductDto::class.java)
        val product = dto.toDomain()
        assertEquals("stable-42", product.id)
        assertEquals(ProductCategory.DAIRY, product.category)
    }
    @Test fun nullImageUrlKeepsDrawableByStableId() {
        val product = Product("stable", "Leche nueva")
        val result = mergeProductCatalog(listOf(product), emptyList(), listOf(Product("stable", "Leche", imageRes = 123)))
        assertEquals("stable", result.single().id)
        assertEquals(123, result.single().imageRes)
        assertNull(result.single().imageUrl)
    }
    @Test fun invalidBatchIsRejectedBeforePersistence() {
        assertThrows(IllegalArgumentException::class.java) {
            mergeProductCatalog(listOf(Product("same", "A"), Product("same", "B")), emptyList(), emptyList())
        }
    }
    @Test fun recipePreservesIdInstructionsAndIngredientOrder() {
        val dto = Gson().fromJson("""{"id":4,"title":"Receta","imageUrl":null,"productIds":["pan","leche"],"instructions":"Paso 1\nPaso 2"}""", RecipeDto::class.java)
        assertEquals(4, dto.toEntity(123).id)
        assertEquals(123, dto.toEntity(123).imageRes)
        assertEquals("Paso 1\nPaso 2", dto.toEntity().instructions)
        assertEquals(listOf("pan", "leche"), dto.toRefs().map { it.productId })
        assertEquals(listOf(0, 1), dto.toRefs().map { it.position })
    }
}

package com.example.teammaravillaapp.regression

import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.example.teammaravillaapp.data.seed.ProductData
import com.example.teammaravillaapp.data.seed.SuggestedListData
import com.example.teammaravillaapp.page.createlist.CreateListViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class CatalogRegressionTests {
    @Test fun failedResultKeepsCatalogAndLaterSuccessReachesSelector() = runBlocking {
        RegressionFixture().use { f ->
            val products = TestProducts()
            products.rows.value = ProductData.allProducts.take(1)
            products.refresh = { Result.failure(IOException("offline")) }
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            lateinit var vm: CreateListViewModel
            val store = ViewModelStore()
            try {
                instrumentation.runOnMainSync { vm = CreateListViewModel(f.lists, products); store.put("catalog",vm) }
                withTimeout(5_000) { while(vm.uiState.value.isLoadingCatalog) delay(10) }
                assertNotNull(vm.uiState.value.catalogErrorResId)
                assertEquals(products.rows.value.map { it.id },vm.uiState.value.catalogProducts.map { it.id })
                products.refresh = { products.rows.value = ProductData.allProducts.take(2); Result.success(Unit) }
                instrumentation.runOnMainSync { vm.refreshCatalog() }
                withTimeout(5_000) { while(vm.uiState.value.catalogProducts.size != 2 || vm.uiState.value.isLoadingCatalog) delay(10) }
                assertNull(vm.uiState.value.catalogErrorResId)
                assertEquals(products.rows.value.map { it.id },vm.uiState.value.catalogProducts.map { it.id })
            } finally { instrumentation.runOnMainSync { store.clear() } }
        }
    }

    @Test fun suggestedProductsAllExistAndBarbecueIncludesStableColaId() {
        val ids = ProductData.allProducts.map { it.id }.toSet()
        assertTrue(SuggestedListData.items.flatMap { it.productIds }.all { it in ids })
        assertTrue(SuggestedListData.items.any { "coca_cola" in it.productIds })
        assertFalse(SuggestedListData.items.any { "cocacola" in it.productIds })
    }
}

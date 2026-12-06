package com.example.teammaravillaapp.regression

import com.example.teammaravillaapp.data.seed.ProductData
import com.example.teammaravillaapp.data.seed.SuggestedListData
import com.example.teammaravillaapp.navigation.NavRoute
import com.example.teammaravillaapp.page.createlist.CreateListUiState
import org.junit.Assert.*
import org.junit.Test

class CorrectionContractTests {
    @Test fun listNameAcceptsBackendBoundariesAfterTrimming() {
        assertFalse(CreateListUiState(name="   ").canSave)
        assertTrue(CreateListUiState(name=" x ").canSave)
        assertTrue(CreateListUiState(name="x".repeat(120)).canSave)
        assertFalse(CreateListUiState(name="x".repeat(121)).canSave)
    }
    @Test fun savingDisablesAnotherAttemptEvenWithValidName() {
        assertFalse(CreateListUiState(name="Compra",isSaving=true).canSave)
    }
    @Test fun suggestionsReferenceStableCatalogIds() {
        val ids = ProductData.allProducts.map { it.id }.toSet()
        for (suggestion in SuggestedListData.items) {
            assertTrue(suggestion.name,ids.containsAll(suggestion.productIds))
        }
        assertTrue(SuggestedListData.items.any { "coca_cola" in it.productIds })
    }
    @Test fun favoritesHasExplicitNavigationArgumentWithoutChangingRecipeIds() {
        assertEquals("recipes?favorites=true",NavRoute.Recipes.createRoute(true))
        assertEquals("recipes?favorites=false",NavRoute.Recipes.createRoute())
    }
}

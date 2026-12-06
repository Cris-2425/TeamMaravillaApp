package com.example.teammaravillaapp.regression

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.component.ProductBubble
import com.example.teammaravillaapp.component.QuickActionsRow
import com.example.teammaravillaapp.component.RecipeCard
import com.example.teammaravillaapp.model.ListViewType
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.ProductCategory
import com.example.teammaravillaapp.model.QuickActionData
import com.example.teammaravillaapp.model.Recipe
import com.example.teammaravillaapp.page.listdetail.ListItemUi
import com.example.teammaravillaapp.page.listdetail.component.ListItemRow
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ForestComponentTests {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val product = Product("leche_entera", "Leche entera sin lactosa / Whole lactose-free milk", category = ProductCategory.DAIRY)

    @Test fun shoppingRowKeepsActionsAcrossLayoutsAndViewTypes() {
        var checked by mutableStateOf(false)
        var large by mutableStateOf(false)
        var type by mutableStateOf(ListViewType.LIST)
        val calls = mutableListOf<String>()
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, if (large) 1.5f else 1f)) {
                TeamMaravillaAppTheme(darkTheme = large) {
                    Column(Modifier.width(if (large) 280.dp else 340.dp).verticalScroll(rememberScrollState())) {
                        ListItemRow(type, ListItemUi(product, checked, 12, 0),
                            onToggleChecked = { calls += "check:$it"; checked = !checked },
                            onRemove = { calls += "remove:$it" },
                            onDec = { calls += "dec:$it" }, onInc = { calls += "inc:$it" })
                    }
                }
            }
        }
        for (big in listOf(false, true)) {
            for (view in ListViewType.entries) {
                compose.runOnIdle { large = big; type = view; checked = false; calls.clear() }
                compose.onNode(hasContentDescription(product.name) and isToggleable())
                    .performScrollTo().performClick().assertIsOn()
                compose.onNodeWithContentDescription(context.getString(R.string.common_plus)).performScrollTo().performClick()
                compose.onNodeWithContentDescription(context.getString(R.string.common_minus)).performScrollTo().performClick()
                compose.onNodeWithContentDescription(context.getString(R.string.swipe_action_delete)).performScrollTo().performClick()
                compose.runOnIdle { assertEquals(listOf("check:leche_entera", "inc:leche_entera", "dec:leche_entera", "remove:leche_entera"), calls) }
            }
        }
    }

    @Test fun quickActionsWrapEnglishAndSpanishLabelsWithoutLosingActions() {
        var spanish by mutableStateOf(false)
        val calls = mutableListOf<String>()
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.5f)) {
                TeamMaravillaAppTheme {
                    Column(Modifier.width(280.dp).verticalScroll(rememberScrollState())) {
                        val labels = if (spanish) listOf("Nueva lista", "Favoritos", "Historial de navegación")
                            else listOf("New list", "Favorites", "Browsing history")
                        QuickActionsRow(labels.map { QuickActionData(Icons.Default.ShoppingCart, it) }, { calls += it.label })
                    }
                }
            }
        }
        for (es in listOf(false, true)) {
            compose.runOnIdle { spanish = es; calls.clear() }
            val labels = if (es) listOf("Nueva lista", "Favoritos", "Historial de navegación") else listOf("New list", "Favorites", "Browsing history")
            labels.forEach { compose.onNode(hasText(it) and hasClickAction()).performScrollTo().assertIsDisplayed().performClick() }
            compose.runOnIdle { assertEquals(labels, calls) }
        }
    }

    @Test fun recipeFavoriteDoesNotOpenRecipeAndIngredientsRemainVisible() {
        var favorite by mutableStateOf(false)
        var opened = 0
        compose.setContent {
            TeamMaravillaAppTheme {
                Column(Modifier.width(320.dp).verticalScroll(rememberScrollState())) {
                    RecipeCard(recipe = Recipe(1, "Receta de prueba", listOf(product.id), "Preparar"),
                        ingredients = listOf(product), isFavorite = favorite,
                        onToggleFavorite = { favorite = !favorite }, onClick = { opened++ })
                }
            }
        }
        compose.onNodeWithContentDescription(context.getString(R.string.recipe_favorite_add_cd)).performScrollTo().performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.recipe_favorite_remove_cd)).assertExists()
        compose.runOnIdle { assertEquals(0, opened) }
        compose.onNodeWithText(product.name).assertExists()
        compose.onNodeWithText("Receta de prueba").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, opened) }
    }

    @Test fun productTileDelegatesAddFromItsLabel() {
        var added = 0
        compose.setContent {
            TeamMaravillaAppTheme { ProductBubble(product, onClick = { added++ }) }
        }
        compose.onNode(hasText(product.name) and hasClickAction()).performClick()
        compose.runOnIdle { assertEquals(1, added) }
    }
}

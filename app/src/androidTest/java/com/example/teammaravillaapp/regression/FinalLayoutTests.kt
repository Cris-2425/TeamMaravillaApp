package com.example.teammaravillaapp.regression

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.ListViewType
import com.example.teammaravillaapp.model.Product
import com.example.teammaravillaapp.model.ProductCategory
import com.example.teammaravillaapp.model.Recipe
import com.example.teammaravillaapp.page.listdetail.ListItemUi
import com.example.teammaravillaapp.page.listdetail.component.ItemsContainer
import com.example.teammaravillaapp.page.recipesdetail.RecipesDetailContent
import com.example.teammaravillaapp.page.recipesdetail.RecipesDetailUiState
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FinalLayoutTests {
    @get:Rule val compose = createComposeRule()

    @Test fun bubblesShareARowWhileListAndCompactRemainVertical() {
        var type by mutableStateOf(ListViewType.BUBBLES)
        val items = listOf("First", "Second").mapIndexed { i, name ->
            ListItemUi(Product("p$i", name, category = ProductCategory.OTHER), false, 1, i)
        }
        compose.setContent {
            TeamMaravillaAppTheme {
                Column(Modifier.width(360.dp).verticalScroll(rememberScrollState())) {
                    ItemsContainer(type, items, {}, {}, {}, {})
                }
            }
        }
        for (view in ListViewType.entries) {
            compose.runOnIdle { type = view }
            compose.onNodeWithTag("shopping_items_${view.name}").assertExists()
            val first = compose.onNodeWithText("First").fetchSemanticsNode().boundsInRoot
            val second = compose.onNodeWithText("Second").fetchSemanticsNode().boundsInRoot
            if (view == ListViewType.BUBBLES) {
                assertEquals(first.top, second.top, 1f)
                assertTrue(second.left > first.left)
            } else assertTrue(second.top > first.top)
        }
    }

    @Test fun recipeDetailKeepsFavoriteAndAddIngredientsActionsInBothThemes() {
        var dark by mutableStateOf(false)
        var favorite by mutableStateOf(false)
        var added: Int? = null
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            TeamMaravillaAppTheme(darkTheme = dark) {
                RecipesDetailContent(RecipesDetailUiState(isLoading = false,
                    recipe = Recipe(5, "Receta con nombre largo", emptyList(), "Preparación completa"),
                    isFavorite = favorite), { favorite = !favorite }, { added = it }, {})
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark = night; favorite = false; added = null }
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription(context.getString(R.string.recipe_favorite_add_cd)))
            compose.onNodeWithContentDescription(context.getString(R.string.recipe_favorite_add_cd)).performClick()
            compose.runOnIdle { assertTrue(favorite) }
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Preparación completa"))
            compose.onNodeWithText("Preparación completa").assertExists()
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(context.getString(R.string.recipe_add_ingredients_button)))
            compose.onNodeWithText(context.getString(R.string.recipe_add_ingredients_button)).performClick()
            compose.runOnIdle { assertEquals(5, added) }
        }
    }
}

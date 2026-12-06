package com.example.teammaravillaapp.regression

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import com.example.teammaravillaapp.data.repository.recipes.RecipesRepository
import com.example.teammaravillaapp.data.repository.favorites.FavoritesRepository
import com.example.teammaravillaapp.model.IngredientLine
import com.example.teammaravillaapp.model.Recipe
import com.example.teammaravillaapp.model.RecipeWithIngredients
import com.example.teammaravillaapp.page.recipes.Recipes
import com.example.teammaravillaapp.page.recipes.RecipesViewModel
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class RecipeFilterRegressionTests {
    @get:Rule val compose = createComposeRule()
    @Test fun favoritesEntrySelectsFavoritesAndNormalEntryRestoresAll() {
        val rows=(1..2).map { RecipeWithIngredients(Recipe(it,"Recipe $it",emptyList(),"Cook"),emptyList()) }
        val recipes=object: RecipesRepository {
            override val recipes=flowOf(rows)
            override fun observeRecipe(id:Int)=flowOf(rows.firstOrNull { it.recipe.id==id })
            override suspend fun getRecipe(id:Int)=rows.firstOrNull { it.recipe.id==id }
            override fun observeIngredientLines(recipeId:Int)=flowOf(emptyList<IngredientLine>())
            override suspend fun seedIfEmpty()=Unit
        }
        val favorites=object: FavoritesRepository {
            override val favoriteIds=flowOf(setOf(1))
            override suspend fun toggle(recipeId:Int)=Unit
        }
        val store=ViewModelStore()
        lateinit var vm: RecipesViewModel
        val mine=mutableStateOf(true)
        try {
            compose.runOnIdle { vm=RecipesViewModel(recipes,favorites); store.put("recipes",vm) }
            compose.setContent { TeamMaravillaAppTheme { Recipes(initiallyShowFavorites=mine.value,vm=vm) } }
            compose.waitUntil(5_000) { !vm.uiState.value.isLoading && vm.uiState.value.showMine }
            assertEquals(listOf(1),vm.uiState.value.visibleRecipes.map { it.recipe.id })
            compose.runOnIdle { mine.value=false }
            compose.waitUntil(5_000) { !vm.uiState.value.showMine }
            assertEquals(listOf(1,2),vm.uiState.value.visibleRecipes.map { it.recipe.id })
        } finally { compose.runOnIdle { store.clear() } }
    }
}

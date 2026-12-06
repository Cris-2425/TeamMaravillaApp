package com.example.teammaravillaapp.regression

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.example.teammaravillaapp.data.repository.lists.ListsRepository
import com.example.teammaravillaapp.data.repository.recipes.RecipesRepository
import com.example.teammaravillaapp.model.IngredientLine
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.model.Recipe
import com.example.teammaravillaapp.model.RecipeWithIngredients
import com.example.teammaravillaapp.model.UserList
import com.example.teammaravillaapp.navigation.NavRoute
import com.example.teammaravillaapp.page.selectlist.SelectListViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class IngredientRegressionTests {
    @Test fun concurrentUnionsKeepMetadataOrderAndPendingSnapshot() = runBlocking {
        RegressionFixture().use { f ->
            f.accounts.activate(f.owner)
            val id = f.lists.add(UserList(name="Compra", background=ListBackground.FONDO1, productIds=listOf("pan")))
            f.local.setQuantity(id, "pan", 5); f.local.toggleChecked(id, "pan")
            val original = f.local.getItem(id, "pan")!!
            coroutineScope {
                listOf("leche_entera", "azucar_moreno").map { product ->
                    async(Dispatchers.IO) { f.lists.addProductIds(id, listOf("pan", product)) }
                }.awaitAll()
            }
            assertEquals(original, f.local.getItem(id, "pan"))
            val items = f.db.listsDao().getItems(id)
            assertEquals(3, items.size)
            assertEquals(3, items.map { it.position }.toSet().size)
            val pending = f.db.syncDao().pending(f.owner).single()
            assertTrue(pending.payload!!.contains("leche_entera"))
            assertTrue(pending.payload!!.contains("azucar_moreno"))
            f.accounts.activate(java.util.UUID.randomUUID().toString())
            assertFalse(f.lists.addProductIds(id, listOf("otro")))
            f.accounts.activate(f.owner)
            assertEquals(3, f.db.listsDao().getItems(id).size)
        }
    }

    @Test fun disappearedListAndExceptionReleaseSavingWithoutNavigation() = runBlocking {
        RegressionFixture().use { f ->
            f.accounts.activate(f.owner)
            val row = RecipeWithIngredients(Recipe(1,"Receta",listOf("pan"),"Preparar"),emptyList())
            val recipes = object : RecipesRepository {
                override val recipes = flowOf(listOf(row))
                override fun observeRecipe(id: Int) = flowOf(row)
                override suspend fun getRecipe(id: Int) = row
                override fun observeIngredientLines(recipeId: Int) = flowOf(emptyList<IngredientLine>())
                override suspend fun seedIfEmpty() = Unit
            }
            var fail = false
            var gate = CompletableDeferred<Unit>()
            var entered = CompletableDeferred<Unit>()
            val repo = object : ListsRepository by f.lists {
                override suspend fun addProductIds(id: String, productIds: List<String>): Boolean {
                    entered.complete(Unit)
                    gate.await()
                    if (fail) error("controlled")
                    return f.lists.addProductIds(id, productIds)
                }
            }
            val store = ViewModelStore()
            lateinit var vm: SelectListViewModel
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            instrumentation.runOnMainSync {
                vm = SelectListViewModel(repo, recipes, SavedStateHandle(mapOf(NavRoute.SelectList.ARG_RECIPE_ID to 1)))
                store.put("select",vm)
            }
            val collect = launch { vm.uiState.collect() }
            try {
                withTimeout(5_000) { vm.uiState.first { it.recipe != null } }
                var navigations = 0
                for (throwError in listOf(false,true)) {
                    fail = throwError
                    gate = CompletableDeferred()
                    entered = CompletableDeferred()
                    instrumentation.runOnMainSync { vm.onListClicked("missing") { navigations++ } }
                    withTimeout(5_000) { entered.await(); vm.uiState.first { it.isSaving } }
                    gate.complete(Unit)
                    withTimeout(5_000) { vm.uiState.first { !it.isSaving } }
                    assertEquals(0,navigations)
                }
                fail = false
                val id = f.lists.add(UserList(name="Destino",background=ListBackground.FONDO1))
                instrumentation.runOnMainSync { vm.onListClicked(id) { navigations++ } }
                withTimeout(5_000) { while(navigations == 0) delay(10) }
                assertEquals(listOf("pan"),f.lists.get(id)!!.productIds)
            } finally { collect.cancelAndJoin(); instrumentation.runOnMainSync { store.clear() } }
        }
    }
}

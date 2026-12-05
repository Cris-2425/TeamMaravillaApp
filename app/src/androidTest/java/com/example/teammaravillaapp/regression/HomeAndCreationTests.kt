package com.example.teammaravillaapp.regression

import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.lifecycle.ViewModelStore
import com.example.teammaravillaapp.data.repository.lists.ListsRepository
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.model.UserList
import com.example.teammaravillaapp.page.home.Home
import com.example.teammaravillaapp.page.home.HomeViewModel
import com.example.teammaravillaapp.page.createlist.CreateListViewModel
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HomeAndCreationTests {
    @get:Rule val compose = createComposeRule()

    @Test fun deletingThroughHomePersistsAcrossAccountAndScreenRecreation() {
        RegressionFixture().use { f ->
            val otherOwner = java.util.UUID.randomUUID().toString()
            val otherId = runBlocking {
                f.accounts.activate(otherOwner)
                f.lists.add(UserList(name="Other account", background=ListBackground.FONDO1))
            }
            val id = runBlocking {
                f.accounts.activate(f.owner)
                f.lists.add(UserList(name = "Delete from actual Home", background = ListBackground.FONDO1, productIds = listOf("pan")))
            }
            val stores = mutableListOf<ViewModelStore>()
            fun vm(): HomeViewModel = HomeViewModel(f.lists, f.recent).also {
                stores += ViewModelStore().apply { put("home", it) }
            }
            var current = vm()
            val generation = mutableIntStateOf(0)
            try {
                compose.setContent { key(generation.intValue) { TeamMaravillaAppTheme {
                    Home(requestFocusSearch = false, vm = current)
                } } }
                compose.waitUntil(5_000) { current.uiState.value.rows.any { it.id == id } }
                compose.onNodeWithTag("home-list-$id").performScrollTo().performTouchInput { swipeLeft() }
                compose.waitUntil(5_000) { runBlocking { f.local.get(id) == null } }
                runBlocking {
                    assertTrue(f.db.syncDao().pending(f.owner).any { it.resourceId == id && it.deleted })
                    assertTrue(f.db.listsDao().getItems(id).isEmpty())
                    f.accounts.activate(null)
                    f.accounts.activate(otherOwner)
                    assertNotNull(f.local.get(otherId))
                    assertNull(f.local.get(id))
                    f.accounts.activate(f.owner)
                }
                compose.runOnIdle { current = vm(); generation.intValue++ }
                compose.waitForIdle()
                assertFalse(current.uiState.value.rows.any { it.id == id })
                assertNull(runBlocking { f.local.get(id) })
            } finally { compose.runOnIdle { stores.forEach { it.clear() } } }
        }
    }

    @Test fun rapidSaveCreatesOnceAndKeepsSuccessLocked() {
        RegressionFixture().use { f ->
            runBlocking { f.accounts.activate(f.owner) }
            val gate = CompletableDeferred<Unit>()
            val repo = object : ListsRepository by f.lists {
                override suspend fun add(list: UserList): String { gate.await(); return f.lists.add(list) }
            }
            lateinit var vm: CreateListViewModel
            val store = ViewModelStore()
            var callbacks = 0
            try {
                compose.runOnIdle {
                    vm = CreateListViewModel(repo, TestProducts()); store.put("create", vm)
                    vm.onNameChange("  Compra  ")
                    vm.save { callbacks++ }; vm.save { callbacks++ }
                    assertTrue(vm.uiState.value.isSaving)
                }
                gate.complete(Unit)
                compose.waitUntil(5_000) { callbacks == 1 }
                compose.runOnIdle { vm.save { callbacks++ } }
                assertEquals(1, callbacks)
                assertEquals(1, runBlocking { f.db.syncDao().pending(f.owner).size })
            } finally { compose.runOnIdle { store.clear() } }
        }
    }

    @Test fun saveFailureAllowsRetryAndInvalidNamesNeverPersist() {
        RegressionFixture().use { f ->
            runBlocking { f.accounts.activate(f.owner) }
            var fail = true
            val repo = object : ListsRepository by f.lists {
                override suspend fun add(list: UserList): String {
                    if (fail) error("controlled failure")
                    return f.lists.add(list)
                }
            }
            lateinit var vm: CreateListViewModel
            val store = ViewModelStore()
            var id: String? = null
            try {
                compose.runOnIdle {
                    vm = CreateListViewModel(repo, TestProducts()); store.put("create", vm)
                    vm.onNameChange(" "); vm.save { id = it }
                    vm.onNameChange("x".repeat(121)); vm.save { id = it }
                    assertFalse(vm.uiState.value.isSaving)
                    vm.onNameChange("x".repeat(120)); vm.save { id = it }
                }
                compose.waitUntil(5_000) { !vm.uiState.value.isSaving }
                compose.runOnIdle { fail = false; vm.save { id = it } }
                compose.waitUntil(5_000) { id != null }
                assertNotNull(runBlocking { f.local.get(id!!) })
            } finally { compose.runOnIdle { store.clear() } }
        }
    }
}

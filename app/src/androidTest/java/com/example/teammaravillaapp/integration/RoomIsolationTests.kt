package com.example.teammaravillaapp.integration

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.teammaravillaapp.data.local.db.*
import com.example.teammaravillaapp.data.local.repository.lists.RoomListsRepository
import com.example.teammaravillaapp.data.local.repository.favorites.RoomFavoritesRepository
import com.example.teammaravillaapp.data.local.repository.products.RoomProductRepository
import com.example.teammaravillaapp.data.local.repository.recipes.RoomRecipesRepository
import com.example.teammaravillaapp.data.remote.datasource.products.RemoteProductDataSource
import com.example.teammaravillaapp.data.remote.dto.RecipeDto
import com.example.teammaravillaapp.data.repository.products.DefaultProductRepository
import com.example.teammaravillaapp.data.session.AccountStore
import com.example.teammaravillaapp.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class RoomIsolationTests {
    private val context: Context = ApplicationProvider.getApplicationContext()
    @Test fun switchingAccountHidesListsItemsFavoritesAndStatistics() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val accounts = AccountStore(db)
            val lists = RoomListsRepository(db)
            val favorites = RoomFavoritesRepository(db)
            accounts.activate("A")
            val id = lists.add(UserList(name = "Privada A", background = ListBackground.FONDO1, productIds = emptyList()))
            lists.addItem(id, "leche")
            favorites.toggle(1)
            accounts.activate("B")
            assertNull(lists.get(id))
            assertTrue(lists.observeItems(id).first().isEmpty())
            assertTrue(favorites.observeIds().first().isEmpty())
            assertEquals(0, db.statsDao().countLists())
            assertEquals(0, db.statsDao().countItems())
            lists.deleteById(id)
            accounts.activate("A")
            assertNotNull(lists.get(id))
            assertEquals(setOf(1), favorites.observeIds().first())
        } finally { db.close() }
    }
    @Test fun failedRemoteRefreshAndInvalidRecipeBatchKeepCache() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val local = RoomProductRepository(db.productDao())
            local.saveProducts(listOf(Product("stable", "Conservado", imageRes = 123)))
            val remote = object : RemoteProductDataSource {
                override suspend fun fetchAll(): List<Product> = throw IOException("offline")
            }
            val repo = DefaultProductRepository(remote, local, scope)
            assertTrue(repo.refreshProducts().isFailure)
            assertEquals("Conservado", local.getProducts().single().name)
            val recipes = RoomRecipesRepository(db.recipesDao())
            recipes.saveRemote(listOf(RecipeDto(1, "Conservada", null, listOf("stable"), "Preparar")))
            try {
                recipes.saveRemote(listOf(RecipeDto(1, "", null, listOf("stable"), "Preparar")))
                fail("Expected invalid batch")
            } catch (_: IllegalArgumentException) { }
            assertEquals("Conservada", recipes.getById(1)!!.recipe.title)
        } finally { scope.coroutineContext[Job]?.cancel(); db.close() }
    }
    @Test fun catalogUpdateKeepsIdsDrawablesAndRelations() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val products = RoomProductRepository(db.productDao())
            products.saveProducts(listOf(Product("backend-id", "Nombre", imageRes = 123)))
            products.saveProducts(listOf(Product("backend-id", "Nombre cambiado")))
            assertEquals("backend-id", products.getProducts().single().id)
            assertEquals(123, products.getProducts().single().imageRes)
            val recipes = RoomRecipesRepository(db.recipesDao())
            recipes.saveRemote(listOf(RecipeDto(1, "Receta", null, listOf("backend-id"), "Preparar")))
            assertEquals(listOf("backend-id"), recipes.getById(1)!!.recipe.productIds)
            assertEquals(0, db.recipesDao().getAllCrossRefs().single().position)
        } finally { db.close() }
    }
    @Test fun migrationFrom9PreservesUnownedDataAndValidatesRoomSchema() = runBlocking {
        val name = "migration-integration-test.db"
        context.deleteDatabase(name)
        val file = context.getDatabasePath(name); file.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
            old.execSQL("CREATE TABLE products (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, category TEXT NOT NULL, imageUrl TEXT, imageRes INTEGER)")
            old.execSQL("CREATE TABLE user_lists (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, background TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            old.execSQL("CREATE TABLE list_items (listId TEXT NOT NULL, productId TEXT NOT NULL, addedAt INTEGER NOT NULL, position INTEGER NOT NULL, checked INTEGER NOT NULL, quantity INTEGER NOT NULL, PRIMARY KEY(listId, productId))")
            old.execSQL("CREATE TABLE favorite_recipes (recipeId INTEGER NOT NULL PRIMARY KEY)")
            old.execSQL("CREATE TABLE recipes (id INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, imageRes INTEGER, instructions TEXT NOT NULL)")
            old.execSQL("CREATE TABLE recipe_ingredients (recipeId INTEGER NOT NULL, productId TEXT NOT NULL, quantity REAL, unit TEXT, position INTEGER NOT NULL, PRIMARY KEY(recipeId, productId))")
            old.execSQL("CREATE INDEX index_recipe_ingredients_recipeId ON recipe_ingredients(recipeId)")
            old.execSQL("CREATE INDEX index_recipe_ingredients_productId ON recipe_ingredients(productId)")
            old.execSQL("INSERT INTO user_lists VALUES ('legacy','Antigua','FONDO1',1)")
            old.execSQL("INSERT INTO list_items VALUES ('legacy','leche',1,0,0,2)")
            old.execSQL("INSERT INTO favorite_recipes VALUES (1)")
            old.version = 9
        }
        val db = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(RoomMigrations.MIGRATION_9_10, RoomMigrations.MIGRATION_10_11, RoomMigrations.MIGRATION_11_12).build()
        try {
            assertEquals(1, db.accountDao().legacyLists())
            assertEquals(1, db.accountDao().legacyFavorites())
            AccountStore(db).activate("new-account")
            assertEquals(0, db.listsDao().count())
            assertTrue(db.favoritesDao().getAllIdsOnce().isEmpty())
            db.openHelper.readableDatabase.query("SELECT quantity FROM list_items WHERE listId='legacy'").use {
                assertTrue(it.moveToFirst()); assertEquals(2, it.getInt(0))
            }
        } finally { db.close(); context.deleteDatabase(name) }
    }
}

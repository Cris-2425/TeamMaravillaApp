package com.example.teammaravillaapp.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.teammaravillaapp.data.local.dao.AccountDao
import com.example.teammaravillaapp.data.local.dao.FavoritesDao
import com.example.teammaravillaapp.data.local.dao.ListsDao
import com.example.teammaravillaapp.data.local.dao.ProductDao
import com.example.teammaravillaapp.data.local.dao.RecipesDao
import com.example.teammaravillaapp.data.local.dao.StatsDao
import com.example.teammaravillaapp.data.local.entity.ActiveAccountEntity
import com.example.teammaravillaapp.data.local.entity.FavoriteRecipeEntity
import com.example.teammaravillaapp.data.local.entity.ListEntity
import com.example.teammaravillaapp.data.local.entity.ListItemEntity
import com.example.teammaravillaapp.data.local.entity.ProductEntity
import com.example.teammaravillaapp.data.local.entity.RecipeEntity
import com.example.teammaravillaapp.data.local.entity.RecipeIngredientsCrossRef
import com.example.teammaravillaapp.data.sync.PendingChange
import com.example.teammaravillaapp.data.sync.SyncClock
import com.example.teammaravillaapp.data.sync.SyncDao

/** Room mantiene el catálogo y los datos locales de la aplicación. */
@Database(
    entities = [
        PendingChange::class,
        SyncClock::class,
        ActiveAccountEntity::class,
        ProductEntity::class,
        ListEntity::class,
        ListItemEntity::class,
        FavoriteRecipeEntity::class,
        RecipeEntity::class,
        RecipeIngredientsCrossRef::class
    ],
    version = 12,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun syncDao(): SyncDao
    abstract fun accountDao(): AccountDao

    abstract fun productDao(): ProductDao

    abstract fun listsDao(): ListsDao

    abstract fun favoritesDao(): FavoritesDao

    abstract fun recipesDao(): RecipesDao

    abstract fun statsDao(): StatsDao
}

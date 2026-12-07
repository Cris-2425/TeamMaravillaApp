package com.example.teammaravillaapp.data.local.prefs.user

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.example.teammaravillaapp.data.local.prefs.datastore.userPrefsDataStore
import com.example.teammaravillaapp.data.local.prefs.keys.PrefKeys
import com.example.teammaravillaapp.model.ProductCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class CategoryFilterPrefs @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    fun observeSelected(): Flow<Set<ProductCategory>> =
        context.userPrefsDataStore.data
            .map { prefs ->
                val raw = prefs[PrefKeys.KEY_CATEGORY_FILTER_SET].orEmpty()
                raw.mapNotNull { name ->
                    runCatching { ProductCategory.valueOf(name) }.getOrNull()
                }.toSet()
            }
            .distinctUntilChanged()

    suspend fun saveSelected(selected: Set<ProductCategory>) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[PrefKeys.KEY_CATEGORY_FILTER_SET] = selected.map { it.name }.toSet()
        }
    }

    suspend fun clear() {
        context.userPrefsDataStore.edit { prefs ->
            prefs[PrefKeys.KEY_CATEGORY_FILTER_SET] = emptySet()
        }
    }
}
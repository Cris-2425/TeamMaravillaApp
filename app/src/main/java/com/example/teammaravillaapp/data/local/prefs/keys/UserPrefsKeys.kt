package com.example.teammaravillaapp.data.local.prefs.keys

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

/**
 * Centraliza las claves utilizadas en **DataStore Preferences**.
 *
 * ### Objetivo
 * - Evitar duplicación de strings mágicos.
 * - Garantizar consistencia entre lectura y escritura.
 * - Facilitar refactorización y auditoría de persistencia.
 *
 * Las claves aquí definidas representan **estado de configuración o sesión**,
 * no datos de negocio estructurados (para eso se usa Room).
 *
 * @see androidx.datastore.preferences.core.Preferences
 */
object PrefKeys {

    /**
     * Tipo de vista de listas (ej. `grid` / `list`).
     */
    val KEY_LIST_VIEW_TYPE = stringPreferencesKey("list_view_type")

    /**
     * Modo de tema (`light`, `dark`, `system`).
     */
    val KEY_THEME_MODE = stringPreferencesKey("theme_mode")

    /**
     * Conjunto de categorías seleccionadas para filtrado.
     *
     * Persistido como `Set<String>` por simplicidad y compatibilidad con DataStore.
     */
    val KEY_CATEGORY_FILTER_SET = stringSetPreferencesKey("category_filter_set")

}
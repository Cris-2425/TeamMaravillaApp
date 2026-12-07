package com.example.teammaravillaapp.data.local.prefs.keys

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

object PrefKeys {

    val KEY_LIST_VIEW_TYPE = stringPreferencesKey("list_view_type")

    val KEY_THEME_MODE = stringPreferencesKey("theme_mode")

    val KEY_CATEGORY_FILTER_SET = stringSetPreferencesKey("category_filter_set")

}
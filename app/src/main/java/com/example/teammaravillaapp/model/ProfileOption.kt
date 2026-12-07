package com.example.teammaravillaapp.model

import androidx.annotation.StringRes
import com.example.teammaravillaapp.R

enum class ProfileOption(
    @field:StringRes val labelRes: Int
) {
    LISTS(R.string.profile_option_lists),

    RECIPES(R.string.profile_option_recipes),

    SETTINGS(R.string.profile_option_settings),

    STATS(R.string.profile_option_stats),

    HELP(R.string.profile_option_help),

    LOGIN(R.string.profile_option_login)
}
package com.example.teammaravillaapp.model

import androidx.annotation.DrawableRes

data class SuggestedList(
    val name: String,
    @field:DrawableRes val imageRes: Int,
    val productIds: List<String> = emptyList()
)
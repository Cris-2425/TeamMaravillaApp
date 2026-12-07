package com.example.teammaravillaapp.model

import androidx.annotation.DrawableRes

data class CardInfo(
    @field:DrawableRes val imageID: Int,
    val imageDescription: String? = null,
    val title: String,
    val subtitle: String
)
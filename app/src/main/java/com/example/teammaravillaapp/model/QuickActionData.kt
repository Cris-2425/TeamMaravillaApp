package com.example.teammaravillaapp.model

import androidx.compose.ui.graphics.vector.ImageVector

data class QuickActionData(
    val icon: ImageVector,
    val label: String,
    val enabled: Boolean = true
)
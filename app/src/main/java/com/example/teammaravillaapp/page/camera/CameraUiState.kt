package com.example.teammaravillaapp.page.camera

import android.net.Uri

data class CameraUiState(
    val hasPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val isSaving: Boolean = false,
    val lensFacing: Int = LENS_BACK,
    val flashEnabled: Boolean = false,
    val torchEnabled: Boolean = false,
    val zoomRatio: Float = 1f,
    val maxZoomRatio: Float = 4f,
    val capturedUri: Uri? = null
) {
    companion object {
        const val LENS_BACK = 0

        const val LENS_FRONT = 1
    }
}
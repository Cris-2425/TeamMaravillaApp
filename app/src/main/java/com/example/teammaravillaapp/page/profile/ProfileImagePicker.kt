package com.example.teammaravillaapp.page.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.local.photos.PhotoStorage
import com.yalantis.ucrop.UCrop

@Composable
internal fun rememberProfileImagePickers(
    context: Context,
    onCropped: (String) -> Unit,
    onCropError: () -> Unit
): ProfileImagePickers {

    val colors = MaterialTheme.colorScheme
    val cropTitle = stringResource(R.string.profile_change_photo)
    val photos = remember(context) { PhotoStorage(context.applicationContext) }
    var destination by rememberSaveable { mutableStateOf<String?>(null) }
    fun createCropDestUri(): Uri = Uri.fromFile(
        photos.profileCropFile()
    ).also { destination = it.toString() }
    fun discard() {
        photos.discardProfileCrop(destination)
        destination = null
    }

    val cropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data: Intent? = result.data

        when {
            result.resultCode == Activity.RESULT_OK && data != null -> {
                val output = UCrop.getOutput(data)
                if (output != null && output.toString() == destination) {
                    destination = null // Ownership of this temporary passes to saveUri.
                    onCropped(output.toString())
                } else { discard(); onCropError() }
            }

            result.resultCode == UCrop.RESULT_ERROR -> { discard(); onCropError() }
            else -> discard()
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { pickedUri ->
        if (pickedUri == null) return@rememberLauncherForActivityResult

        val destUri = createCropDestUri()

        val cropIntent = UCrop.of(pickedUri, destUri)
            .withOptions(UCrop.Options().apply {
                setToolbarColor(colors.surface.toArgb())
                setToolbarWidgetColor(colors.onSurface.toArgb())
                setActiveControlsWidgetColor(colors.primary.toArgb())
                setRootViewBackgroundColor(colors.background.toArgb())
                setToolbarTitle(cropTitle)
            })
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(700, 700)
            .getIntent(context)

        try { cropLauncher.launch(cropIntent) }
        catch (_: RuntimeException) { discard(); onCropError() }
    }

    return ProfileImagePickers(
        pickImage = { pickImageLauncher.launch("image/*") }
    )
}

internal data class ProfileImagePickers(
    val pickImage: () -> Unit
)
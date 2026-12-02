package com.example.teammaravillaapp.page.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.yalantis.ucrop.UCrop
import java.io.File

@Composable
internal fun rememberProfileImagePickers(
    context: Context,
    onCropped: (String) -> Unit,
    onCropError: () -> Unit
): ProfileImagePickers {

    var destination by rememberSaveable { mutableStateOf<String?>(null) }
    fun createCropDestUri(): Uri = Uri.fromFile(
        File.createTempFile("profile_", ".jpg", context.cacheDir)
    ).also { destination = it.path }
    fun discard() {
        destination?.let { File(it).delete() }
        destination = null
    }

    val cropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data: Intent? = result.data

        when {
            result.resultCode == Activity.RESULT_OK && data != null -> {
                val output = UCrop.getOutput(data)
                if (output != null) onCropped(output.toString()) else onCropError()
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
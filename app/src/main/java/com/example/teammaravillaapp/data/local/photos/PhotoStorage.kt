package com.example.teammaravillaapp.data.local.photos

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoStorage @Inject constructor(@param:ApplicationContext private val context: Context) {
    fun profileCropFile(): File = File.createTempFile("crop_", ".jpg",
        File(context.cacheDir, "profile_crops").apply { mkdirs() })

    fun discardProfileCrop(uriString: String?) {
        val uri = uriString?.let(Uri::parse) ?: return
        if (uri.scheme != "file") return
        val file = File(uri.path ?: return)
        if (file.canonicalFile.parentFile == File(context.cacheDir, "profile_crops").canonicalFile) file.delete()
    }

    fun captureFile(): File = File.createTempFile("capture_", ".jpg", File(context.cacheDir, "captures").apply { mkdirs() })

    fun discardCapture(path: String?) {
        if (path == null) return
        val file = File(path)
        if (file.canonicalFile.parentFile == File(context.cacheDir, "captures").canonicalFile) file.delete()
    }

    fun persistProfile(owner: String, uri: Uri): Uri {
        val directory = File(context.filesDir, "profile_photos/${UUID.fromString(owner)}").apply { mkdirs() }
        val target = File(directory, "${UUID.randomUUID()}.jpg")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IOException("Imagen no disponible")
            check(target.length() > 0) { "Imagen vacía" }
            return Uri.fromFile(target)
        } catch (e: Exception) {
            target.delete()
            throw e
        }
    }

    fun deleteProfile(owner: String, uriString: String?) {
        val uri = uriString?.let(Uri::parse) ?: return
        if (uri.scheme != "file") return
        val file = File(uri.path ?: return)
        val directory = File(context.filesDir, "profile_photos/${UUID.fromString(owner)}")
        if (file.canonicalFile.parentFile == directory.canonicalFile) file.delete()
    }

    // Publicar en la galería es una acción explícita. Los borradores permanecen privados.
    fun publishCapture(path: String): Uri {
        val file = File(path)
        require(file.canonicalFile.parentFile == File(context.cacheDir, "captures").canonicalFile)
        require(file.isFile && file.length() > 0)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "TM_${UUID.randomUUID()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TeamMaravilla")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("No se pudo crear la imagen")
        try {
            resolver.openOutputStream(uri)?.use { output -> file.inputStream().use { it.copyTo(output) } }
                ?: throw IOException("No se pudo escribir la imagen")
            check(resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null) == 1)
            return uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }
}

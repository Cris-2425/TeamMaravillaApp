package com.example.teammaravillaapp.data.local.prefs.user

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.example.teammaravillaapp.data.local.prefs.datastore.userPrefsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.teammaravillaapp.data.session.AccountStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Capa de acceso a DataStore para persistir y observar la foto de perfil del usuario.
 *
 * Funcionalidades:
 * - Flujo de observación de la URI de la foto de perfil.
 * - Guardar y limpiar la foto de perfil.
 *
 * Uso típico desde ViewModel:
 * ```
 * val photoUriFlow: Flow<String?> = profilePhotoPrefs.observeUri()
 * ```
 */
@Singleton
class ProfilePhotoPrefs @Inject constructor(
    @ApplicationContext private val context: Context,
    private val accounts: AccountStore,
    private val photos: com.example.teammaravillaapp.data.local.photos.PhotoStorage
) {

    /** Flujo que emite la URI actual de la foto de perfil, o null si no hay. */
    fun observeUri(): Flow<String?> =
        combine(accounts.owner, context.userPrefsDataStore.data) { owner, prefs ->
            owner to owner?.let { prefs[stringPreferencesKey("KEY_PROFILE_PHOTO_" + it)] }
        }.map { (owner, uri) ->
            if (owner != null && uri != null && uri.startsWith("file:")) {
                val file = java.io.File(android.net.Uri.parse(uri).path ?: "")
                if (file.isFile && file.canonicalFile.parentFile == context.cacheDir.canonicalFile) {
                    try { saveUri(uri, owner) }
                    catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (_: Exception) { /* Conservar la referencia anterior si no se puede copiar. */ }
                }
            }
            if (accounts.current() == owner) uri else null
        }

    /** Guarda la URI de la foto de perfil. */
    suspend fun saveUri(uriString: String, expectedOwner: String? = null) {
        val owner = expectedOwner ?: accounts.current() ?: return
        check(accounts.current() == owner)
        val durable = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            photos.persistProfile(owner, android.net.Uri.parse(uriString))
        }
        var old: String? = null
        try {
            check(accounts.current() == owner)
        context.userPrefsDataStore.edit { prefs ->
            old = prefs[stringPreferencesKey("KEY_PROFILE_PHOTO_" + owner)]
            prefs[stringPreferencesKey("KEY_PROFILE_PHOTO_" + owner)] = durable.toString()
        }
        } catch (e: Exception) {
            photos.deleteProfile(owner, durable.toString())
            throw e
        }
        photos.deleteProfile(owner, old)
    }

    /** Limpia la URI de la foto de perfil almacenada. */
    suspend fun clear() {
        val owner = accounts.current() ?: return
        var old: String? = null
        context.userPrefsDataStore.edit { prefs ->
            old = prefs.remove(stringPreferencesKey("KEY_PROFILE_PHOTO_" + owner))
        }
        photos.deleteProfile(owner, old)
    }
}
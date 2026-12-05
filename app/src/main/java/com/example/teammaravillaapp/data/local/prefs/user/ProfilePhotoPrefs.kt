package com.example.teammaravillaapp.data.local.prefs.user

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.teammaravillaapp.data.local.photos.PhotoStorage
import com.example.teammaravillaapp.data.local.prefs.datastore.userPrefsDataStore
import com.example.teammaravillaapp.data.session.AccountStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class ProfilePhotoPrefs @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val accounts: AccountStore,
    private val photos: PhotoStorage
) {

    fun observeUri(): Flow<String?> =
        combine(accounts.owner, context.userPrefsDataStore.data) { owner, prefs ->
            owner to owner?.let { prefs[stringPreferencesKey("KEY_PROFILE_PHOTO_" + it)] }
        }.map { (owner, uri) ->
            if (owner != null && uri != null && uri.startsWith("file:")) {
                val file = File(Uri.parse(uri).path ?: "")
                if (file.isFile && file.canonicalFile.parentFile == context.cacheDir.canonicalFile) {
                    try { saveUri(uri, owner) }
                    catch (e: CancellationException) { throw e }
                    catch (_: Exception) { /* Conservar la referencia anterior si no se puede copiar. */ }
                }
            }
            if (accounts.current() == owner) uri else null
        }

    suspend fun discardCrop(uriString: String) = withContext(Dispatchers.IO) {
        photos.discardProfileCrop(uriString)
    }

    suspend fun saveUri(uriString: String, expectedOwner: String? = null) {
        try {
            persistUri(uriString, expectedOwner)
        } finally {
            withContext(NonCancellable + Dispatchers.IO) { photos.discardProfileCrop(uriString) }
        }
    }

    private suspend fun persistUri(uriString: String, expectedOwner: String?) {
        val owner = expectedOwner ?: accounts.current() ?: return
        check(accounts.current() == owner)
        val durable = withContext(Dispatchers.IO) {
            photos.persistProfile(owner, Uri.parse(uriString))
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

    suspend fun clear() {
        val owner = accounts.current() ?: return
        var old: String? = null
        context.userPrefsDataStore.edit { prefs ->
            old = prefs.remove(stringPreferencesKey("KEY_PROFILE_PHOTO_" + owner))
        }
        photos.deleteProfile(owner, old)
    }
}

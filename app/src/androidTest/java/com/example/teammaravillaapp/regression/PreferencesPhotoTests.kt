package com.example.teammaravillaapp.regression

import android.net.Uri
import com.example.teammaravillaapp.data.local.photos.PhotoStorage
import com.example.teammaravillaapp.data.local.prefs.user.ProfilePhotoPrefs
import com.example.teammaravillaapp.data.local.prefs.user.ReceiptsPrefs
import com.example.teammaravillaapp.data.local.prefs.user.ThemePrefs
import com.example.teammaravillaapp.data.local.prefs.datastore.userPrefsDataStore
import com.example.teammaravillaapp.model.ListBackground
import com.example.teammaravillaapp.model.ThemeMode
import com.example.teammaravillaapp.model.UserList
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class PreferencesPhotoTests {
    @Test fun receiptClearUsesOwnerKeyAndLeavesOtherReferencesUntouched() = runBlocking {
        RegressionFixture().use { f ->
            val prefs = ReceiptsPrefs(f.context, f.db)
            f.accounts.activate(f.owner)
            val id = f.lists.add(UserList(name="Receipt",background=ListBackground.FONDO1))
            prefs.saveReceiptUri(id, Uri.parse("content://test/receipt"), f.owner)
            assertTrue(f.context.userPrefsDataStore.data.first().asMap().keys.any { it.name == "receipt_uri_${f.owner}_$id" })
            val b = UUID.randomUUID().toString(); f.accounts.activate(b)
            try { prefs.clearReceiptUri(id, f.owner); fail("Wrong owner cleared receipt") } catch (_: IllegalStateException) { }
            f.accounts.activate(f.owner); prefs.clearReceiptUri(id, f.owner)
            assertFalse(f.context.userPrefsDataStore.data.first().asMap().keys.any { it.name == "receipt_uri_${f.owner}_$id" })
        }
    }

    @Test fun cropCleanupPreservesDurableAvatarAndOriginal() = runBlocking {
        RegressionFixture().use { f ->
            val photos = PhotoStorage(f.context); val prefs = ProfilePhotoPrefs(f.context,f.accounts,photos)
            f.accounts.activate(f.owner)
            val original = photos.captureFile().apply { writeBytes(byteArrayOf(1,2,3)) }
            val crop = photos.profileCropFile().apply { writeBytes(original.readBytes()) }
            try {
                prefs.saveUri(Uri.fromFile(crop).toString(),f.owner)
                assertFalse(crop.exists()); assertTrue(original.exists())
                val uri = prefs.observeUri().first()!!
                photos.discardProfileCrop(uri)
                assertTrue(File(Uri.parse(uri).path!!).exists())
            } finally { prefs.clear(); original.delete(); crop.delete() }
        }
    }

    @Test fun lateCropIsCleanedWithoutChangingNewAccount() = runBlocking {
        RegressionFixture().use { f ->
            val photos = PhotoStorage(f.context); val prefs = ProfilePhotoPrefs(f.context,f.accounts,photos)
            val crop = photos.profileCropFile().apply { writeBytes(byteArrayOf(1)) }
            f.accounts.activate(UUID.randomUUID().toString())
            try { prefs.saveUri(Uri.fromFile(crop).toString(),f.owner); fail("Stale owner accepted") }
            catch (_: IllegalStateException) { }
            assertFalse(crop.exists()); assertNull(prefs.observeUri().first())
        }
    }

    @Test fun themePersistsAcrossStoreRecreationLogoutAndAccountChange() = runBlocking {
        RegressionFixture().use { f ->
            val prefs = ThemePrefs(f.context); val previous = prefs.themeMode.first()
            try {
                prefs.setThemeMode(ThemeMode.DARK)
                f.accounts.activate(f.owner); f.accounts.activate(null); f.accounts.activate(UUID.randomUUID().toString())
                assertEquals(ThemeMode.DARK,ThemePrefs(f.context).themeMode.first())
            } finally { prefs.setThemeMode(previous) }
        }
    }
}

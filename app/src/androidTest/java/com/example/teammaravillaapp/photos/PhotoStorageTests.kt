package com.example.teammaravillaapp.photos

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.photos.PhotoStorage
import com.example.teammaravillaapp.data.local.prefs.user.ProfilePhotoPrefs
import com.example.teammaravillaapp.data.session.AccountStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PhotoStorageTests {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val photos = PhotoStorage(context)
    private fun owner() = UUID.randomUUID().toString()
    private fun image() = photos.captureFile().apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }

    @Test fun draftsAreUniqueAndPrivate() {
        val a = photos.captureFile(); val b = photos.captureFile()
        try {
            assertNotEquals(a, b)
            assertEquals(File(context.cacheDir, "captures"), a.parentFile)
        } finally { photos.discardCapture(a.path); photos.discardCapture(b.path) }
    }

    @Test fun cancelDeletesOnlyDraft() {
        val draft = image()
        photos.discardCapture(draft.path)
        assertFalse(draft.exists())
    }

    @Test fun cancelCannotDeleteAnUnrelatedFile() {
        val other = File.createTempFile("other", ".jpg", context.filesDir)
        try { photos.discardCapture(other.path); assertTrue(other.exists()) }
        finally { other.delete() }
    }

    @Test fun profileSurvivesRemovalOfCacheSource() {
        val source = image(); val owner = owner()
        val uri = photos.persistProfile(owner, Uri.fromFile(source))
        try {
            photos.discardCapture(source.path)
            assertArrayEquals(byteArrayOf(1, 2, 3, 4), File(uri.path!!).readBytes())
            assertEquals(uri, Uri.fromFile(File(uri.path!!)))
        } finally { photos.deleteProfile(owner, uri.toString()) }
    }

    @Test fun profileFilesAreSeparatedByOwner() {
        val source = image(); val a = owner(); val b = owner()
        val ua = photos.persistProfile(a, Uri.fromFile(source)); val ub = photos.persistProfile(b, Uri.fromFile(source))
        try {
            assertNotEquals(File(ua.path!!).parent, File(ub.path!!).parent)
            photos.deleteProfile(b, ua.toString())
            assertTrue(File(ua.path!!).exists())
        } finally { photos.deleteProfile(a, ua.toString()); photos.deleteProfile(b, ub.toString()); source.delete() }
    }

    @Test fun deletingProfileDoesNotDeleteSelectedOriginal() {
        val source = image()
        try { photos.deleteProfile(owner(), Uri.fromFile(source).toString()); assertTrue(source.exists()) }
        finally { source.delete() }
    }

    @Test fun emptyProfileIsRejected() {
        val source = photos.captureFile()
        try {
            try { photos.persistProfile(owner(), Uri.fromFile(source)); fail("Empty image accepted") }
            catch (_: IllegalStateException) { }
        } finally { source.delete() }
    }

    @Test fun invalidOwnerCannotEscapeDirectory() {
        val source = image()
        try {
            try { photos.persistProfile("../other", Uri.fromFile(source)); fail("Invalid owner accepted") }
            catch (_: IllegalArgumentException) { }
        } finally { source.delete() }
    }

    @Test fun emptyCaptureCannotBePublished() {
        val source = photos.captureFile()
        try {
            try { photos.publishCapture(source.path); fail("Empty capture published") }
            catch (_: IllegalArgumentException) { }
        } finally { source.delete() }
    }

    @Test fun cannotPublishAnArbitraryPrivateFile() {
        val source = File.createTempFile("other", ".jpg", context.filesDir).apply { writeText("private") }
        try {
            try { photos.publishCapture(source.path); fail("Unrelated file published") }
            catch (_: IllegalArgumentException) { }
        } finally { source.delete() }
    }

    @Test fun persistedProfileAndClearAreScopedToAccount() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val accounts = AccountStore(db); val prefs = ProfilePhotoPrefs(context, accounts, photos)
        val a = owner(); val b = owner(); val source = image()
        try {
            accounts.activate(a); prefs.saveUri(Uri.fromFile(source).toString(), a)
            val stored = prefs.observeUri().first()!!
            source.delete()
            assertTrue(File(Uri.parse(stored).path!!).isFile)
            accounts.activate(b); assertNull(prefs.observeUri().first())
            prefs.clear()
            accounts.activate(a); assertEquals(stored, prefs.observeUri().first())
            prefs.clear(); assertNull(prefs.observeUri().first())
            assertFalse(File(Uri.parse(stored).path!!).exists())
        } finally { source.delete(); accounts.activate(a); prefs.clear(); db.close() }
    }

    @Test fun lateCropCannotSaveUnderAnotherAccount() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val accounts = AccountStore(db); val prefs = ProfilePhotoPrefs(context, accounts, photos)
        val a = owner(); val b = owner(); val source = image()
        try {
            accounts.activate(b)
            try { prefs.saveUri(Uri.fromFile(source).toString(), a); fail("Late crop accepted") }
            catch (_: IllegalStateException) { }
            assertNull(prefs.observeUri().first())
            accounts.activate(a); assertNull(prefs.observeUri().first())
        } finally { source.delete(); db.close() }
    }
}

package com.example.teammaravillaapp.regression

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.teammaravillaapp.page.help.ManualPdf
import org.junit.Assert.*
import org.junit.Test

class ManualPdfTests {
    @Test fun installedManualAssetCanBeRenderedAndTemporaryCopiesAreRemoved() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val before = context.cacheDir.listFiles()!!.filter { it.name.startsWith("manual_") }.toSet()
        val page = ManualPdf.render(context,0)
        try {
            assertTrue(page.count > 0)
            assertEquals(0,page.index)
            assertTrue(page.bitmap.width > 0)
            assertEquals(before,context.cacheDir.listFiles()!!.filter { it.name.startsWith("manual_") }.toSet())
        } finally { page.bitmap.recycle() }
    }

    @Test fun restoredPageIsClampedToUpdatedDocumentLength() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val page = ManualPdf.render(context,Int.MAX_VALUE)
        try { assertEquals(page.count - 1,page.index) }
        finally { page.bitmap.recycle() }
    }
}

package com.example.teammaravillaapp.page.help

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File

internal object ManualPdf {
    data class Page(val bitmap: Bitmap, val index: Int, val count: Int)

    /** Called on Dispatchers.IO. A private copy always reflects the currently installed asset. */
    fun render(context: Context, requestedPage: Int): Page {
        val file = File.createTempFile("manual_", ".pdf", context.cacheDir)
        try {
            context.assets.open("TeamMaravilla_Manual.pdf").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = try { PdfRenderer(descriptor) } catch (error: Exception) {
                descriptor.close()
                throw error
            }
            renderer.use { pdf ->
                check(pdf.pageCount > 0)
                val index = requestedPage.coerceIn(0, pdf.pageCount - 1)
                pdf.openPage(index).use { page ->
                    val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                    try { page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
                    catch (error: Exception) { bitmap.recycle(); throw error }
                    return Page(bitmap, index, pdf.pageCount)
                }
            }
        } finally { file.delete() }
    }
}

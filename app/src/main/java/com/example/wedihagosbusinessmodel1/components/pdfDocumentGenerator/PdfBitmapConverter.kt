package com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

class PdfBitmapConverter(
    private val context: Context
){
    private var renderer: PdfRenderer? = null

    private val density = context.resources.displayMetrics.density
    private val scale = density * 2 // You can adjust this factor

    suspend fun pdfToBitmap(pdfPath: Uri): List<Bitmap> {
        return withContext(Dispatchers.IO) {
            renderer?.close()

            context.contentResolver.openFileDescriptor(pdfPath, "r")?.use { descriptor ->
                with(PdfRenderer(descriptor)) {
                    renderer = this

                    return@withContext (0 until pageCount).map { index ->
                        async {
                            openPage(index).use { page ->
                                val bitmap = createBitmap(
                                    (page.width * scale).toInt(),
                                    (page.height * scale).toInt()
                                )

                                val canvas = Canvas(bitmap)
                                canvas.drawColor(Color.WHITE)

// Adjust the rendering with transformation matrix
                                page.render(
                                    bitmap,
                                    null,
                                    null,
                                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                                )

                                bitmap

                            }
                        }
                    }.awaitAll()
                }
            }
            return@withContext emptyList()
        }
    }
}
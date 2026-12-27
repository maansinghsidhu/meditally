package com.northfield.meditally.data.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedBillDocument(
    val displayName: String,
    val previewBitmap: Bitmap?,
    val extractedText: String,
    val isPdf: Boolean,
)

/**
 * Safely opens shared/picked portal PDFs (`PdfRenderer`) and images with strict byte caps (`<= 15 MB`),
 * then executes on-device ML Kit Text Recognition offline.
 */
class PortalPdfAndOcrHelper(private val context: Context) {

    companion object {
        private const val MAX_PORTAL_FILE_BYTES = 15L * 1024L * 1024L
        private const val MAX_RENDER_WIDTH = 1440
    }

    suspend fun ingestUri(uri: Uri): Result<ImportedBillDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
            val isPdf = mime.contains("pdf") || uri.toString().lowercase().endsWith(".pdf")

            val tempFile = copyUriBounded(uri, if (isPdf) "portal_bill.pdf" else "bill_photo.img")
            val bitmap = if (isPdf) {
                renderFirstPdfPage(tempFile)
            } else {
                decodeSampledBitmap(tempFile)
            }
            val ocrText = if (bitmap != null) {
                runOnDeviceOcr(bitmap)
            } else {
                ""
            }
            tempFile.delete()
            ImportedBillDocument(
                displayName = uri.lastPathSegment ?: if (isPdf) "Portal Bill PDF" else "Bill Image",
                previewBitmap = bitmap,
                extractedText = ocrText,
                isPdf = isPdf,
            )
        }
    }

    suspend fun runOnDeviceOcr(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        runCatching {
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val input = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(input).await()
            result.text
        }.getOrDefault("")
    }

    private fun copyUriBounded(uri: Uri, targetName: String): File {
        val outFile = File(context.cacheDir, targetName)
        val input = context.contentResolver.openInputStream(uri)
            ?: error("Unable to open selected document.")
        input.use { stream ->
            streamToFileBounded(stream, outFile)
        }
        return outFile
    }

    private fun streamToFileBounded(input: java.io.InputStream, outFile: File) {
        FileOutputStream(outFile).use { output ->
            val buffer = ByteArray(8192)
            var total = 0L
            var read = input.read(buffer)
            while (read > 0) {
                total += read
                require(total <= MAX_PORTAL_FILE_BYTES) {
                    "File exceeds 15 MB portal import limit."
                }
                output.write(buffer, 0, read)
                read = input.read(buffer)
            }
        }
    }

    private fun renderFirstPdfPage(pdfFile: File): Bitmap? {
        val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                if (renderer.pageCount <= 0) return null
                renderer.openPage(0).use { page ->
                    val scale = (MAX_RENDER_WIDTH.toFloat() / page.width.coerceAtLeast(1)).coerceAtMost(2f)
                    val w = (page.width * scale).toInt().coerceAtLeast(1)
                    val h = (page.height * scale).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    Canvas(bitmap).drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    return bitmap
                }
            }
        }
    }

    private fun decodeSampledBitmap(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sample = 1
        while (bounds.outWidth / sample > MAX_RENDER_WIDTH) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(file.absolutePath, opts)
    }
}

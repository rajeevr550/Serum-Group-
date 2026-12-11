package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Persists user-picked Lab Logo and Doctor Signature images inside app-private filesDir
 * using the zero-permission Android Photo Picker URI stream (no storage permissions needed).
 */
object LabImageStorage {

    const val FILE_LAB_LOGO = "lab_logo.png"
    const val FILE_DOCTOR_SIGNATURE = "doctor_signature.png"

    fun savePickedImage(
        context: Context,
        sourceUri: Uri,
        targetFileName: String,
        maxDimensionPx: Int = 420
    ): String? {
        return runCatching {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sampleSize = 1
            while (max(srcW / sampleSize, srcH / sampleSize) > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return null

            val longest = max(decoded.width, decoded.height)
            val finalBitmap = if (longest > maxDimensionPx) {
                val scale = maxDimensionPx.toFloat() / longest.toFloat()
                val newW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                val newH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, newW, newH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val brandingDir = File(context.filesDir, "lab_branding").apply { mkdirs() }
            val outFile = File(brandingDir, targetFileName)
            FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            finalBitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun loadBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun deleteImage(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }
}

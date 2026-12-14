package com.ulrezaj.ozm_ai.data.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.ulrezaj.ozm_ai.data.model.FileMetadata
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import kotlin.math.max

class ImageLoaderDataSource(
    private val context: Context
) {

    data class LoadResult(
        val image: GrayImage,
        val metadata: FileMetadata
    )

    fun loadFromUri(uri: Uri): LoadResult {
        var fileName = "unknown"
        var fileSize = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1) fileName = cursor.getString(nameIndex) ?: "unknown"
                if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
            }
        }

        val mimeType = context.contentResolver.getType(uri) ?: "image/*"

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }

        val rawWidth = options.outWidth.coerceAtLeast(1)
        val rawHeight = options.outHeight.coerceAtLeast(1)

        val maxDim = max(rawWidth, rawHeight)
        var sampleSize = 1
        if (maxDim > 512) {
            sampleSize = maxDim / 512
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }

        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IllegalArgumentException("Could not decode bitmap from Uri: $uri")

        val width = bitmap.width
        val height = bitmap.height

        val pixels = FloatArray(width * height)
        var sumBrightness = 0f

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = bitmap.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                val gray = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                pixels[y * width + x] = gray
                sumBrightness += gray
            }
        }

        val avgBrightness = sumBrightness / (width * height)
        val processedPixels = FloatArray(width * height)
        val isLightBackground = avgBrightness > 0.5f

        for (i in pixels.indices) {
            var p = if (isLightBackground) 1f - pixels[i] else pixels[i]
            if (p < 0.15f) {
                p = 0f
            }
            processedPixels[i] = p
        }

        val grayImage = GrayImage(width, height, processedPixels)
        val metadata = FileMetadata(
            name = fileName,
            type = mimeType,
            width = width,
            height = height,
            sizeBytes = fileSize
        )

        return LoadResult(grayImage, metadata)
    }
}

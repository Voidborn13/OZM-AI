package com.ulrezaj.ozm_ai.data.saver

import android.graphics.Bitmap
import com.ulrezaj.ozm_ai.data.encoder.BmpEncoder
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import java.io.File
import java.io.FileOutputStream

class ImageSaver(
    private val bmpEncoder: BmpEncoder = BmpEncoder()
) {

    fun saveAsPng(image: GrayImage, file: File) {
        val bitmap = grayImageToBitmap(image)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
    }

    fun saveAsJpg(image: GrayImage, file: File, quality: Int = 90) {
        val bitmap = grayImageToBitmap(image)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        bitmap.recycle()
    }

    fun saveAsBmp(image: GrayImage, file: File) {
        FileOutputStream(file).use { out ->
            bmpEncoder.encode(image, out)
        }
    }

    private fun grayImageToBitmap(image: GrayImage): Bitmap {
        val bitmap = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888)
        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                val v = (image[x, y].coerceIn(0f, 1f) * 255f).toInt()
                val color = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
                bitmap.setPixel(x, y, color)
            }
        }
        return bitmap
    }
}

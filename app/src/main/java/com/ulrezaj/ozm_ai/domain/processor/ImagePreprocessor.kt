package com.ulrezaj.ozm_ai.domain.processor

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class ImagePreprocessor {

    /**
     * Preprocesses a grayscale image:
     * 1. Crops to the bounding box of non-zero (digit) pixels.
     * 2. Resizes/fits maintaining aspect ratio into 20x20.
     * 3. Centers into 28x28 canvas.
     */
    fun process(image: GrayImage, threshold: Float = 0.05f): GrayImage {
        var minX = image.width
        var maxX = -1
        var minY = image.height
        var maxY = -1

        for (y in 0 until image.height) {
            for (x in 0 until image.width) {
                val p = image[x, y]
                if (p > threshold) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return GrayImage(28, 28, FloatArray(28 * 28))
        }

        val cropWidth = maxX - minX + 1
        val cropHeight = maxY - minY + 1

        val croppedPixels = FloatArray(cropWidth * cropHeight)
        for (cy in 0 until cropHeight) {
            for (cx in 0 until cropWidth) {
                croppedPixels[cy * cropWidth + cx] = image[minX + cx, minY + cy]
            }
        }
        val croppedImage = GrayImage(cropWidth, cropHeight, croppedPixels)

        val targetSize = 20
        val scale = targetSize.toFloat() / max(cropWidth, cropHeight)
        val scaledWidth = max(1, (cropWidth * scale).roundToInt())
        val scaledHeight = max(1, (cropHeight * scale).roundToInt())

        val resizedPixels = FloatArray(scaledWidth * scaledHeight)
        for (y in 0 until scaledHeight) {
            for (x in 0 until scaledWidth) {
                val srcX = min(cropWidth - 1, (x / scale).toInt())
                val srcY = min(cropHeight - 1, (y / scale).toInt())
                resizedPixels[y * scaledWidth + x] = croppedImage[srcX, srcY]
            }
        }

        val canvasSize = 28
        val canvasPixels = FloatArray(canvasSize * canvasSize)
        val offsetX = (canvasSize - scaledWidth) / 2
        val offsetY = (canvasSize - scaledHeight) / 2

        for (y in 0 until scaledHeight) {
            for (x in 0 until scaledWidth) {
                val targetX = x + offsetX
                val targetY = y + offsetY
                if (targetX in 0 until canvasSize && targetY in 0 until canvasSize) {
                    canvasPixels[targetY * canvasSize + targetX] = resizedPixels[y * scaledWidth + x]
                }
            }
        }

        return GrayImage(canvasSize, canvasSize, canvasPixels)
    }
}

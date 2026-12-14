package com.ulrezaj.ozm_ai.domain.processor

import com.ulrezaj.ozm_ai.domain.model.GrayImage

class FeatureExtractor {

    /**
     * Extracts 196 features from an image using a 14x14 grid.
     * Returns a FloatArray of size 196 containing the average intensity of each cell.
     */
    fun extract(image: GrayImage): FloatArray {
        val gridSize = 14
        val features = FloatArray(gridSize * gridSize)

        var featureIndex = 0
        for (gy in 0 until gridSize) {
            val srcYMin = (gy * image.height) / gridSize
            val srcYMax = maxOf(srcYMin, ((gy + 1) * image.height - 1) / gridSize)

            for (gx in 0 until gridSize) {
                val srcXMin = (gx * image.width) / gridSize
                val srcXMax = maxOf(srcXMin, ((gx + 1) * image.width - 1) / gridSize)

                var sum = 0f
                var count = 0
                for (y in srcYMin..srcYMax) {
                    for (x in srcXMin..srcXMax) {
                        sum += image[x, y]
                        count++
                    }
                }
                features[featureIndex++] = if (count > 0) sum / count else 0f
            }
        }

        return features
    }
}

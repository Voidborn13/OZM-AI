package com.ulrezaj.ozm_ai.domain.processor

import com.ulrezaj.ozm_ai.domain.model.GrayImage

class FeatureExtractor {

    /**
     * Extracts 49 features from a 28x28 image using a 7x7 grid.
     * Each cell in the 7x7 grid is 4x4 pixels.
     * Returns a FloatArray of size 49 containing the average intensity of each cell.
     */
    fun extract(image: GrayImage): FloatArray {
        val gridSize = 7
        val cellSize = 4
        val features = FloatArray(gridSize * gridSize)

        var featureIndex = 0
        for (gy in 0 until gridSize) {
            for (gx in 0 until gridSize) {
                var sum = 0f
                val startX = gx * cellSize
                val startY = gy * cellSize

                for (y in 0 until cellSize) {
                    for (x in 0 until cellSize) {
                        sum += image[startX + x, startY + y]
                    }
                }
                features[featureIndex++] = sum / (cellSize * cellSize)
            }
        }

        return features
    }
}

package com.ulrezaj.ozm_ai.domain

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork
import com.ulrezaj.ozm_ai.domain.processor.FeatureExtractor
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import org.junit.Assert.*
import org.junit.Test

class DomainUnitTest {

    @Test
    fun testGrayImageCreation() {
        val pixels = FloatArray(100) { 0.5f }
        val image = GrayImage(10, 10, pixels)
        assertEquals(10, image.width)
        assertEquals(10, image.height)
        assertEquals(0.5f, image[5, 5], 0.001f)
    }

    @Test
    fun testImagePreprocessor() {
        val pixels = FloatArray(28 * 28) { 0f }
        for (y in 10..15) {
            for (x in 10..15) {
                pixels[y * 28 + x] = 1.0f
            }
        }
        val image = GrayImage(28, 28, pixels)
        val preprocessor = ImagePreprocessor()
        val processed = preprocessor.process(image)

        assertEquals(28, processed.width)
        assertEquals(28, processed.height)
    }

    @Test
    fun testFeatureExtractor() {
        val pixels = FloatArray(28 * 28) { 0.1f }
        val image = GrayImage(28, 28, pixels)
        val extractor = FeatureExtractor()
        val features = extractor.extract(image)

        assertEquals(49, features.size)
        assertEquals(0.1f, features[0], 0.001f)
    }

    @Test
    fun testNeuralNetworkForwardAndTrain() {
        val nn = NeuralNetwork(inputSize = 49, hiddenSize = 16, outputSize = 10)
        val inputs = FloatArray(49) { 0.2f }
        
        val output = nn.predict(inputs)
        assertEquals(10, output.size)
        val sum = output.sum()
        assertEquals(1.0f, sum, 0.01f)

        val loss = nn.trainSample(inputs, 3, 0.01f)
        assertTrue(loss > 0f)
    }
}

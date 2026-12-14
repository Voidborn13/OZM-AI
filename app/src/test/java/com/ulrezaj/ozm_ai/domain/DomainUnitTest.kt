package com.ulrezaj.ozm_ai.domain

import com.ulrezaj.ozm_ai.domain.model.ConfusionMatrix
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
    fun testEmptyImageProcessing() {
        val image = GrayImage(28, 28, FloatArray(28 * 28) { 0f })
        val preprocessor = ImagePreprocessor()
        val processed = preprocessor.process(image)
        val extractor = FeatureExtractor()
        val features = extractor.extract(processed)

        assertEquals(28, processed.width)
        assertEquals(28, processed.height)
        assertEquals(196, features.size)
        for (f in features) {
            assertEquals(0f, f, 0.001f)
        }
    }

    @Test
    fun testExactly196Features() {
        val image = GrayImage(28, 28, FloatArray(28 * 28) { 0.5f })
        val extractor = FeatureExtractor()
        val features = extractor.extract(image)

        assertEquals(196, features.size)
        for (f in features) {
            assertEquals(0.5f, f, 0.001f)
        }
    }

    @Test
    fun testDigitPositionInvariance() {
        val pixels1 = FloatArray(28 * 28) { 0f }
        for (y in 2..7) {
            for (x in 2..7) {
                pixels1[y * 28 + x] = 1.0f
            }
        }
        val image1 = GrayImage(28, 28, pixels1)

        val pixels2 = FloatArray(28 * 28) { 0f }
        for (y in 20..25) {
            for (x in 20..25) {
                pixels2[y * 28 + x] = 1.0f
            }
        }
        val image2 = GrayImage(28, 28, pixels2)

        val preprocessor = ImagePreprocessor()
        val processed1 = preprocessor.process(image1)
        val processed2 = preprocessor.process(image2)

        val extractor = FeatureExtractor()
        val features1 = extractor.extract(processed1)
        val features2 = extractor.extract(processed2)

        assertEquals(196, features1.size)
        assertEquals(196, features2.size)

        for (i in features1.indices) {
            assertEquals(features1[i], features2[i], 0.05f)
        }
    }

    @Test
    fun testSoftmaxProbabilitiesSumTo1() {
        val nn = NeuralNetwork()
        val inputs = FloatArray(196) { (it % 7) * 0.1f }
        val probs = nn.predict(inputs)

        assertEquals(10, probs.size)
        val sum = probs.sum()
        assertEquals(1.0f, sum, 0.001f)
        for (p in probs) {
            assertTrue(p in 0f..1f)
        }
    }

    @Test
    fun testNeuralNetworkTrainingOnSmallDataset() {
        val nn = NeuralNetwork(inputSize = 196, hiddenSize = 16, outputSize = 10)
        
        val sample1Inputs = FloatArray(196) { 0.1f }
        val sample1Label = 2

        val sample2Inputs = FloatArray(196) { 0.8f }
        val sample2Label = 7

        val initialLoss1 = nn.trainSample(sample1Inputs, sample1Label, 0.05f)
        val initialLoss2 = nn.trainSample(sample2Inputs, sample2Label, 0.05f)

        var finalLoss1 = initialLoss1
        var finalLoss2 = initialLoss2
        repeat(50) {
            finalLoss1 = nn.trainSample(sample1Inputs, sample1Label, 0.05f)
            finalLoss2 = nn.trainSample(sample2Inputs, sample2Label, 0.05f)
        }

        assertTrue(finalLoss1 < initialLoss1)
        assertTrue(finalLoss2 < initialLoss2)
    }

    @Test
    fun testConfusionMatrix() {
        val matrix = ConfusionMatrix()
        matrix.add(2, 2)
        matrix.add(2, 5)
        assertEquals(1, matrix.matrix[2][2])
        assertEquals(1, matrix.matrix[2][5])
        assertEquals(0, matrix.matrix[0][0])
    }
}

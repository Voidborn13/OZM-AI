package com.ulrezaj.ozm_ai

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork
import com.ulrezaj.ozm_ai.domain.processor.FeatureExtractor
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream

class MnistAccuracyTest {

    private fun findAssetFile(name: String): File {
        val f1 = File("src/main/assets", name)
        if (f1.exists()) return f1
        val f2 = File("app/src/main/assets", name)
        if (f2.exists()) return f2
        val f3 = File("OZMAI/app/src/main/assets", name)
        if (f3.exists()) return f3
        error("Asset file $name not found in search paths")
    }

    private data class TestSample(val features: FloatArray, val label: Int)

    @Test
    fun testMnistAccuracyAbove85Percent() {
        val preprocessor = ImagePreprocessor()
        val extractor = FeatureExtractor()

        val trainImageFile = findAssetFile("train-images.idx3-ubyte")
        val trainLabelFile = findAssetFile("train-labels.idx1-ubyte")

        val trainImagesDis = DataInputStream(FileInputStream(trainImageFile))
        val trainLabelsDis = DataInputStream(FileInputStream(trainLabelFile))

        trainImagesDis.readInt()
        val numTrainImages = trainImagesDis.readInt()
        val rows = trainImagesDis.readInt()
        val cols = trainImagesDis.readInt()

        trainLabelsDis.readInt()
        trainLabelsDis.readInt()

        val trainSamplesToLoad = minOf(10000, numTrainImages)
        val trainSamples = ArrayList<TestSample>(trainSamplesToLoad)
        val pixelBuffer = ByteArray(rows * cols)

        for (i in 0 until trainSamplesToLoad) {
            trainImagesDis.readFully(pixelBuffer)
            val label = trainLabelsDis.readByte().toInt() and 0xFF
            val pixels = FloatArray(rows * cols) { p -> (pixelBuffer[p].toInt() and 0xFF) / 255f }
            val rawImage = GrayImage(cols, rows, pixels)
            val prep = preprocessor.process(rawImage)
            val features = extractor.extract(prep)
            trainSamples.add(TestSample(features, label))
        }
        trainImagesDis.close()
        trainLabelsDis.close()

        val testImageFile = findAssetFile("t10k-images.idx3-ubyte")
        val testLabelFile = findAssetFile("t10k-labels.idx1-ubyte")

        val testImagesDis = DataInputStream(FileInputStream(testImageFile))
        val testLabelsDis = DataInputStream(FileInputStream(testLabelFile))

        testImagesDis.readInt()
        val numTestImages = testImagesDis.readInt()
        testImagesDis.readInt()
        testImagesDis.readInt()

        testLabelsDis.readInt()
        testLabelsDis.readInt()

        val testSamplesToLoad = minOf(2000, numTestImages)
        val testSamples = ArrayList<TestSample>(testSamplesToLoad)

        for (i in 0 until testSamplesToLoad) {
            testImagesDis.readFully(pixelBuffer)
            val label = testLabelsDis.readByte().toInt() and 0xFF
            val pixels = FloatArray(rows * cols) { p -> (pixelBuffer[p].toInt() and 0xFF) / 255f }
            val rawImage = GrayImage(cols, rows, pixels)
            val prep = preprocessor.process(rawImage)
            val features = extractor.extract(prep)
            testSamples.add(TestSample(features, label))
        }
        testImagesDis.close()
        testLabelsDis.close()

        val sampleFeatureSize = extractor.extract(GrayImage(28, 28, FloatArray(28 * 28))).size
        val nn = NeuralNetwork(inputSize = sampleFeatureSize, hiddenSize = 64, outputSize = 10)
        val learningRate = 0.1f

        for (epoch in 1..5) {
            val shuffled = trainSamples.shuffled()
            for (sample in shuffled) {
                nn.trainSample(sample.features, sample.label, learningRate)
            }
        }

        var correct = 0
        for (sample in testSamples) {
            val probs = nn.predict(sample.features)
            var pred = 0
            var maxP = probs[0]
            for (i in 1..9) {
                if (probs[i] > maxP) {
                    maxP = probs[i]
                    pred = i
                }
            }
            if (pred == sample.label) {
                correct++
            }
        }

        val accuracy = correct.toFloat() / testSamples.size
        println("MNIST Test Accuracy after 5 epochs: ${(accuracy * 100)}%")
        assertTrue("Accuracy should be > 85%, but was ${(accuracy * 100)}%", accuracy > 0.85f)
    }
}

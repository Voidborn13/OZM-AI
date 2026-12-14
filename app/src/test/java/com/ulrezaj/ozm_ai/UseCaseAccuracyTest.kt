package com.ulrezaj.ozm_ai

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork
import com.ulrezaj.ozm_ai.domain.processor.FeatureExtractor
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import com.ulrezaj.ozm_ai.domain.repository.TrainingSample
import com.ulrezaj.ozm_ai.domain.usecase.RecognizeDigitUseCase
import com.ulrezaj.ozm_ai.domain.usecase.TrainNetworkUseCase
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream

class UseCaseAccuracyTest {

    private fun findAssetFile(name: String): File {
        val f1 = File("src/main/assets", name)
        if (f1.exists()) return f1
        val f2 = File("app/src/main/assets", name)
        if (f2.exists()) return f2
        val f3 = File("OZMAI/app/src/main/assets", name)
        if (f3.exists()) return f3
        error("Asset file $name not found")
    }

    private inner class MockDigitRepository : DigitRepository {
        private var savedNetwork: NeuralNetwork? = null

        override suspend fun loadTrainDataset(): List<TrainingSample> {
            return loadDataset("train-images.idx3-ubyte", "train-labels.idx1-ubyte", 10000)
        }

        override suspend fun loadTestDataset(): List<TrainingSample> {
            return loadDataset("t10k-images.idx3-ubyte", "t10k-labels.idx1-ubyte", 2000)
        }

        override suspend fun saveNetwork(network: NeuralNetwork) {
            savedNetwork = network
        }

        override suspend fun loadNetwork(): NeuralNetwork? {
            return savedNetwork
        }

        private fun loadDataset(imageFileName: String, labelFileName: String, maxSamples: Int): List<TrainingSample> {
            val imageDis = DataInputStream(FileInputStream(findAssetFile(imageFileName)))
            val labelDis = DataInputStream(FileInputStream(findAssetFile(labelFileName)))

            imageDis.readInt()
            val numImages = imageDis.readInt()
            val rows = imageDis.readInt()
            val cols = imageDis.readInt()

            labelDis.readInt()
            labelDis.readInt()

            val samplesToLoad = minOf(maxSamples, numImages)
            val samples = ArrayList<TrainingSample>(samplesToLoad)
            val pixelBuffer = ByteArray(rows * cols)

            repeat(samplesToLoad) {
                imageDis.readFully(pixelBuffer)
                val label = labelDis.readByte().toInt() and 0xFF
                val pixels = FloatArray(rows * cols) { p -> (pixelBuffer[p].toInt() and 0xFF) / 255f }
                samples.add(TrainingSample(GrayImage(cols, rows, pixels), label))
            }
            imageDis.close()
            labelDis.close()

            return samples
        }
    }

    @Test
    fun testTrainNetworkUseCase14x14Accuracy() = runBlocking {
        val repo = MockDigitRepository()
        val preprocessor = ImagePreprocessor()
        val extractor = FeatureExtractor()

        val trainUseCase = TrainNetworkUseCase(repo, preprocessor, extractor)
        val recognizeUseCase = RecognizeDigitUseCase(repo, preprocessor, extractor)

        val finalProgress = trainUseCase(epochs = 15, sampleSize = 10000, learningRate = 0.1f).last()
        println("14x14 Grid Training Progress Accuracy: ${finalProgress.accuracy * 100}%")

        val testData = repo.loadTestDataset()
        var correct = 0
        for (sample in testData) {
            val rec = recognizeUseCase(sample.image)
            if (rec.digit == sample.label) {
                correct++
            }
        }
        val accuracy14 = correct.toFloat() / testData.size
        println("14x14 Grid Test Accuracy: ${(accuracy14 * 100)}%")

        assertTrue("14x14 Accuracy should be > 90%, but was ${(accuracy14 * 100)}%", accuracy14 > 0.90f)
    }
}

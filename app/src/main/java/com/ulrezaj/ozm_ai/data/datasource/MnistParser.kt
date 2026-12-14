package com.ulrezaj.ozm_ai.data.datasource

import android.content.Context
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import com.ulrezaj.ozm_ai.domain.repository.TrainingSample
import java.io.DataInputStream
import java.io.InputStream

class MnistParser(
    private val context: Context,
    private val preprocessor: ImagePreprocessor = ImagePreprocessor()
) {

    fun loadTrainDataset(maxSamples: Int = 10000): List<TrainingSample> {
        return loadDataset("train-images.idx3-ubyte", "train-labels.idx1-ubyte", maxSamples)
    }

    fun loadTestDataset(maxSamples: Int = 2000): List<TrainingSample> {
        return loadDataset("t10k-images.idx3-ubyte", "t10k-labels.idx1-ubyte", maxSamples)
    }

    private fun loadDataset(imageFileName: String, labelFileName: String, maxSamples: Int): List<TrainingSample> {
        val imageStream = openAssetStream(imageFileName)
        val labelStream = openAssetStream(labelFileName)

        val imageDis = DataInputStream(imageStream)
        val labelDis = DataInputStream(labelStream)

        // Read images header
        imageDis.readInt() // magic
        val numImages = imageDis.readInt()
        val rows = imageDis.readInt()
        val cols = imageDis.readInt()

        // Read labels header
        labelDis.readInt() // magic
        val numLabels = labelDis.readInt()

        require(numImages == numLabels) { "Number of images and labels must match" }

        val samplesToLoad = minOf(maxSamples, numImages)
        val samples = ArrayList<TrainingSample>(samplesToLoad)

        val imageSize = rows * cols
        val pixelBuffer = ByteArray(imageSize)

        for (i in 0 until samplesToLoad) {
            imageDis.readFully(pixelBuffer)
            val label = labelDis.readByte().toInt() and 0xFF

            val pixels = FloatArray(imageSize)
            for (p in 0 until imageSize) {
                pixels[p] = (pixelBuffer[p].toInt() and 0xFF) / 255f
            }

            val rawImage = GrayImage(cols, rows, pixels)
            val preprocessedImage = preprocessor.process(rawImage)

            samples.add(TrainingSample(preprocessedImage, label))
        }

        imageDis.close()
        labelDis.close()

        return samples
    }

    private fun openAssetStream(fileName: String): InputStream {
        return context.assets.open(fileName)
    }
}

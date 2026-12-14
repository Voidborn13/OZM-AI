package com.ulrezaj.ozm_ai.data.repository

import android.content.Context
import com.ulrezaj.ozm_ai.data.datasource.MnistParser
import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import com.ulrezaj.ozm_ai.domain.repository.TrainingSample
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class DigitRepositoryImpl(
    private val context: Context,
    private val mnistParser: MnistParser = MnistParser(context)
) : DigitRepository {

    private val weightFile: File by lazy {
        File(context.filesDir, "neural_network_weights.dat")
    }

    override suspend fun loadTrainDataset(): List<TrainingSample> = withContext(Dispatchers.IO) {
        mnistParser.loadTrainDataset(10000)
    }

    override suspend fun loadTestDataset(): List<TrainingSample> = withContext(Dispatchers.IO) {
        mnistParser.loadTestDataset(2000)
    }

    override suspend fun saveNetwork(network: NeuralNetwork) = withContext(Dispatchers.IO) {
        DataOutputStream(FileOutputStream(weightFile)).use { dos ->
            dos.writeInt(network.inputSize)
            dos.writeInt(network.hiddenSize)
            dos.writeInt(network.outputSize)

            for (h in 0 until network.hiddenSize) {
                val row = network.weightsHidden[h]
                for (i in 0 until network.inputSize) {
                    dos.writeFloat(row[i])
                }
            }
            for (h in 0 until network.hiddenSize) {
                dos.writeFloat(network.biasesHidden[h])
            }

            for (o in 0 until network.outputSize) {
                val row = network.weightsOutput[o]
                for (h in 0 until network.hiddenSize) {
                    dos.writeFloat(row[h])
                }
            }
            for (o in 0 until network.outputSize) {
                dos.writeFloat(network.biasesOutput[o])
            }
        }
    }

    override suspend fun loadNetwork(): NeuralNetwork? = withContext(Dispatchers.IO) {
        if (!weightFile.exists()) return@withContext null

        try {
            DataInputStream(FileInputStream(weightFile)).use { dis ->
                val inputSize = dis.readInt()
                val hiddenSize = dis.readInt()
                val outputSize = dis.readInt()

                val network = NeuralNetwork(inputSize, hiddenSize, outputSize)

                for (h in 0 until hiddenSize) {
                    val row = network.weightsHidden[h]
                    for (i in 0 until inputSize) {
                        row[i] = dis.readFloat()
                    }
                }
                for (h in 0 until hiddenSize) {
                    network.biasesHidden[h] = dis.readFloat()
                }

                for (o in 0 until outputSize) {
                    val row = network.weightsOutput[o]
                    for (h in 0 until hiddenSize) {
                        row[h] = dis.readFloat()
                    }
                }
                for (o in 0 until outputSize) {
                    network.biasesOutput[o] = dis.readFloat()
                }

                network
            }
        } catch (e: Exception) {
            null
        }
    }
}

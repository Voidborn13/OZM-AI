package com.ulrezaj.ozm_ai.domain.repository

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork

data class TrainingSample(
    val image: GrayImage,
    val label: Int
)

interface DigitRepository {
    suspend fun loadTrainDataset(): List<TrainingSample>
    suspend fun loadTestDataset(): List<TrainingSample>
    suspend fun saveNetwork(network: NeuralNetwork)
    suspend fun loadNetwork(): NeuralNetwork?
}

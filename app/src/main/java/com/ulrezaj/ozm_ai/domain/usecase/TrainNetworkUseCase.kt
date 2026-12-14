package com.ulrezaj.ozm_ai.domain.usecase

import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork
import com.ulrezaj.ozm_ai.domain.model.TrainingProgress
import com.ulrezaj.ozm_ai.domain.processor.FeatureExtractor
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TrainNetworkUseCase(
    private val repository: DigitRepository,
    private val preprocessor: ImagePreprocessor = ImagePreprocessor(),
    private val featureExtractor: FeatureExtractor = FeatureExtractor()
) {
    operator fun invoke(
        epochs: Int = 5,
        learningRate: Float = 0.01f
    ): Flow<TrainingProgress> = flow {
        val trainDataset = repository.loadTrainDataset()
        if (trainDataset.isEmpty()) {
            throw IllegalStateException("Training dataset is empty")
        }

        val network = repository.loadNetwork() ?: NeuralNetwork()

        val processedSamples = trainDataset.map { sample ->
            val preprocessed = preprocessor.process(sample.image)
            val features = featureExtractor.extract(preprocessed)
            Pair(features, sample.label)
        }

        for (epoch in 1..epochs) {
            var totalLoss = 0f
            var correctCount = 0

            val shuffled = processedSamples.shuffled()
            for ((features, label) in shuffled) {
                val loss = network.trainSample(features, label, learningRate)
                totalLoss += loss

                val probs = network.predict(features)
                var predLabel = 0
                var maxP = probs[0]
                for (i in 1..9) {
                    if (probs[i] > maxP) {
                        maxP = probs[i]
                        predLabel = i
                    }
                }
                if (predLabel == label) {
                    correctCount++
                }
            }

            val avgLoss = totalLoss / processedSamples.size
            val accuracy = correctCount.toFloat() / processedSamples.size

            emit(TrainingProgress(epoch, epochs, avgLoss, accuracy))
        }

        repository.saveNetwork(network)
    }
}

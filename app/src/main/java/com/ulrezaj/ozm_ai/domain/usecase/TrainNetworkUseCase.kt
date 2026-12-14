package com.ulrezaj.ozm_ai.domain.usecase

import com.ulrezaj.ozm_ai.domain.model.ConfusionMatrix
import com.ulrezaj.ozm_ai.domain.model.NeuralNetwork
import com.ulrezaj.ozm_ai.domain.model.TrainingProgress
import com.ulrezaj.ozm_ai.domain.model.TrainingStage
import com.ulrezaj.ozm_ai.domain.processor.FeatureExtractor
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TrainNetworkUseCase(
    private val repository: DigitRepository,
    private val preprocessor: ImagePreprocessor = ImagePreprocessor(),
    private val featureExtractor: FeatureExtractor = FeatureExtractor()
) {
    operator fun invoke(
        epochs: Int = 30,
        sampleSize: Int = 10000,
        learningRate: Float = 0.01f
    ): Flow<TrainingProgress> = flow {
        val startTime = System.currentTimeMillis()

        emit(TrainingProgress(TrainingStage.LOADING_DATA, 0, epochs, 0, sampleSize, 0f, 0f, 0f, 0, 0))
        val trainDataset = repository.loadTrainDataset()
        if (trainDataset.isEmpty()) {
            throw IllegalStateException("Training dataset is empty")
        }
        val limitedDataset = trainDataset.take(sampleSize)
        val totalSamples = limitedDataset.size
        currentCoroutineContext().ensureActive()

        emit(TrainingProgress(TrainingStage.PREPARING_FEATURES, 0, epochs, 0, totalSamples, 5f, 0f, 0f, System.currentTimeMillis() - startTime, 0))
        val processedSamples = ArrayList<Pair<FloatArray, Int>>(totalSamples)
        for ((idx, sample) in limitedDataset.withIndex()) {
            currentCoroutineContext().ensureActive()
            val preprocessed = preprocessor.process(sample.image)
            val features = featureExtractor.extract(preprocessed)
            processedSamples.add(Pair(features, sample.label))

            if (idx % 200 == 0) {
                val prepProgress = 5f + (idx.toFloat() / totalSamples) * 10f
                val elapsed = System.currentTimeMillis() - startTime
                emit(TrainingProgress(TrainingStage.PREPARING_FEATURES, 0, epochs, idx, totalSamples, prepProgress, 0f, 0f, elapsed, 0))
            }
        }

        val network = repository.loadNetwork() ?: NeuralNetwork()
        val totalSteps = epochs * totalSamples
        var completedSteps = 0

        for (epoch in 1..epochs) {
            currentCoroutineContext().ensureActive()
            var totalLoss = 0f
            var correctCount = 0

            val shuffled = processedSamples.shuffled()
            for ((stepInEpoch, sample) in shuffled.withIndex()) {
                currentCoroutineContext().ensureActive()
                val (features, label) = sample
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

                completedSteps++
                if (stepInEpoch % 100 == 0 || stepInEpoch == shuffled.size - 1) {
                    val overallProgress = 15f + (completedSteps.toFloat() / totalSteps) * 70f
                    val avgLoss = totalLoss / (stepInEpoch + 1)
                    val accuracy = correctCount.toFloat() / (stepInEpoch + 1)

                    val elapsed = System.currentTimeMillis() - startTime
                    val progressFraction = overallProgress / 100f
                    val etaSeconds = if (progressFraction > 0.01f) {
                        (((elapsed / progressFraction) - elapsed) / 1000).toLong()
                    } else 0L

                    emit(TrainingProgress(TrainingStage.TRAINING, epoch, epochs, stepInEpoch + 1, totalSamples, overallProgress, avgLoss, accuracy, elapsed, etaSeconds))
                }
            }
        }

        emit(TrainingProgress(TrainingStage.EVALUATING, epochs, epochs, totalSamples, totalSamples, 90f, 0f, 0f, System.currentTimeMillis() - startTime, 5))
        currentCoroutineContext().ensureActive()

        val testDataset = repository.loadTestDataset()
        val confusionMatrix = ConfusionMatrix()
        var testCorrect = 0
        for ((idx, sample) in testDataset.withIndex()) {
            currentCoroutineContext().ensureActive()
            val preprocessed = preprocessor.process(sample.image)
            val features = featureExtractor.extract(preprocessed)
            val probs = network.predict(features)
            var pred = 0
            var maxP = probs[0]
            for (i in 1..9) {
                if (probs[i] > maxP) {
                    maxP = probs[i]
                    pred = i
                }
            }
            confusionMatrix.add(sample.label, pred)
            if (pred == sample.label) {
                testCorrect++
            }

            if (idx % 200 == 0) {
                val evalProgress = 90f + (idx.toFloat() / testDataset.size) * 10f
                emit(TrainingProgress(TrainingStage.EVALUATING, epochs, epochs, idx, testDataset.size, evalProgress, 0f, testCorrect.toFloat() / (idx + 1), System.currentTimeMillis() - startTime, 1))
            }
        }

        repository.saveNetwork(network)
        val finalAccuracy = if (testDataset.isNotEmpty()) testCorrect.toFloat() / testDataset.size else 0f
        val totalElapsed = System.currentTimeMillis() - startTime

        emit(TrainingProgress(TrainingStage.EVALUATING, epochs, epochs, testDataset.size, testDataset.size, 100f, 0f, finalAccuracy, totalElapsed, 0))
    }
}

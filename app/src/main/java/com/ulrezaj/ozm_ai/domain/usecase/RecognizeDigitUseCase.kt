package com.ulrezaj.ozm_ai.domain.usecase

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.Recognition
import com.ulrezaj.ozm_ai.domain.processor.FeatureExtractor
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository

class RecognizeDigitUseCase(
    private val repository: DigitRepository,
    private val preprocessor: ImagePreprocessor = ImagePreprocessor(),
    private val featureExtractor: FeatureExtractor = FeatureExtractor()
) {
    suspend operator fun invoke(image: GrayImage): Recognition {
        val startTime = System.currentTimeMillis()
        
        val network = repository.loadNetwork() ?: throw IllegalStateException("Neural network is not trained or loaded")
        
        val preprocessed = preprocessor.process(image)
        val features = featureExtractor.extract(preprocessed)
        val probabilities = network.predict(features)

        var bestDigit = 0
        var maxProb = probabilities[0]
        for (i in 1..9) {
            if (probabilities[i] > maxProb) {
                maxProb = probabilities[i]
                bestDigit = i
            }
        }

        val timeMs = System.currentTimeMillis() - startTime
        return Recognition(
            digit = bestDigit,
            probabilities = probabilities,
            timeMs = timeMs
        )
    }
}

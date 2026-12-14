package com.ulrezaj.ozm_ai.domain.model

data class TrainingProgress(
    val stage: TrainingStage,
    val epoch: Int,
    val totalEpochs: Int,
    val sampleIndex: Int,
    val totalSamples: Int,
    val progressPercent: Float, // 0f to 100f
    val loss: Float,
    val accuracy: Float,
    val elapsedTimeMs: Long,
    val etaSeconds: Long,
    val confusionMatrix: ConfusionMatrix? = null,
    val finalTestAccuracy: Float? = null
)

enum class TrainingStage(val titleUk: String) {
    LOADING_DATA("Читання даних"),
    PREPARING_FEATURES("Підготовка ознак"),
    TRAINING("Навчання нейромережі"),
    EVALUATING("Перевірка точності")
}

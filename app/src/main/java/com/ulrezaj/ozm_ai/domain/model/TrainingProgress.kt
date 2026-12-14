package com.ulrezaj.ozm_ai.domain.model

data class TrainingProgress(
    val epoch: Int,
    val totalEpochs: Int,
    val loss: Float,
    val accuracy: Float
)

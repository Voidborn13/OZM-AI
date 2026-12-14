package com.ulrezaj.ozm_ai.presentation

import android.net.Uri
import com.ulrezaj.ozm_ai.data.model.FileMetadata
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.Recognition
import com.ulrezaj.ozm_ai.domain.model.TrainingProgress

data class MainUiState(
    val imageUri: Uri? = null,
    val grayImage: GrayImage? = null,
    val fileMetadata: FileMetadata? = null,
    val isTraining: Boolean = false,
    val trainingProgress: TrainingProgress? = null,
    val testAccuracy: Float? = null,
    val isRecognizing: Boolean = false,
    val recognition: Recognition? = null,
    val errorMessage: String? = null,
    val infoDialogVisible: Boolean = false,
    val successMessage: String? = null
)

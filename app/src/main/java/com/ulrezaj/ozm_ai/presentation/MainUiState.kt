package com.ulrezaj.ozm_ai.presentation

import android.net.Uri
import androidx.compose.ui.geometry.Offset
import com.ulrezaj.ozm_ai.data.model.FileMetadata
import com.ulrezaj.ozm_ai.domain.model.ConfusionMatrix
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.model.Recognition
import com.ulrezaj.ozm_ai.domain.model.TrainingProgress

data class MainUiState(
    val currentTab: NavigationTab = NavigationTab.RECOGNITION,
    val recognitionSubTab: RecognitionSubTab = RecognitionSubTab.UPLOAD,
    
    val imageUri: Uri? = null,
    val grayImage: GrayImage? = null,
    val fileMetadata: FileMetadata? = null,
    val preprocessedImage: GrayImage? = null,
    val isRecognizing: Boolean = false,
    val recognition: Recognition? = null,
    val isNetworkTrained: Boolean = false,

    val drawingStrokes: List<List<Offset>> = emptyList(),
    val currentStroke: List<Offset> = emptyList(),

    val epochs: Int = 30,
    val sampleSize: Int = 10000,
    val learningRate: Float = 0.1f,
    val trainFromScratch: Boolean = true,
    val isTraining: Boolean = false,
    val trainingProgress: TrainingProgress? = null,
    val trainingLossHistory: List<Float> = emptyList(),
    val trainingAccuracyHistory: List<Float> = emptyList(),
    val testAccuracy: Float? = null,
    val confusionMatrix: ConfusionMatrix? = null,

    val errorMessage: String? = null,
    val successMessage: String? = null,
    val infoDialogVisible: Boolean = false
)

enum class NavigationTab(val titleUk: String) {
    RECOGNITION("Розпізнавання"),
    TRAINING("Навчання")
}

enum class RecognitionSubTab(val titleUk: String) {
    UPLOAD("Завантажити"),
    DRAW("Намалювати")
}

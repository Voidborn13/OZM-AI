package com.ulrezaj.ozm_ai.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ulrezaj.ozm_ai.data.datasource.ImageLoaderDataSource
import com.ulrezaj.ozm_ai.data.saver.ImageSaver
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import com.ulrezaj.ozm_ai.domain.usecase.RecognizeDigitUseCase
import com.ulrezaj.ozm_ai.domain.usecase.TrainNetworkUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(
    private val trainNetworkUseCase: TrainNetworkUseCase,
    private val recognizeDigitUseCase: RecognizeDigitUseCase,
    private val imageLoaderDataSource: ImageLoaderDataSource,
    private val imageSaver: ImageSaver,
    private val digitRepository: DigitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun loadImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = imageLoaderDataSource.loadFromUri(uri)
                _uiState.update {
                    it.copy(
                        imageUri = uri,
                        grayImage = result.image,
                        fileMetadata = result.metadata,
                        recognition = null,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Помилка завантаження зображення: ${e.localizedMessage}") }
            }
        }
    }

    fun trainNetwork() {
        viewModelScope.launch(Dispatchers.Default) {
            _uiState.update { it.copy(isTraining = true, errorMessage = null, successMessage = null) }
            try {
                trainNetworkUseCase(epochs = 30, learningRate = 0.01f)
                    .catch { e ->
                        _uiState.update { it.copy(isTraining = false, errorMessage = "Помилка навчання: ${e.localizedMessage}") }
                    }
                    .collect { progress ->
                        _uiState.update { it.copy(trainingProgress = progress) }
                    }

                val testDataset = digitRepository.loadTestDataset()
                var correct = 0
                for (sample in testDataset) {
                    val recognition = recognizeDigitUseCase(sample.image)
                    if (recognition.digit == sample.label) {
                        correct++
                    }
                }
                val accuracy = if (testDataset.isNotEmpty()) correct.toFloat() / testDataset.size else 0f

                _uiState.update {
                    it.copy(
                        isTraining = false,
                        testAccuracy = accuracy,
                        successMessage = "Навчання успішно завершено!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isTraining = false, errorMessage = "Помилка навчання: ${e.localizedMessage}") }
            }
        }
    }

    fun recognize() {
        val image = _uiState.value.grayImage ?: return
        viewModelScope.launch(Dispatchers.Default) {
            _uiState.update { it.copy(isRecognizing = true, errorMessage = null) }
            try {
                val recognition = recognizeDigitUseCase(image)
                _uiState.update {
                    it.copy(
                        isRecognizing = false,
                        recognition = recognition
                    )
                }
            } catch (_: IllegalStateException) {
                _uiState.update {
                    it.copy(
                        isRecognizing = false,
                        errorMessage = "Мережу не навчено! Будь ласка, спочатку натисніть «Навчити мережу»."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRecognizing = false,
                        errorMessage = "Помилка розпізнавання: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun saveImage(format: String, outputDir: File) {
        val image = _uiState.value.grayImage ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(outputDir, "digit_${System.currentTimeMillis()}.$format")
                when (format.lowercase()) {
                    "png" -> imageSaver.saveAsPng(image, file)
                    "jpg", "jpeg" -> imageSaver.saveAsJpg(image, file)
                    "bmp" -> imageSaver.saveAsBmp(image, file)
                }
                _uiState.update { it.copy(successMessage = "Збережено у файл: ${file.name}") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Помилка збереження: ${e.localizedMessage}") }
            }
        }
    }

    fun setInfoDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(infoDialogVisible = visible) }
    }

    class Factory(
        private val trainNetworkUseCase: TrainNetworkUseCase,
        private val recognizeDigitUseCase: RecognizeDigitUseCase,
        private val imageLoaderDataSource: ImageLoaderDataSource,
        private val imageSaver: ImageSaver,
        private val digitRepository: DigitRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(
                    trainNetworkUseCase,
                    recognizeDigitUseCase,
                    imageLoaderDataSource,
                    imageSaver,
                    digitRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

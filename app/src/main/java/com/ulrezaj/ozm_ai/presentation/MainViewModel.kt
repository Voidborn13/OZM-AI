package com.ulrezaj.ozm_ai.presentation

import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import androidx.core.graphics.scale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ulrezaj.ozm_ai.data.datasource.ImageLoaderDataSource
import com.ulrezaj.ozm_ai.data.saver.ImageSaver
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import com.ulrezaj.ozm_ai.domain.processor.ImagePreprocessor
import com.ulrezaj.ozm_ai.domain.repository.DigitRepository
import com.ulrezaj.ozm_ai.domain.usecase.RecognizeDigitUseCase
import com.ulrezaj.ozm_ai.domain.usecase.TrainNetworkUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(
    private val trainNetworkUseCase: TrainNetworkUseCase,
    private val recognizeDigitUseCase: RecognizeDigitUseCase,
    private val imageLoaderDataSource: ImageLoaderDataSource,
    private val imageSaver: ImageSaver,
    private val digitRepository: DigitRepository,
    private val preprocessor: ImagePreprocessor = ImagePreprocessor()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var trainingJob: Job? = null

    init {
        checkNetworkTrained()
    }

    private fun checkNetworkTrained() {
        viewModelScope.launch(Dispatchers.IO) {
            val net = digitRepository.loadNetwork()
            _uiState.update { it.copy(isNetworkTrained = net != null) }
        }
    }

    fun setNavigationTab(tab: NavigationTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setRecognitionSubTab(subTab: RecognitionSubTab) {
        _uiState.update { it.copy(recognitionSubTab = subTab) }
    }

    fun loadImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = imageLoaderDataSource.loadFromUri(uri)
                val preprocessed = preprocessor.process(result.image)
                _uiState.update {
                    it.copy(
                        imageUri = uri,
                        grayImage = result.image,
                        fileMetadata = result.metadata,
                        preprocessedImage = preprocessed,
                        recognition = null,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Помилка завантаження зображення: ${e.localizedMessage}") }
            }
        }
    }

    fun startStroke(offset: Offset) {
        _uiState.update { state ->
            val newStroke = listOf(offset)
            state.copy(currentStroke = newStroke)
        }
    }

    fun dragStroke(offset: Offset) {
        _uiState.update { state ->
            state.copy(currentStroke = state.currentStroke + offset)
        }
    }

    fun endStroke() {
        _uiState.update { state ->
            if (state.currentStroke.isNotEmpty()) {
                val updatedStrokes = state.drawingStrokes + listOf(state.currentStroke)
                state.copy(drawingStrokes = updatedStrokes, currentStroke = emptyList())
            } else state
        }
        convertDrawingToGrayImage()
    }

    fun undoStroke() {
        _uiState.update { state ->
            if (state.drawingStrokes.isNotEmpty()) {
                val updatedStrokes = state.drawingStrokes.dropLast(1)
                state.copy(drawingStrokes = updatedStrokes)
            } else state
        }
        convertDrawingToGrayImage()
    }

    fun clearDrawing() {
        _uiState.update {
            it.copy(
                drawingStrokes = emptyList(),
                currentStroke = emptyList(),
                grayImage = null,
                preprocessedImage = null,
                recognition = null
            )
        }
    }

    private fun convertDrawingToGrayImage() {
        val strokes = _uiState.value.drawingStrokes
        if (strokes.isEmpty()) {
            _uiState.update { it.copy(grayImage = null, preprocessedImage = null) }
            return
        }

        val canvasSize = 280
        val bitmap = createBitmap(canvasSize, canvasSize)
        val androidCanvas = android.graphics.Canvas(bitmap)
        androidCanvas.drawColor(android.graphics.Color.BLACK)

        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            strokeWidth = canvasSize * 0.08f
            style = android.graphics.Paint.Style.STROKE
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
            isAntiAlias = true
        }

        for (stroke in strokes) {
            if (stroke.size < 2) continue
            val path = android.graphics.Path()
            path.moveTo(stroke[0].x * canvasSize, stroke[0].y * canvasSize)
            for (i in 1 until stroke.size) {
                path.lineTo(stroke[i].x * canvasSize, stroke[i].y * canvasSize)
            }
            androidCanvas.drawPath(path, paint)
        }

        val scaledBitmap = bitmap.scale(28, 28)
        val pixels = FloatArray(28 * 28)
        for (y in 0 until 28) {
            for (x in 0 until 28) {
                val pixel = scaledBitmap[x, y]
                val r = (pixel shr 16) and 0xFF
                val gray = r / 255f
                pixels[y * 28 + x] = gray
            }
        }

        val grayImage = GrayImage(28, 28, pixels)
        val preprocessed = preprocessor.process(grayImage)

        _uiState.update {
            it.copy(
                grayImage = grayImage,
                preprocessedImage = preprocessed,
                recognition = null
            )
        }
    }

    fun setTrainingParameters(epochs: Int, sampleSize: Int, learningRate: Float) {
        _uiState.update {
            it.copy(
                epochs = epochs,
                sampleSize = sampleSize,
                learningRate = learningRate
            )
        }
    }

    fun trainNetwork() {
        val state = _uiState.value
        trainingJob?.cancel()

        trainingJob = viewModelScope.launch(Dispatchers.Default) {
            _uiState.update {
                it.copy(
                    isTraining = true,
                    errorMessage = null,
                    successMessage = null,
                    trainingLossHistory = emptyList(),
                    trainingAccuracyHistory = emptyList()
                )
            }

            var lastEpoch = 0
            val lossList = mutableListOf<Float>()
            val accList = mutableListOf<Float>()

            try {
                trainNetworkUseCase(
                    epochs = state.epochs,
                    sampleSize = state.sampleSize,
                    learningRate = state.learningRate
                )
                    .catch { e ->
                        _uiState.update { it.copy(isTraining = false, errorMessage = "Помилка навчання: ${e.localizedMessage}") }
                    }
                    .collect { progress ->
                        _uiState.update { it.copy(trainingProgress = progress, isNetworkTrained = true) }
                        if (progress.epoch > lastEpoch && progress.epoch <= state.epochs) {
                            lastEpoch = progress.epoch
                            lossList.add(progress.loss)
                            accList.add(progress.accuracy)
                            _uiState.update {
                                it.copy(
                                    trainingLossHistory = lossList.toList(),
                                    trainingAccuracyHistory = accList.toList()
                                )
                            }
                        }
                    }

                val testDataset = digitRepository.loadTestDataset()
                val confusionMatrix = com.ulrezaj.ozm_ai.domain.model.ConfusionMatrix()
                var correct = 0
                for (sample in testDataset) {
                    val recognition = recognizeDigitUseCase(sample.image)
                    confusionMatrix.add(sample.label, recognition.digit)
                    if (recognition.digit == sample.label) {
                        correct++
                    }
                }
                val accuracy = if (testDataset.isNotEmpty()) correct.toFloat() / testDataset.size else 0f

                _uiState.update {
                    it.copy(
                        isTraining = false,
                        testAccuracy = accuracy,
                        confusionMatrix = confusionMatrix,
                        successMessage = "Навчання успішно завершено!",
                        isNetworkTrained = true
                    )
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    _uiState.update { it.copy(isTraining = false, errorMessage = "Помилка навчання: ${e.localizedMessage}") }
                } else {
                    _uiState.update { it.copy(isTraining = false, successMessage = "Навчання скасовано.") }
                }
            }
        }
    }

    fun cancelTraining() {
        trainingJob?.cancel()
        _uiState.update { it.copy(isTraining = false, successMessage = "Навчання скасовано користувачем.") }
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
                        errorMessage = "Мережу не навчено! Будь ласка, перейдіть до вкладки «Навчання» та натисніть «Навчити»."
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

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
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

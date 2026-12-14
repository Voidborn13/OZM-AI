package com.ulrezaj.ozm_ai.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulrezaj.ozm_ai.presentation.components.ConfusionMatrixView
import com.ulrezaj.ozm_ai.presentation.components.DrawingCanvas
import com.ulrezaj.ozm_ai.presentation.components.PreprocessedPreviewView
import com.ulrezaj.ozm_ai.presentation.components.TrainingCharts

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.loadImage(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Розпізнавання цифр (OZM-AI)") },
                actions = {
                    if (uiState.currentTab == NavigationTab.RECOGNITION && uiState.recognitionSubTab == RecognitionSubTab.UPLOAD) {
                        IconButton(
                            onClick = { viewModel.setInfoDialogVisible(true) },
                            enabled = uiState.fileMetadata != null
                        ) {
                            Text(
                                "Info",
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.fileMetadata != null) MaterialTheme.colorScheme.primary else Color.Gray
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = uiState.currentTab == tab,
                        onClick = { viewModel.setNavigationTab(tab) },
                        icon = { Text(if (tab == NavigationTab.RECOGNITION) "▶" else "🔄", fontSize = 18.sp) },
                        label = { Text(tab.titleUk) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                NavigationTab.RECOGNITION -> RecognitionScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    imagePickerLauncher = { imagePickerLauncher.launch("image/*") }
                )
                NavigationTab.TRAINING -> TrainingScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }

            uiState.errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.dismissError() }) {
                            Text("ОК")
                        }
                    }
                }
            }

            uiState.successMessage?.let { success ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = success,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.dismissError() }) {
                            Text("ОК")
                        }
                    }
                }
            }
        }

        if (uiState.infoDialogVisible && uiState.fileMetadata != null) {
            val meta = uiState.fileMetadata!!
            AlertDialog(
                onDismissRequest = { viewModel.setInfoDialogVisible(false) },
                title = { Text("Метадані файлу") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Ім'я: ${meta.name}")
                        Text("Тип: ${meta.type}")
                        Text("Роздільність: ${meta.width} x ${meta.height}")
                        Text("Розмір: ${meta.sizeBytes} байт")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.setInfoDialogVisible(false) }) {
                        Text("Закрити")
                    }
                }
            )
        }
    }
}

@Composable
fun RecognitionScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    imagePickerLauncher: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SecondaryTabRow(selectedTabIndex = uiState.recognitionSubTab.ordinal) {
            RecognitionSubTab.entries.forEach { subTab ->
                Tab(
                    selected = uiState.recognitionSubTab == subTab,
                    onClick = { viewModel.setRecognitionSubTab(subTab) },
                    text = { Text(subTab.titleUk) }
                )
            }
        }

        if (!uiState.isNetworkTrained) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Мережу ще не навчено! Будь ласка, перейдіть до розділу «Навчання».")
                    Button(onClick = { viewModel.setNavigationTab(NavigationTab.TRAINING) }) {
                        Text("Перейти до Навчання")
                    }
                }
            }
        }

        when (uiState.recognitionSubTab) {
            RecognitionSubTab.UPLOAD -> {
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.DarkGray)
                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.imageUri != null) {
                        val bitmap = remember(uiState.imageUri) {
                            try {
                                val stream = context.contentResolver.openInputStream(uiState.imageUri)
                                android.graphics.BitmapFactory.decodeStream(stream)
                            } catch (_: Exception) {
                                null
                            }
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Завантажене зображення",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("Попередній перегляд недоступний", color = Color.White)
                        }
                    } else {
                        Text(
                            text = "Зображення не вибрано.\nНатисніть «Завантажити»",
                            color = Color.LightGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = imagePickerLauncher,
                        enabled = !uiState.isTraining && !uiState.isRecognizing,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Завантажити")
                    }

                    Button(
                        onClick = { viewModel.recognize() },
                        enabled = !uiState.isTraining && !uiState.isRecognizing && uiState.grayImage != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Розпізнати")
                    }
                }
            }

            RecognitionSubTab.DRAW -> {
                DrawingCanvas(
                    strokes = uiState.drawingStrokes,
                    currentStroke = uiState.currentStroke,
                    onStrokeStart = { viewModel.startStroke(it) },
                    onStrokeDrag = { viewModel.dragStroke(it) },
                    onStrokeEnd = { viewModel.endStroke() },
                    modifier = Modifier.size(240.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.undoStroke() },
                        enabled = uiState.drawingStrokes.isNotEmpty() && !uiState.isRecognizing,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Відмінити")
                    }

                    OutlinedButton(
                        onClick = { viewModel.clearDrawing() },
                        enabled = uiState.drawingStrokes.isNotEmpty() && !uiState.isRecognizing,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Очистити")
                    }

                    Button(
                        onClick = { viewModel.recognize() },
                        enabled = !uiState.isTraining && !uiState.isRecognizing && uiState.grayImage != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Розпізнати")
                    }
                }
            }
        }

        uiState.recognition?.let { recognition ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Розпізнана цифра: ${recognition.digit}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = "Час обчислення: ${recognition.timeMs} мс", fontSize = 14.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Прев'ю мережі (сітка 14x14):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            PreprocessedPreviewView(grayImage = uiState.preprocessedImage ?: uiState.grayImage)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Ймовірності (0–9):", fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))

                    recognition.probabilities.forEachIndexed { digit, prob ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Цифра $digit", fontSize = 12.sp)
                                Text("%.1f%%".format(prob * 100), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            LinearProgressIndicator(
                                progress = { prob },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.saveImage("png", context.cacheDir) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("PNG")
                }
                Button(
                    onClick = { viewModel.saveImage("jpg", context.cacheDir) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("JPG")
                }
                Button(
                    onClick = { viewModel.saveImage("bmp", context.cacheDir) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("BMP")
                }
            }
        }
    }
}

@Composable
fun TrainingScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    var epochsInput by remember(uiState.epochs) { mutableStateOf(uiState.epochs.toString()) }
    var sampleSizeInput by remember(uiState.sampleSize) { mutableStateOf(uiState.sampleSize.toString()) }
    var learningRateInput by remember(uiState.learningRate) { mutableStateOf(uiState.learningRate.toString()) }

    val animatedProgress by animateFloatAsState(
        targetValue = (uiState.trainingProgress?.progressPercent ?: 0f) / 100f,
        label = "trainingProgressAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Параметри навчання", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                Text("Режим навчання:", fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.trainFromScratch,
                            onClick = { viewModel.setTrainFromScratch(true) },
                            enabled = !uiState.isTraining
                        )
                        Text("З нуля")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !uiState.trainFromScratch,
                            onClick = { viewModel.setTrainFromScratch(false) },
                            enabled = !uiState.isTraining && uiState.isNetworkTrained
                        )
                        Text("Донавчити існуючу")
                    }
                }

                OutlinedTextField(
                    value = epochsInput,
                    onValueChange = {
                        epochsInput = it
                        it.toIntOrNull()?.let { e ->
                            viewModel.setTrainingParameters(e, uiState.sampleSize, uiState.learningRate)
                        }
                    },
                    label = { Text("Кількість епох") },
                    enabled = !uiState.isTraining,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sampleSizeInput,
                    onValueChange = {
                        sampleSizeInput = it
                        it.toIntOrNull()?.let { s ->
                            viewModel.setTrainingParameters(uiState.epochs, s, uiState.learningRate)
                        }
                    },
                    label = { Text("Розмір вибірки (напр. 10000)") },
                    enabled = !uiState.isTraining,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = learningRateInput,
                    onValueChange = {
                        learningRateInput = it
                        it.toFloatOrNull()?.let { lr ->
                            viewModel.setTrainingParameters(uiState.epochs, uiState.sampleSize, lr)
                        }
                    },
                    label = { Text("Швидкість навчання (Learning Rate)") },
                    enabled = !uiState.isTraining,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.trainNetwork() },
                        enabled = !uiState.isTraining,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Навчити")
                    }

                    OutlinedButton(
                        onClick = { viewModel.cancelTraining() },
                        enabled = uiState.isTraining,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Скасувати")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.trainingProgress?.stage?.titleUk ?: "Очікування...",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "%.1f%%".format(animatedProgress * 100f),
                        fontWeight = FontWeight.Bold
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                uiState.trainingProgress?.let { progress ->
                    Text("Епоха: ${progress.epoch} / ${progress.totalEpochs}", fontSize = 13.sp)
                    Text("Оброблено зразків: ${progress.sampleIndex} / ${progress.totalSamples}", fontSize = 13.sp)
                    Text("Втрати (Loss): %.4f".format(progress.loss), fontSize = 13.sp)
                    Text("Точність: %.2f%%".format(progress.accuracy * 100), fontSize = 13.sp)
                    Text("Минуло часу: ${progress.elapsedTimeMs / 1000} сек", fontSize = 13.sp)
                    Text("Залишилося часу (ETA): ${progress.etaSeconds} сек", fontSize = 13.sp)
                }
            }
        }

        if (uiState.trainingLossHistory.isNotEmpty() || uiState.trainingAccuracyHistory.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TrainingCharts(
                        lossHistory = uiState.trainingLossHistory,
                        accuracyHistory = uiState.trainingAccuracyHistory
                    )
                }
            }
        }

        uiState.testAccuracy?.let { accuracy ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Загальна точність на тестових даних: %.2f%%".format(accuracy * 100),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        uiState.confusionMatrix?.let { matrix ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ConfusionMatrixView(confusionMatrix = matrix)
                }
            }
        }
    }
}

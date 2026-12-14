package com.ulrezaj.ozm_ai.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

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
                    IconButton(
                        onClick = { viewModel.setInfoDialogVisible(true) },
                        enabled = uiState.fileMetadata != null
                    ) {
                        Text("Info", fontWeight = FontWeight.Bold, color = if (uiState.fileMetadata != null) MaterialTheme.colorScheme.primary else Color.Gray)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.DarkGray)
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.imageUri != null) {
                    val bitmap = remember(uiState.imageUri) {
                        try {
                            val stream = context.contentResolver.openInputStream(uiState.imageUri!!)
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
                        text = "Зображення не вибрано.\nНатисніть «Завантажити зображення»",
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
                    onClick = { imagePickerLauncher.launch("image/*") },
                    enabled = !uiState.isTraining && !uiState.isRecognizing,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Завантажити")
                }

                Button(
                    onClick = { viewModel.trainNetwork() },
                    enabled = !uiState.isTraining && !uiState.isRecognizing,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Навчити")
                }

                Button(
                    onClick = { viewModel.recognize() },
                    enabled = (!uiState.isTraining && !uiState.isRecognizing && uiState.grayImage != null),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Розпізнати")
                }
            }

            if (uiState.isTraining) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    uiState.trainingProgress?.let { progress ->
                        Text(
                            text = "Епоха ${progress.epoch} / ${progress.totalEpochs} | Втрати: %.4f | Точність: %.1f%%".format(
                                progress.loss, progress.accuracy * 100
                            ),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            if (uiState.isRecognizing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            uiState.testAccuracy?.let { accuracy ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(
                        text = "Точність на тестових даних: %.2f%%".format(accuracy * 100),
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            uiState.recognition?.let { recognition ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Розпізнана цифра: ${recognition.digit}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = "Час обчислення: ${recognition.timeMs} мс", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Ймовірності для цифр 0-9:", fontWeight = FontWeight.SemiBold)
                        
                        recognition.probabilities.forEachIndexed { digit, prob ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Цифра $digit:", fontSize = 13.sp)
                                Text("%.1f%%".format(prob * 100), fontSize = 13.sp, fontWeight = FontWeight.Medium)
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

            uiState.errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            uiState.successMessage?.let { success ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = success,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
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

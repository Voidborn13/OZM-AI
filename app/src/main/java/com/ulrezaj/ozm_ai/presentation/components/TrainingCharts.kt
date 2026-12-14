package com.ulrezaj.ozm_ai.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun TrainingCharts(
    lossHistory: List<Float>,
    accuracyHistory: List<Float>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (lossHistory.isNotEmpty()) {
            Text("Графік втрат (Loss)", style = MaterialTheme.typography.titleSmall)
            LineChart(values = lossHistory, lineColor = Color.Red, maxY = 3f)
        }
        if (accuracyHistory.isNotEmpty()) {
            Text("Графік точності (Accuracy)", style = MaterialTheme.typography.titleSmall)
            LineChart(values = accuracyHistory, lineColor = Color.Green, maxY = 1f)
        }
    }
}

@Composable
fun LineChart(
    values: List<Float>,
    lineColor: Color,
    maxY: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(8.dp)
    ) {
        val width = size.width
        val height = size.height

        drawLine(Color.Gray, Offset(0f, height), Offset(width, height), strokeWidth = 2f)
        drawLine(Color.Gray, Offset(0f, 0f), Offset(0f, height), strokeWidth = 2f)

        if (values.size < 2) return@Canvas

        val stepX = width / (values.size - 1).coerceAtLeast(1)
        val path = Path()

        for (i in values.indices) {
            val v = values[i].coerceIn(0f, maxY)
            val x = i * stepX
            val y = height - (v / maxY) * height

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3f)
        )
    }
}

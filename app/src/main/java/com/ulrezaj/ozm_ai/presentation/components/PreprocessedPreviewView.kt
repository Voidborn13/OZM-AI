package com.ulrezaj.ozm_ai.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ulrezaj.ozm_ai.domain.model.GrayImage

@Composable
fun PreprocessedPreviewView(
    grayImage: GrayImage?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(140.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
    ) {
        if (grayImage != null) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val width = grayImage.width
                val height = grayImage.height
                val cellW = size.width / width
                val cellH = size.height / height

                for (y in 0 until height) {
                    for (x in 0 until width) {
                        val p = grayImage[x, y].coerceIn(0f, 1f)
                        val color = Color(p, p, p)
                        drawRect(
                            color = color,
                            topLeft = Offset(x * cellW, y * cellH),
                            size = androidx.compose.ui.geometry.Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }

                val gridSize = 14
                val stepX = size.width / gridSize
                val stepY = size.height / gridSize

                for (i in 1 until gridSize) {
                    drawLine(
                        color = Color.Red.copy(alpha = 0.5f),
                        start = Offset(i * stepX, 0f),
                        end = Offset(i * stepX, size.height),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.Red.copy(alpha = 0.5f),
                        start = Offset(0f, i * stepY),
                        end = Offset(size.width, i * stepY),
                        strokeWidth = 1f
                    )
                }
            }
        }
    }
}

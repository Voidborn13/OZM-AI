package com.ulrezaj.ozm_ai.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun DrawingCanvas(
    strokes: List<List<Offset>>,
    currentStroke: List<Offset>,
    onStrokeStart: (Offset) -> Unit,
    onStrokeDrag: (Offset) -> Unit,
    onStrokeEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .border(2.dp, Color.Gray, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> onStrokeStart(offset) },
                    onDrag = { change, _ ->
                        change.consume()
                        onStrokeDrag(change.position)
                    },
                    onDragEnd = { onStrokeEnd() },
                    onDragCancel = { onStrokeEnd() }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeStyle = Stroke(
                width = 36f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            for (stroke in strokes) {
                for (i in 0 until stroke.size - 1) {
                    drawLine(
                        color = Color.White,
                        start = stroke[i],
                        end = stroke[i + 1],
                        strokeWidth = strokeStyle.width,
                        cap = strokeStyle.cap
                    )
                }
            }

            for (i in 0 until currentStroke.size - 1) {
                drawLine(
                    color = Color.White,
                    start = currentStroke[i],
                    end = currentStroke[i + 1],
                    strokeWidth = strokeStyle.width,
                    cap = strokeStyle.cap
                )
            }
        }
    }
}

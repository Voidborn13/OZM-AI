package com.ulrezaj.ozm_ai.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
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
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .border(2.dp, Color.Gray, RoundedCornerShape(12.dp))
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                        onStrokeStart(Offset(offset.x / w, offset.y / h))
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                        onStrokeDrag(Offset(change.position.x / w, change.position.y / h))
                    },
                    onDragEnd = { onStrokeEnd() },
                    onDragCancel = { onStrokeEnd() }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeStyle = Stroke(
                width = size.width * 0.05f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            val w = size.width
            val h = size.height

            for (stroke in strokes) {
                for (i in 0 until stroke.size - 1) {
                    drawLine(
                        color = Color.White,
                        start = Offset(stroke[i].x * w, stroke[i].y * h),
                        end = Offset(stroke[i + 1].x * w, stroke[i + 1].y * h),
                        strokeWidth = strokeStyle.width,
                        cap = strokeStyle.cap
                    )
                }
            }

            for (i in 0 until currentStroke.size - 1) {
                drawLine(
                    color = Color.White,
                    start = Offset(currentStroke[i].x * w, currentStroke[i].y * h),
                    end = Offset(currentStroke[i + 1].x * w, currentStroke[i + 1].y * h),
                    strokeWidth = strokeStyle.width,
                    cap = strokeStyle.cap
                )
            }
        }
    }
}

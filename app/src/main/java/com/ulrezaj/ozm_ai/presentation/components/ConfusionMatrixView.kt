package com.ulrezaj.ozm_ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulrezaj.ozm_ai.domain.model.ConfusionMatrix

@Composable
fun ConfusionMatrixView(
    confusionMatrix: ConfusionMatrix,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Матриця помилок (10x10)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Рядки — справжні, Стовпчики — передбачені", fontSize = 12.sp, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                Text("", fontSize = 10.sp)
            }
            for (i in 0..9) {
                Box(
                    modifier = Modifier.size(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$i", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }

        for (r in 0..9) {
            Row {
                Box(
                    modifier = Modifier.size(24.dp, 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$r", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }

                for (c in 0..9) {
                    val count = confusionMatrix.matrix[r][c]
                    val isDiagonal = r == c
                    val bgColor = when {
                        isDiagonal && count > 0 -> Color(0xFFC8E6C9)
                        !isDiagonal && count > 0 -> Color(0xFFFFCDD2)
                        else -> Color.Transparent
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(bgColor)
                            .border(0.5f.dp, Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (count > 0) "$count" else "",
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

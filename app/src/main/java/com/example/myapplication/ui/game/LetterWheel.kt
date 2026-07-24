package com.example.myapplication.ui.game

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.LetterSelected
import com.example.myapplication.ui.theme.LineColor
import com.example.myapplication.ui.theme.WheelCircle
import kotlin.math.*

@Composable
fun LetterWheel(
    letters: String,
    onInputChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIndices by remember { mutableStateOf(emptyList<Int>()) }
    var currentDragPosition by remember { mutableStateOf<Offset?>(null) }
    val textMeasurer = rememberTextMeasurer()

    // Animating scales for each letter for a satisfying hover/select effect
    val scales = letters.indices.map { index ->
        animateFloatAsState(
            targetValue = if (selectedIndices.contains(index)) 1.25f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "letterScale_$index"
        )
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .pointerInput(letters) {
                detectDragGestures(
                    onDragStart = { offset ->
                        selectedIndices = emptyList()
                        currentDragPosition = offset
                        val index = getSelectedIndex(offset, size.width.toFloat(), letters.length)
                        if (index != -1) {
                            selectedIndices = listOf(index)
                            onInputChanged(letters[index].toString())
                        }
                    },
                    onDrag = { change, _ ->
                        currentDragPosition = change.position
                        val index = getSelectedIndex(change.position, size.width.toFloat(), letters.length)
                        if (index != -1 && !selectedIndices.contains(index)) {
                            selectedIndices = selectedIndices + index
                            onInputChanged(selectedIndices.map { letters[it] }.joinToString(""))
                        }
                    },
                    onDragEnd = {
                        onSubmit()
                        selectedIndices = emptyList()
                        currentDragPosition = null
                    },
                    onDragCancel = {
                        selectedIndices = emptyList()
                        currentDragPosition = null
                    }
                )
            }
    ) {
        val radius = size.minDimension / 2
        val innerRadius = radius * 0.75f

        drawCircle(
            color = WheelCircle.copy(alpha = 0.85f),
            radius = radius,
            center = center
        )

        val angleStep = 2 * PI / letters.length
        val letterPositions = letters.indices.map { i ->
            val angle = i * angleStep - PI / 2
            Offset(
                x = center.x + innerRadius * cos(angle).toFloat(),
                y = center.y + innerRadius * sin(angle).toFloat()
            )
        }

        // Selection Lines
        if (selectedIndices.isNotEmpty()) {
            for (i in 0 until selectedIndices.size - 1) {
                drawLine(
                    color = LineColor,
                    start = letterPositions[selectedIndices[i]],
                    end = letterPositions[selectedIndices[i + 1]],
                    strokeWidth = 16f
                )
            }
            currentDragPosition?.let { dragPos ->
                drawLine(
                    color = LineColor.copy(alpha = 0.6f),
                    start = letterPositions[selectedIndices.last()],
                    end = dragPos,
                    strokeWidth = 16f
                )
            }
        }

        // Draw Letters with individual animations
        letters.forEachIndexed { i, char ->
            val pos = letterPositions[i]
            val isSelected = selectedIndices.contains(i)
            val scale = scales[i].value
            
            drawCircle(
                color = if (isSelected) LetterSelected else Color.White,
                radius = 32.dp.toPx() * scale,
                center = pos,
                alpha = if (isSelected) 1f else 0.95f
            )
            
            val textLayoutResult = textMeasurer.measure(
                text = char.toString(),
                style = TextStyle(
                    fontSize = (28 * scale).sp,
                    fontWeight = FontWeight.Black,
                    color = if (isSelected) Color.White else Color(0xFF1A237E),
                    shadow = Shadow(Color.Black.copy(alpha = 0.1f), Offset(2f, 2f), 4f)
                )
            )
            
            drawText(
                textLayoutResult = textLayoutResult,
                topLeft = Offset(
                    pos.x - textLayoutResult.size.width / 2,
                    pos.y - textLayoutResult.size.height / 2
                )
            )
        }
    }
}

private fun getSelectedIndex(offset: Offset, size: Float, count: Int): Int {
    val center = Offset(size / 2, size / 2)
    val radius = size / 2
    val innerRadius = radius * 0.75f
    
    val angleStep = 2 * PI / count
    for (i in 0 until count) {
        val angle = i * angleStep - PI / 2
        val letterPos = Offset(
            x = center.x + innerRadius * cos(angle).toFloat(),
            y = center.y + innerRadius * sin(angle).toFloat()
        )
        
        val distance = sqrt((offset.x - letterPos.x).pow(2) + (offset.y - letterPos.y).pow(2))
        if (distance < 130f) { // Optimized hit area
            return i
        }
    }
    return -1
}

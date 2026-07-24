package com.example.myapplication.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(onPlayClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "scale"
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D1B2A), Color(0xFF1B263B), Color(0xFF415A77))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        WordGameBackground()

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(1000)) + expandVertically(tween(1000)),
            modifier = Modifier.scale(scale)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "WORD",
                    style = TextStyle(
                        fontSize = 80.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 8.sp,
                        shadow = Shadow(Color.Black.copy(alpha = 0.5f), Offset(4f, 4f), 8f)
                    )
                )
                Text(
                    text = "ADVENTURE",
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD600),
                        letterSpacing = 12.sp,
                        shadow = Shadow(Color.Black.copy(alpha = 0.5f), Offset(2f, 2f), 4f)
                    )
                )
                
                Spacer(modifier = Modifier.height(100.dp))
                
                Button(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(80.dp),
                    shape = RoundedCornerShape(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFD600),
                        contentColor = Color(0xFF1A237E)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 12.dp)
                ) {
                    Text("START ADVENTURE", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun WordGameBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Restart),
        label = "float"
    )

    val textMeasurer = rememberTextMeasurer()
    val letters = remember { listOf("A", "W", "O", "R", "D", "L", "E", "S", "C", "A", "P", "E", "G", "A", "M", "E") }
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val random = java.util.Random(42)
        
        repeat(15) { i ->
            val char = letters[i % letters.size]
            val baseStartX = random.nextFloat() * size.width
            val baseStartY = random.nextFloat() * size.height
            val speed = 20f + random.nextFloat() * 40f
            
            val offsetX = sin(floatAnim + i) * speed
            val offsetY = cos(floatAnim + i) * speed
            val rotation = (floatAnim * 30f + i * 30f) % 360f
            
            val alpha = 0.03f + random.nextFloat() * 0.07f
            
            val tileSize = 50.dp.toPx()
            withTransform({
                translate(baseStartX + offsetX, baseStartY + offsetY)
                rotate(rotation, Offset(tileSize / 2, tileSize / 2))
            }) {
                drawRoundRect(
                    color = Color.White,
                    size = androidx.compose.ui.geometry.Size(tileSize, tileSize),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                    alpha = alpha
                )
                
                val textLayoutResult = textMeasurer.measure(
                    text = char,
                    style = TextStyle(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = alpha * 2f)
                    )
                )
                
                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(
                        (tileSize - textLayoutResult.size.width) / 2,
                        (tileSize - textLayoutResult.size.height) / 2
                    )
                )
            }
        }
        
        // Also keep some stars
        repeat(40) {
            drawCircle(
                color = Color.White.copy(alpha = 0.2f),
                radius = 1.dp.toPx(),
                center = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
            )
        }
    }
}

package com.example.myapplication.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.LevelRepository
import com.example.myapplication.data.ProgressRepository
import kotlinx.coroutines.delay
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectScreen(
    progressRepository: ProgressRepository,
    initialLevelId: Int? = null,
    onLevelClick: (Int) -> Unit
) {
    val allProgress by progressRepository.allProgress.collectAsState(initial = null)
    val levels = LevelRepository.levels
    val listState = rememberLazyListState()
    val reversedLevels = remember { levels.reversed() }

    // Wait until progress is loaded from database
    if (allProgress == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    val maxCompletedLevel = allProgress?.maxOfOrNull { it.levelId } ?: 0
    val targetLevelId = maxCompletedLevel + 1
    
    var displayedLevelId by remember { mutableStateOf(initialLevelId ?: targetLevelId) }

    LaunchedEffect(allProgress, initialLevelId) {
        if (initialLevelId != null && initialLevelId < levels.size) {
            val initialIndex = reversedLevels.indexOfFirst { it.id == initialLevelId }
            if (initialIndex != -1) {
                listState.scrollToItem(initialIndex)
            }
            
            delay(1000)
            displayedLevelId = initialLevelId + 1
            
            val targetIndex = reversedLevels.indexOfFirst { it.id == (initialLevelId + 1) }
            if (targetIndex != -1) {
                listState.animateScrollToItem(targetIndex)
            }
            
            delay(2000)
            onLevelClick(initialLevelId + 1)
        } else {
            val targetIndex = reversedLevels.indexOfFirst { it.id == targetLevelId }
            if (targetIndex != -1) {
                listState.scrollToItem(targetIndex)
            }
            displayedLevelId = targetLevelId
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D122B), Color(0xFF1A237E), Color(0xFF311B92))
                )
            )
    ) {
        StarryBackground()

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { 
                    Column {
                        Text("CRYSTAL CAVERNS", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                        Text("CHAPTER 1: THE BEGINNING", fontSize = 12.sp, color = Color(0xFFFFD600).copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 180.dp)
            ) {
                itemsIndexed(reversedLevels) { index, level ->
                    val isUnlocked = level.id <= targetLevelId
                    val isAvatarHere = level.id == displayedLevelId
                    
                    val waveIndex = reversedLevels.size - 1 - index
                    val horizontalOffset = (sin(waveIndex * 0.7f) * 90).dp
                    
                    val nextHorizontalOffset = if (index > 0) {
                        val prevWaveIndex = reversedLevels.size - 1 - (index - 1)
                        (sin(prevWaveIndex * 0.7f) * 90).dp
                    } else null

                    LevelNode(
                        levelId = level.id,
                        isUnlocked = isUnlocked,
                        isAvatarHere = isAvatarHere,
                        horizontalOffset = horizontalOffset,
                        nextHorizontalOffset = nextHorizontalOffset,
                        onClick = { if (isUnlocked) onLevelClick(level.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun StarryBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val random = java.util.Random(42)
        repeat(150) {
            drawCircle(
                color = Color.White.copy(alpha = random.nextFloat() * alpha),
                radius = random.nextFloat() * 1.5.dp.toPx(),
                center = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
            )
        }
    }
}

@Composable
fun LevelNode(
    levelId: Int,
    isUnlocked: Boolean,
    isAvatarHere: Boolean,
    horizontalOffset: androidx.compose.ui.unit.Dp,
    nextHorizontalOffset: androidx.compose.ui.unit.Dp?,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isAvatarHere) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        contentAlignment = Alignment.Center
    ) {
        if (nextHorizontalOffset != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val start = Offset(size.width / 2 + horizontalOffset.toPx(), size.height / 2)
                val end = Offset(size.width / 2 + nextHorizontalOffset.toPx(), -size.height / 2)
                
                drawLine(
                    color = if (isUnlocked) Color(0xFFFFD600).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.1f),
                    start = start,
                    end = end,
                    strokeWidth = 5.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )
            }
        }

        Column(
            modifier = Modifier.offset(x = horizontalOffset),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isAvatarHere) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFE91E63).copy(alpha = 0.4f), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(if (isAvatarHere) 76.dp else 64.dp)
                        .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
                        .clickable(enabled = isUnlocked, onClick = onClick),
                    shape = CircleShape,
                    color = when {
                        isAvatarHere -> Color(0xFFE91E63)
                        isUnlocked -> Color(0xFF3F51B5)
                        else -> Color(0xFF1A1A1A)
                    },
                    tonalElevation = 6.dp,
                    shadowElevation = if (isAvatarHere) 12.dp else 4.dp,
                    border = androidx.compose.foundation.BorderStroke(4.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isUnlocked) {
                            Text(text = levelId.toString(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp)
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.3f))
                        }
                    }
                }

                if (isAvatarHere) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-48).dp)
                            .size(36.dp)
                            .background(Color(0xFFE91E63), CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .padding(4.dp)
                    )
                }
            }
            
            Text(
                text = if (isUnlocked) "UNLOCKED" else "LOCKED",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) Color(0xFFFFD600) else Color.White.copy(alpha = 0.3f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

package com.example.myapplication.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.ProgressRepository
import com.example.myapplication.ui.game.CrosswordGrid
import com.example.myapplication.ui.game.GameViewModel
import com.example.myapplication.ui.game.GameViewModelFactory
import com.example.myapplication.ui.game.LetterWheel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    levelId: Int,
    progressRepository: ProgressRepository,
    onNavigateBack: () -> Unit,
    onLevelComplete: () -> Unit,
    viewModel: GameViewModel = viewModel(
        key = "game_view_model_$levelId",
        factory = GameViewModelFactory(
            progressRepository = progressRepository,
            owner = LocalViewModelStoreOwner.current as androidx.savedstate.SavedStateRegistryOwner
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(levelId) {
        viewModel.loadLevel(levelId)
    }

    LaunchedEffect(uiState.isLevelComplete) {
        if (uiState.isLevelComplete) {
            delay(1500)
            onLevelComplete()
        }
    }

    LaunchedEffect(uiState.showBonusAnimation) {
        if (uiState.showBonusAnimation) {
            delay(1000)
            viewModel.resetBonusAnimation()
        }
    }

    var shakeOffset by remember { mutableStateOf(0.dp) }
    val animatedShakeOffset by animateDpAsState(
        targetValue = shakeOffset,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "shake"
    )

    LaunchedEffect(uiState.wrongAttempts) {
        if (uiState.wrongAttempts > 0) {
            repeat(3) {
                shakeOffset = 10.dp
                delay(50)
                shakeOffset = (-10).dp
                delay(50)
            }
            shakeOffset = 0.dp
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D1B2A), Color(0xFF1B263B), Color(0xFF1A237E))
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White
                    ),
                    title = { Text("LEVEL $levelId", fontWeight = FontWeight.Black) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.Close, null, tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.togglePause() }) {
                            Icon(Icons.Default.Pause, null, tint = Color.White)
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Grid
                Box(modifier = Modifier.weight(1.2f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CrosswordGrid(
                        layout = uiState.layout,
                        foundWords = uiState.foundWords,
                        revealedHints = uiState.revealedHints
                    )
                }

                // Input Display
                Box(
                    modifier = Modifier.fillMaxWidth().height(100.dp).offset(x = animatedShakeOffset),
                    contentAlignment = Alignment.Center
                ) {
                    InputDisplay(input = uiState.currentInput, isComplete = uiState.isLevelComplete)
                }

                // Wheel & Tools
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hint Button
                    FloatingActionButton(
                        onClick = { viewModel.useHint() },
                        containerColor = Color(0xFFFFD600),
                        contentColor = Color(0xFF4A148C),
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(Icons.Default.Lightbulb, "Hint")
                    }

                    Box(modifier = Modifier.size(280.dp)) {
                        uiState.level?.let {
                            LetterWheel(
                                letters = it.wheelLetters,
                                onInputChanged = { viewModel.onInputChanged(it) },
                                onSubmit = { viewModel.submitInput() },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Bonus Words Display/Button
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                        BadgedBox(
                            badge = { 
                                if (uiState.foundBonusWords.isNotEmpty()) {
                                    Badge { Text(uiState.foundBonusWords.size.toString()) } 
                                }
                            }
                        ) {
                            Icon(Icons.Default.Star, "Bonus", tint = Color(0xFFFFD600), modifier = Modifier.size(32.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Bonus Word Animation
        AnimatedVisibility(
            visible = uiState.showBonusAnimation,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                color = Color(0xFFFFD600),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 8.dp
            ) {
                Text(
                    "BONUS WORD! +1",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    color = Color(0xFF4A148C),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (uiState.isPaused) {
            PauseDialog(onClose = { viewModel.togglePause() }, onExit = onNavigateBack)
        }
        
        // Success Overlay
        AnimatedVisibility(
            visible = uiState.isLevelComplete,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "EXCELLENT!",
                        style = TextStyle(
                            color = Color(0xFFFFD600),
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Black,
                            shadow = Shadow(Color.Black, blurRadius = 12f)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Level Complete", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InputDisplay(input: String, isComplete: Boolean) {
    val scale by animateFloatAsState(targetValue = if (input.isNotEmpty()) 1.1f else 1f, label = "")

    AnimatedVisibility(
        visible = input.isNotEmpty() || isComplete,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Surface(
            color = if (isComplete) Color(0xFF4CAF50).copy(alpha = 0.3f) else Color.White.copy(alpha = 0.2f),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, if (isComplete) Color(0xFF4CAF50) else Color(0xFFFFD600)),
            modifier = Modifier.scale(scale)
        ) {
            Text(
                text = if (isComplete && input.isEmpty()) "LEVEL CLEAR!" else input.uppercase(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                ),
                modifier = Modifier.padding(horizontal = 36.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
fun PauseDialog(onClose: () -> Unit, onExit: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(32.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("PAUSED", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = Color(0xFF1A237E))
                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
                ) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(32.dp))
                    Text(" RESUME GAME", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onExit, modifier = Modifier.padding(top = 16.dp)) {
                    Text("QUIT TO MENU", color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

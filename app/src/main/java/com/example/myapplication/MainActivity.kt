package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.myapplication.data.ProgressRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.ui.screens.GameScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.LevelSelectScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

sealed class Screen {
    object Home : Screen()
    data class LevelSelect(val initialLevelId: Int? = null) : Screen()
    data class Game(val levelId: Int) : Screen()
}

class MainActivity : ComponentActivity() {
    private lateinit var progressRepository: ProgressRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(this)
        progressRepository = ProgressRepository(database.progressDao())
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WordPuzzleApp(progressRepository)
                }
            }
        }
    }
}

@Composable
fun WordPuzzleApp(progressRepository: ProgressRepository) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

    when (val screen = currentScreen) {
        is Screen.Home -> {
            HomeScreen(onPlayClick = { currentScreen = Screen.LevelSelect() })
        }
        is Screen.LevelSelect -> {
            BackHandler { currentScreen = Screen.Home }
            LevelSelectScreen(
                progressRepository = progressRepository,
                initialLevelId = screen.initialLevelId,
                onLevelClick = { levelId ->
                    currentScreen = Screen.Game(levelId)
                }
            )
        }
        is Screen.Game -> {
            BackHandler { currentScreen = Screen.LevelSelect() }
            GameScreen(
                levelId = screen.levelId,
                progressRepository = progressRepository,
                onNavigateBack = { currentScreen = Screen.LevelSelect() },
                onLevelComplete = {
                    // Navigate back to Level Select to show the upward animation from the finished level
                    currentScreen = Screen.LevelSelect(initialLevelId = screen.levelId)
                }
            )
        }
    }
}

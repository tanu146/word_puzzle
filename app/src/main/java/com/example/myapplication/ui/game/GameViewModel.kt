package com.example.myapplication.ui.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val level: Level? = null,
    val layout: List<GridWord> = emptyList(),
    val foundWords: Set<String> = emptySet(),
    val foundBonusWords: Set<String> = emptySet(),
    val currentInput: String = "",
    val isLevelComplete: Boolean = false,
    val wrongAttempts: Int = 0,
    val showSuccessDialog: Boolean = false,
    val showBonusAnimation: Boolean = false,
    val isPaused: Boolean = false,
    val hintsUsed: Int = 0,
    val revealedHints: Set<Pair<Int, Int>> = emptySet() // (row, col)
)

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val FOUND_WORDS_KEY = "found_words"
    private val BONUS_WORDS_KEY = "bonus_words"
    private val HINTS_KEY = "hints_revealed"

    fun loadLevel(levelId: Int) {
        val level = LevelRepository.getLevel(levelId)
        val layout = level?.let { CrosswordLayoutGenerator.generateLayout(it.words) } ?: emptyList()
        
        val restoredFoundWords = savedStateHandle.get<List<String>>(FOUND_WORDS_KEY)?.toSet() ?: emptySet()
        val restoredBonusWords = savedStateHandle.get<List<String>>(BONUS_WORDS_KEY)?.toSet() ?: emptySet()
        val restoredHints = savedStateHandle.get<List<String>>(HINTS_KEY)?.map { 
            val parts = it.split(",")
            parts[0].toInt() to parts[1].toInt()
        }?.toSet() ?: emptySet()
        
        _uiState.update { 
            it.copy(
                level = level, 
                layout = layout,
                foundWords = restoredFoundWords, 
                foundBonusWords = restoredBonusWords,
                currentInput = "", 
                isLevelComplete = restoredFoundWords.size == layout.size,
                showSuccessDialog = false,
                isPaused = false,
                revealedHints = restoredHints
            ) 
        }
    }

    fun onInputChanged(input: String) {
        _uiState.update { it.copy(currentInput = input) }
    }

    fun submitInput() {
        val state = _uiState.value
        val level = state.level ?: return
        val layout = state.layout
        val input = state.currentInput
        if (input.isEmpty()) return
        
        // 1. Check Grid Words
        val gridWord = layout.find { it.word == input }
        if (gridWord != null) {
            if (!state.foundWords.contains(input)) {
                val newFoundWords = state.foundWords + input
                savedStateHandle[FOUND_WORDS_KEY] = newFoundWords.toList()
                val isComplete = newFoundWords.size == layout.size
                
                _uiState.update { it.copy(
                    foundWords = newFoundWords,
                    currentInput = "",
                    isLevelComplete = isComplete
                ) }
                
                if (isComplete) {
                    saveProgress(level.id, 3)
                }
                return
            }
        }

        // 2. Check Bonus Words
        if (level.bonusWords.contains(input) && !state.foundBonusWords.contains(input)) {
            val newBonusWords = state.foundBonusWords + input
            savedStateHandle[BONUS_WORDS_KEY] = newBonusWords.toList()
            _uiState.update { it.copy(
                foundBonusWords = newBonusWords,
                currentInput = "",
                showBonusAnimation = true
            ) }
            // Reset bonus animation after delay in UI
            return
        }

        // 3. Invalid Word
        val newWrongAttempts = state.wrongAttempts + 1
        _uiState.update { it.copy(currentInput = "", wrongAttempts = newWrongAttempts) }
    }

    fun useHint() {
        val state = _uiState.value
        val layout = state.layout
        val foundWords = state.foundWords
        
        // Find a letter that isn't revealed yet
        val unrevealedCells = mutableListOf<Pair<Int, Int>>()
        layout.forEach { gw ->
            gw.word.forEachIndexed { index, _ ->
                val r = if (gw.isVertical) gw.startRow + index else gw.startRow
                val c = if (gw.isVertical) gw.startCol else gw.startCol + index
                
                val isWordFound = foundWords.contains(gw.word)
                val isHintRevealed = state.revealedHints.contains(r to c)
                
                if (!isWordFound && !isHintRevealed) {
                    unrevealedCells.add(r to c)
                }
            }
        }
        
        if (unrevealedCells.isNotEmpty()) {
            val randomCell = unrevealedCells.random()
            val newHints = state.revealedHints + randomCell
            savedStateHandle[HINTS_KEY] = newHints.map { "${it.first},${it.second}" }.toList()
            _uiState.update { it.copy(revealedHints = newHints) }
        }
    }

    fun resetBonusAnimation() {
        _uiState.update { it.copy(showBonusAnimation = false) }
    }

    private fun saveProgress(levelId: Int, stars: Int) {
        viewModelScope.launch {
            progressRepository.saveProgress(levelId, stars)
        }
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }
}

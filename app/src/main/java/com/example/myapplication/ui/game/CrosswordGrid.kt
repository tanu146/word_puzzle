package com.example.myapplication.ui.game

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.GridWord
import com.example.myapplication.ui.theme.TileBackground
import com.example.myapplication.ui.theme.TileFound

@Composable
fun CrosswordGrid(
    layout: List<GridWord>,
    foundWords: Set<String>,
    revealedHints: Set<Pair<Int, Int>>,
    modifier: Modifier = Modifier
) {
    if (layout.isEmpty()) return

    val gridInfo = remember(layout) {
        val cells = mutableMapOf<Pair<Int, Int>, Char>()
        layout.forEach { gridWord ->
            gridWord.word.forEachIndexed { index, char ->
                val r = if (gridWord.isVertical) gridWord.startRow + index else gridWord.startRow
                val c = if (gridWord.isVertical) gridWord.startCol else gridWord.startCol + index
                cells[Pair(r, c)] = char
            }
        }
        val maxRow = cells.keys.maxOfOrNull { it.first } ?: 0
        val maxCol = cells.keys.maxOfOrNull { it.second } ?: 0
        Triple(cells, maxRow, maxCol)
    }

    val (cells, maxRow, maxCol) = gridInfo

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column {
            for (r in 0..maxRow) {
                Row {
                    for (c in 0..maxCol) {
                        val char = cells[Pair(r, c)]
                        if (char != null) {
                            val isFound = layout.any { wordData ->
                                val rRange = wordData.startRow until (wordData.startRow + if (wordData.isVertical) wordData.word.length else 1)
                                val cRange = wordData.startCol until (wordData.startCol + if (wordData.isVertical) 1 else wordData.word.length)
                                r in rRange && c in cRange && foundWords.contains(wordData.word)
                            }
                            val isHinted = revealedHints.contains(r to c)
                            
                            GridTile(char = char, isFound = isFound, isHinted = isHinted)
                        } else {
                            Spacer(modifier = Modifier.size(44.dp).padding(2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GridTile(char: Char, isFound: Boolean, isHinted: Boolean) {
    val isRevealed = isFound || isHinted
    val scale by animateFloatAsState(
        targetValue = if (isRevealed) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tileScale"
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .padding(2.dp)
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isFound -> TileFound
                    isHinted -> TileFound.copy(alpha = 0.6f)
                    else -> TileBackground.copy(alpha = 0.2f)
                }
            )
            .border(
                width = 1.dp,
                color = if (isRevealed) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isRevealed) {
            Text(
                text = char.toString().uppercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = if (isFound) Color.White else Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

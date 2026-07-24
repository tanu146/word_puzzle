package com.example.myapplication.data

object CrosswordLayoutGenerator {

    fun generateLayout(words: List<String>): List<GridWord> {
        if (words.isEmpty()) return emptyList()

        val sortedWords = words.sortedByDescending { it.length }
        val placedWords = mutableListOf<GridWord>()

        // Place the first word horizontally at 0,0
        placedWords.add(GridWord(sortedWords[0], 0, 0, false))

        for (i in 1 until sortedWords.size) {
            val wordToPlace = sortedWords[i]
            val bestPlacement = findBestPlacement(wordToPlace, placedWords)
            if (bestPlacement != null) {
                placedWords.add(bestPlacement)
            }
        }

        // Normalize coordinates to be positive
        return normalizeCoordinates(placedWords)
    }

    private fun findBestPlacement(word: String, placedWords: List<GridWord>): GridWord? {
        val possiblePlacements = mutableListOf<GridWord>()

        for (placed in placedWords) {
            for (i in word.indices) {
                for (j in placed.word.indices) {
                    if (word[i] == placed.word[j]) {
                        // Potential intersection
                        val startRow: Int
                        val startCol: Int
                        val isVertical = !placed.isVertical

                        if (isVertical) {
                            startRow = placed.startRow - i
                            startCol = placed.startCol + j
                        } else {
                            startRow = placed.startRow + j
                            startCol = placed.startCol - i
                        }

                        val placement = GridWord(word, startRow, startCol, isVertical)
                        if (isValidPlacement(placement, placedWords)) {
                            possiblePlacements.add(placement)
                        }
                    }
                }
            }
        }

        // Return the placement that results in a more compact grid (simplified)
        return possiblePlacements.firstOrNull()
    }

    private fun isValidPlacement(newWord: GridWord, placedWords: List<GridWord>): Boolean {
        for (placed in placedWords) {
            // Check for collisions
            if (isColliding(newWord, placed)) return false
        }
        return true
    }

    private fun isColliding(w1: GridWord, w2: GridWord): Boolean {
        // This is a simplified collision check
        // In a real generator, we'd check that words only touch at the intersection
        // and don't have parallel adjacent letters.
        
        val w1Cells = getCells(w1)
        val w2Cells = getCells(w2)

        val intersection = w1Cells.keys.intersect(w2Cells.keys)
        if (intersection.isNotEmpty()) {
            // Must have the same character at intersection
            for (cell in intersection) {
                if (w1Cells[cell] != w2Cells[cell]) return true
            }
            // Only one intersection allowed for simplicity in this greedy version
            if (intersection.size > 1) return true
            return false
        }

        // Check if they are adjacent (parallel touching is bad)
        for (cell1 in w1Cells.keys) {
            for (cell2 in w2Cells.keys) {
                if (isAdjacent(cell1, cell2)) {
                    // They can't be adjacent unless they intersect (handled above)
                    return true
                }
            }
        }

        return false
    }

    private fun getCells(gw: GridWord): Map<Pair<Int, Int>, Char> {
        val cells = mutableMapOf<Pair<Int, Int>, Char>()
        gw.word.forEachIndexed { index, char ->
            val r = if (gw.isVertical) gw.startRow + index else gw.startRow
            val c = if (gw.isVertical) gw.startCol else gw.startCol + index
            cells[Pair(r, c)] = char
        }
        return cells
    }

    private fun isAdjacent(c1: Pair<Int, Int>, c2: Pair<Int, Int>): Boolean {
        return Math.abs(c1.first - c2.first) + Math.abs(c1.second - c2.second) == 1
    }

    private fun normalizeCoordinates(placedWords: List<GridWord>): List<GridWord> {
        if (placedWords.isEmpty()) return emptyList()
        val minRow = placedWords.minOf { it.startRow }
        val minCol = placedWords.minOf { it.startCol }
        return placedWords.map { 
            it.copy(startRow = it.startRow - minRow, startCol = it.startCol - minCol)
        }
    }
}

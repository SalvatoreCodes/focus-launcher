package com.salvatorecodes.focuslauncher.challenge

enum class ChallengeDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

enum class ChallengeCategory(val label: String) {
    MATH("Math"),
    SUDOKU("Sudoku"),
    VISUAL_PATTERN("Visual Patterns"),
    SEQUENCE("Number Patterns"),
    MEMORY("Memory"),
    READING("Reading"),
    WORD("Words"),
    LOGIC("Logic"),
}

enum class PatternShape {
    CIRCLE,
    SQUARE,
    TRIANGLE,
    DIAMOND,
    POINTER,
}

enum class PatternFill {
    OUTLINE,
    SOLID,
    DOUBLE,
}

sealed interface MatrixTile {
    data class Geometric(
        val shape: PatternShape,
        val fill: PatternFill,
        val count: Int = 1,
        val rotationQuarterTurns: Int = 0,
    ) : MatrixTile

    data class DotGrid(
        val mask: Int,
    ) : MatrixTile
}

sealed interface MindChallenge {
    val id: String
    val category: ChallengeCategory
    val difficulty: ChallengeDifficulty
    val prompt: String

    data class NumericInput(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        override val prompt: String,
        val helperHint: String? = null,
        val expectedAnswer: Int,
    ) : MindChallenge {
        fun isCorrectNumericAnswer(rawInput: String): Boolean {
            val parsed = rawInput.trim().toIntOrNull() ?: return false
            return parsed == expectedAnswer
        }
    }

    data class TextInput(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        override val prompt: String,
        val helperHint: String? = null,
        val acceptedAnswers: Set<String>,
    ) : MindChallenge {
        fun isCorrectTextAnswer(rawInput: String): Boolean {
            val normalized = rawInput.trim().uppercase()
            return normalized.isNotEmpty() && acceptedAnswers.any { it.uppercase() == normalized }
        }
    }

    data class MultipleChoice(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        val passage: String? = null,
        override val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
    ) : MindChallenge {
        fun isCorrectChoice(selectedIndex: Int): Boolean =
            selectedIndex in options.indices && selectedIndex == correctIndex
    }

    data class Sudoku(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        override val prompt: String,
        val gridSize: Int,
        val boxRows: Int,
        val boxCols: Int,
        val givenGrid: List<Int>,
        val solutionGrid: List<Int>,
    ) : MindChallenge {
        fun isSolvedCorrectly(userGrid: List<Int>): Boolean {
            val totalCells = gridSize * gridSize
            if (userGrid.size != totalCells || givenGrid.size != totalCells) return false
            for (i in 0 until totalCells) {
                val value = userGrid[i]
                if (value !in 1..gridSize) return false
                val given = givenGrid[i]
                if (given != 0 && value != given) return false
            }

            val seen = BooleanArray(gridSize + 1)

            for (r in 0 until gridSize) {
                seen.fill(false)
                for (c in 0 until gridSize) {
                    val v = userGrid[r * gridSize + c]
                    if (seen[v]) return false
                    seen[v] = true
                }
            }

            for (c in 0 until gridSize) {
                seen.fill(false)
                for (r in 0 until gridSize) {
                    val v = userGrid[r * gridSize + c]
                    if (seen[v]) return false
                    seen[v] = true
                }
            }

            for (boxRowStart in 0 until gridSize step boxRows) {
                for (boxColStart in 0 until gridSize step boxCols) {
                    seen.fill(false)
                    for (dr in 0 until boxRows) {
                        for (dc in 0 until boxCols) {
                            val v = userGrid[(boxRowStart + dr) * gridSize + (boxColStart + dc)]
                            if (seen[v]) return false
                            seen[v] = true
                        }
                    }
                }
            }

            return true
        }
    }

    data class VisualMatrix(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        override val prompt: String,
        val cells: List<MatrixTile?>,
        val options: List<MatrixTile>,
        val correctIndex: Int,
    ) : MindChallenge {
        fun isCorrectChoice(selectedIndex: Int): Boolean =
            selectedIndex in options.indices && selectedIndex == correctIndex
    }

    data class GridMemory(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        override val prompt: String,
        val gridSize: Int,
        val targetCells: Set<Int>,
        val previewMillis: Long,
    ) : MindChallenge {
        fun isCorrectSelection(selected: Set<Int>): Boolean = selected == targetCells
    }

    data class DigitMemory(
        override val id: String,
        override val category: ChallengeCategory,
        override val difficulty: ChallengeDifficulty,
        override val prompt: String,
        val digitsToShow: String,
        val expectedAnswer: String,
        val reverseOrder: Boolean,
        val previewMillis: Long,
    ) : MindChallenge {
        fun isCorrectAnswer(rawInput: String): Boolean =
            rawInput.filter { it.isDigit() } == expectedAnswer
    }
}

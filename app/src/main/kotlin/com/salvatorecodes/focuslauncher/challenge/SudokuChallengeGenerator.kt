package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

object SudokuChallengeGenerator {

    private val BASE_4X4 = intArrayOf(
        1, 2, 3, 4,
        3, 4, 1, 2,
        2, 1, 4, 3,
        4, 3, 2, 1,
    )

    // 6x6 with 2x3 boxes (3 bands of 2 rows, 2 stacks of 3 cols)
    private val BASE_6X6 = intArrayOf(
        1, 2, 3, 4, 5, 6,
        4, 5, 6, 1, 2, 3,
        2, 3, 1, 5, 6, 4,
        5, 6, 4, 2, 3, 1,
        3, 1, 2, 6, 4, 5,
        6, 4, 5, 3, 1, 2,
    )

    fun generate(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default,
    ): MindChallenge.Sudoku {
        val gridSize: Int
        val boxRows: Int
        val boxCols: Int
        val targetBlanks: Int

        when (difficulty) {
            ChallengeDifficulty.EASY -> {
                gridSize = 4
                boxRows = 2
                boxCols = 2
                targetBlanks = 4
            }

            ChallengeDifficulty.MEDIUM -> {
                gridSize = 4
                boxRows = 2
                boxCols = 2
                targetBlanks = random.nextInt(7, 9)
            }

            ChallengeDifficulty.HARD -> {
                gridSize = 6
                boxRows = 2
                boxCols = 3
                targetBlanks = random.nextInt(10, 13)
            }
        }

        val solved = createShuffledSolvedBoard(gridSize, boxRows, boxCols, random)
        val puzzle = solved.copyOf()

        val positions = (0 until puzzle.size).shuffled(random)
        var removed = 0
        for (pos in positions) {
            if (removed >= targetBlanks) break
            val backup = puzzle[pos]
            puzzle[pos] = 0
            if (countSolutions(puzzle, gridSize, boxRows, boxCols, limit = 2) == 1) {
                removed++
            } else {
                puzzle[pos] = backup
            }
        }

        val prompt = when (difficulty) {
            ChallengeDifficulty.EASY -> "Complete the 4×4 Sudoku (use digits 1–4)"
            ChallengeDifficulty.MEDIUM -> "Solve the 4×4 Sudoku (digits 1–4 per row, column, and 2×2 box)"
            ChallengeDifficulty.HARD -> "Solve the 6×6 Sudoku (digits 1–6 per row, column, and 2×3 box)"
        }

        return MindChallenge.Sudoku(
            id = "sudoku_${difficulty.name.lowercase()}_${random.nextInt(1_000_000)}",
            category = ChallengeCategory.SUDOKU,
            difficulty = difficulty,
            prompt = prompt,
            gridSize = gridSize,
            boxRows = boxRows,
            boxCols = boxCols,
            givenGrid = puzzle.toList(),
            solutionGrid = solved.toList(),
        )
    }

    fun isValidCompletedBoard(
        board: IntArray,
        gridSize: Int,
        boxRows: Int,
        boxCols: Int,
    ): Boolean {
        if (board.size != gridSize * gridSize) return false
        val seen = BooleanArray(gridSize + 1)

        for (r in 0 until gridSize) {
            seen.fill(false)
            for (c in 0 until gridSize) {
                val v = board[r * gridSize + c]
                if (v !in 1..gridSize || seen[v]) return false
                seen[v] = true
            }
        }

        for (c in 0 until gridSize) {
            seen.fill(false)
            for (r in 0 until gridSize) {
                val v = board[r * gridSize + c]
                if (seen[v]) return false
                seen[v] = true
            }
        }

        for (br in 0 until gridSize step boxRows) {
            for (bc in 0 until gridSize step boxCols) {
                seen.fill(false)
                for (dr in 0 until boxRows) {
                    for (dc in 0 until boxCols) {
                        val v = board[(br + dr) * gridSize + (bc + dc)]
                        if (seen[v]) return false
                        seen[v] = true
                    }
                }
            }
        }

        return true
    }

    internal fun countSolutions(
        board: IntArray,
        gridSize: Int,
        boxRows: Int,
        boxCols: Int,
        limit: Int = 2,
    ): Int {
        val working = board.copyOf()
        return solveCount(working, gridSize, boxRows, boxCols, limit)
    }

    private fun solveCount(
        board: IntArray,
        gridSize: Int,
        boxRows: Int,
        boxCols: Int,
        limit: Int,
    ): Int {
        var bestIdx = -1
        var bestUsedMask = 0
        var bestCount = gridSize + 1

        for (i in board.indices) {
            if (board[i] != 0) continue
            val r = i / gridSize
            val c = i % gridSize
            val usedMask = computeUsedMask(board, gridSize, boxRows, boxCols, r, c)
            var candidates = 0
            for (d in 1..gridSize) {
                if ((usedMask and (1 shl d)) == 0) {
                    candidates++
                }
            }
            if (candidates == 0) return 0
            if (candidates < bestCount) {
                bestCount = candidates
                bestIdx = i
                bestUsedMask = usedMask
                if (candidates == 1) break
            }
        }

        if (bestIdx == -1) {
            return 1
        }

        var solutions = 0
        for (d in 1..gridSize) {
            if ((bestUsedMask and (1 shl d)) == 0) {
                board[bestIdx] = d
                solutions += solveCount(board, gridSize, boxRows, boxCols, limit - solutions)
                board[bestIdx] = 0
                if (solutions >= limit) {
                    return solutions
                }
            }
        }
        return solutions
    }

    private fun computeUsedMask(
        board: IntArray,
        gridSize: Int,
        boxRows: Int,
        boxCols: Int,
        row: Int,
        col: Int,
    ): Int {
        var mask = 0
        val rowOffset = row * gridSize
        for (c in 0 until gridSize) {
            val v = board[rowOffset + c]
            if (v != 0) mask = mask or (1 shl v)
        }
        for (r in 0 until gridSize) {
            val v = board[r * gridSize + col]
            if (v != 0) mask = mask or (1 shl v)
        }
        val boxRowStart = (row / boxRows) * boxRows
        val boxColStart = (col / boxCols) * boxCols
        for (dr in 0 until boxRows) {
            for (dc in 0 until boxCols) {
                val v = board[(boxRowStart + dr) * gridSize + (boxColStart + dc)]
                if (v != 0) mask = mask or (1 shl v)
            }
        }
        return mask
    }

    private fun createShuffledSolvedBoard(
        gridSize: Int,
        boxRows: Int,
        boxCols: Int,
        random: Random,
    ): IntArray {
        val base = if (gridSize == 4) BASE_4X4 else BASE_6X6
        val digitMap = (1..gridSize).shuffled(random)

        val rowBands = (0 until (gridSize / boxRows)).shuffled(random)
        val rowOrder = rowBands.flatMap { band ->
            val rowsInBand = (0 until boxRows).shuffled(random)
            rowsInBand.map { dr -> band * boxRows + dr }
        }

        val colStacks = (0 until (gridSize / boxCols)).shuffled(random)
        val colOrder = colStacks.flatMap { stack ->
            val colsInStack = (0 until boxCols).shuffled(random)
            colsInStack.map { dc -> stack * boxCols + dc }
        }

        val transpose = (boxRows == boxCols) && random.nextBoolean()
        val result = IntArray(gridSize * gridSize)
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val srcR = rowOrder[r]
                val srcC = colOrder[c]
                val rawDigit = base[srcR * gridSize + srcC]
                val mappedDigit = digitMap[rawDigit - 1]
                if (transpose) {
                    result[c * gridSize + r] = mappedDigit
                } else {
                    result[r * gridSize + c] = mappedDigit
                }
            }
        }
        return result
    }
}

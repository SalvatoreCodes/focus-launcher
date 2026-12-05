package com.salvatorecodes.focuslauncher.challenge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SudokuChallengeGeneratorTest {

    @Test
    fun `generated sudokus across all difficulties have valid boards and unique solutions`() {
        for (difficulty in ChallengeDifficulty.entries) {
            repeat(20) { seed ->
                val puzzle = SudokuChallengeGenerator.generate(
                    difficulty = difficulty,
                    random = Random(seed + difficulty.ordinal * 100),
                )

                val expectedSize = if (difficulty == ChallengeDifficulty.HARD) 6 else 4
                assertEquals(expectedSize, puzzle.gridSize)
                assertEquals(expectedSize * expectedSize, puzzle.givenGrid.size)
                assertEquals(expectedSize * expectedSize, puzzle.solutionGrid.size)

                assertTrue(
                    "Solution grid must satisfy all Sudoku rules for $difficulty",
                    SudokuChallengeGenerator.isValidCompletedBoard(
                        board = puzzle.solutionGrid.toIntArray(),
                        gridSize = puzzle.gridSize,
                        boxRows = puzzle.boxRows,
                        boxCols = puzzle.boxCols,
                    ),
                )

                val blanks = puzzle.givenGrid.count { it == 0 }
                when (difficulty) {
                    ChallengeDifficulty.EASY -> assertTrue(blanks in 3..4)
                    ChallengeDifficulty.MEDIUM -> assertTrue(blanks in 6..8)
                    ChallengeDifficulty.HARD -> assertTrue(blanks in 8..12)
                }

                // Every given cell must match solution
                for (i in puzzle.givenGrid.indices) {
                    if (puzzle.givenGrid[i] != 0) {
                        assertEquals(puzzle.solutionGrid[i], puzzle.givenGrid[i])
                    }
                }

                // Given puzzle must have a strictly unique solution
                val count = SudokuChallengeGenerator.countSolutions(
                    board = puzzle.givenGrid.toIntArray(),
                    gridSize = puzzle.gridSize,
                    boxRows = puzzle.boxRows,
                    boxCols = puzzle.boxCols,
                    limit = 2,
                )
                assertEquals("Sudoku must have unique solution for $difficulty seed=$seed", 1, count)

                assertTrue(puzzle.isSolvedCorrectly(puzzle.solutionGrid))

                // Corrupting one cell must fail validation
                val broken = puzzle.solutionGrid.toMutableList()
                val firstZeroIdx = puzzle.givenGrid.indexOfFirst { it == 0 }
                broken[firstZeroIdx] = (broken[firstZeroIdx] % puzzle.gridSize) + 1
                assertFalse(puzzle.isSolvedCorrectly(broken))
            }
        }
    }
}

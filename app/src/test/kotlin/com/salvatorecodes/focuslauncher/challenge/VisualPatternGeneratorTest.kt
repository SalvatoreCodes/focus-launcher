package com.salvatorecodes.focuslauncher.challenge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class VisualPatternGeneratorTest {

    @Test
    fun `generates 3x3 visual matrices with 4 distinct options across all difficulties`() {
        for (difficulty in ChallengeDifficulty.entries) {
            repeat(40) { seed ->
                val matrix = VisualPatternGenerator.generate(
                    difficulty = difficulty,
                    random = Random(seed + difficulty.ordinal * 200),
                )

                assertEquals(ChallengeCategory.VISUAL_PATTERN, matrix.category)
                assertEquals(difficulty, matrix.difficulty)
                assertEquals(9, matrix.cells.size)
                for (i in 0 until 8) {
                    assertNotNull("Cell $i must be non-null", matrix.cells[i])
                }
                assertNull("Bottom-right cell must be null (?)", matrix.cells[8])

                assertEquals(4, matrix.options.size)
                assertEquals("All 4 options must be distinct", 4, matrix.options.toSet().size)
                assertTrue(matrix.correctIndex in 0..3)
                assertTrue(matrix.isCorrectChoice(matrix.correctIndex))
                assertFalse(matrix.isCorrectChoice((matrix.correctIndex + 1) % 4))
            }
        }
    }
}

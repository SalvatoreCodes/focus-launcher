package com.salvatorecodes.focuslauncher.challenge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MemoryAndWordChallengeTest {

    @Test
    fun `generates valid grid and digit memory challenges across all difficulties`() {
        for (difficulty in ChallengeDifficulty.entries) {
            var sawGrid = false
            var sawDigits = false
            repeat(40) { seed ->
                val challenge = MemoryChallengeGenerator.generate(
                    difficulty = difficulty,
                    random = Random(seed + difficulty.ordinal * 300),
                )
                assertEquals(ChallengeCategory.MEMORY, challenge.category)
                assertEquals(difficulty, challenge.difficulty)

                when (challenge) {
                    is MindChallenge.GridMemory -> {
                        sawGrid = true
                        val total = challenge.gridSize * challenge.gridSize
                        assertTrue(challenge.gridSize in 3..4)
                        assertTrue(challenge.targetCells.size in 3..7)
                        assertTrue(challenge.targetCells.all { it in 0 until total })
                        assertTrue(challenge.previewMillis >= 3000L)
                        assertTrue(challenge.isCorrectSelection(challenge.targetCells))
                        assertFalse(challenge.isCorrectSelection(emptySet()))
                    }

                    is MindChallenge.DigitMemory -> {
                        sawDigits = true
                        assertTrue(challenge.digitsToShow.length in 4..6)
                        assertTrue(challenge.digitsToShow.all { it.isDigit() })
                        val expected = if (challenge.reverseOrder) {
                            challenge.digitsToShow.reversed()
                        } else {
                            challenge.digitsToShow
                        }
                        assertEquals(expected, challenge.expectedAnswer)
                        assertTrue(challenge.isCorrectAnswer(expected))
                        assertFalse(challenge.isCorrectAnswer("000"))
                    }

                    else -> error("Unexpected challenge type $challenge")
                }
            }
            assertTrue("Expected both GridMemory and DigitMemory for $difficulty", sawGrid && sawDigits)
        }
    }

    @Test
    fun `generates valid word unscramble and verbal choice puzzles across all difficulties`() {
        for (difficulty in ChallengeDifficulty.entries) {
            var sawUnscramble = false
            var sawMultipleChoice = false
            repeat(40) { seed ->
                val challenge = WordChallengeBank.generate(
                    difficulty = difficulty,
                    random = Random(seed + difficulty.ordinal * 400),
                )
                assertEquals(ChallengeCategory.WORD, challenge.category)
                assertEquals(difficulty, challenge.difficulty)

                when (challenge) {
                    is MindChallenge.TextInput -> {
                        sawUnscramble = true
                        val target = challenge.acceptedAnswers.first()
                        val shownLetters = challenge.prompt.removePrefix("Unscramble: ").replace(" ", "")
                        assertNotEquals("Scrambled letters must differ from answer", target, shownLetters)
                        assertEquals(target.toList().sorted(), shownLetters.toList().sorted())
                        assertTrue(challenge.isCorrectTextAnswer(" ${target.lowercase()} "))
                        assertFalse(challenge.isCorrectTextAnswer("WRONG"))
                    }

                    is MindChallenge.MultipleChoice -> {
                        sawMultipleChoice = true
                        assertEquals(4, challenge.options.size)
                        assertEquals(4, challenge.options.toSet().size)
                        assertTrue(challenge.correctIndex in 0..3)
                        assertTrue(challenge.isCorrectChoice(challenge.correctIndex))
                        assertFalse(challenge.isCorrectChoice((challenge.correctIndex + 1) % 4))
                    }

                    else -> error("Unexpected challenge type $challenge")
                }
            }
            assertTrue("Expected both TextInput and MultipleChoice for $difficulty", sawUnscramble && sawMultipleChoice)
        }
    }
}

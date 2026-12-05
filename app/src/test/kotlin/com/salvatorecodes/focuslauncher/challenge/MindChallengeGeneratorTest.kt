package com.salvatorecodes.focuslauncher.challenge

import com.salvatorecodes.focuslauncher.data.MindChallengeCategoriesCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MindChallengeGeneratorTest {

    @Test
    fun `generates valid non-negative math exercises across all difficulties`() {
        for (difficulty in ChallengeDifficulty.entries) {
            repeat(150) { seed ->
                val challenge = MindChallengeGenerator.generate(
                    difficulty = difficulty,
                    enabledCategories = setOf(ChallengeCategory.MATH),
                    random = Random(seed),
                ) as MindChallenge.NumericInput

                assertEquals(ChallengeCategory.MATH, challenge.category)
                assertEquals(difficulty, challenge.difficulty)
                assertTrue("Expected non-negative math answer, got ${challenge.expectedAnswer}", challenge.expectedAnswer >= 0)
                assertTrue(challenge.prompt.isNotBlank())
                assertTrue(challenge.isCorrectNumericAnswer(" ${challenge.expectedAnswer} "))
                assertFalse(challenge.isCorrectNumericAnswer("${challenge.expectedAnswer + 1}"))
                assertFalse(challenge.isCorrectNumericAnswer("abc"))
            }
        }
    }

    @Test
    fun `generates valid non-negative number sequence exercises across all difficulties`() {
        for (difficulty in ChallengeDifficulty.entries) {
            repeat(150) { seed ->
                val challenge = MindChallengeGenerator.generate(
                    difficulty = difficulty,
                    enabledCategories = setOf(ChallengeCategory.SEQUENCE),
                    random = Random(seed + 1000),
                ) as MindChallenge.NumericInput

                assertEquals(ChallengeCategory.SEQUENCE, challenge.category)
                assertEquals(difficulty, challenge.difficulty)
                assertTrue(challenge.expectedAnswer >= 0)
                assertTrue(challenge.prompt.endsWith(", ?"))
                val parts = challenge.prompt.removeSuffix(", ?").split(", ")
                assertTrue("Expected at least 4 sequence terms", parts.size >= 4)
                assertTrue(parts.all { it.toIntOrNull() != null })
                assertTrue(challenge.isCorrectNumericAnswer(challenge.expectedAnswer.toString()))
            }
        }
    }

    @Test
    fun `reading bank has at least 10 valid passages per difficulty and respects avoidIds`() {
        for (difficulty in ChallengeDifficulty.entries) {
            val allForDifficulty = ReadingChallengeBank.entries.filter { it.difficulty == difficulty }
            assertTrue("Expected >= 10 reading entries for $difficulty", allForDifficulty.size >= 10)

            for (entry in allForDifficulty) {
                assertTrue(entry.passage.isNotBlank())
                assertTrue(entry.question.isNotBlank())
                val options = listOf(entry.correctOption) + entry.distractors
                assertEquals(4, options.size)
                assertEquals("Options must be unique for ${entry.id}", 4, options.toSet().size)
            }

            val first = MindChallengeGenerator.generate(
                difficulty = difficulty,
                enabledCategories = setOf(ChallengeCategory.READING),
                random = Random(42),
            ) as MindChallenge.MultipleChoice
            val second = MindChallengeGenerator.generate(
                difficulty = difficulty,
                enabledCategories = setOf(ChallengeCategory.READING),
                avoidIds = setOf(first.id),
                random = Random(42),
            ) as MindChallenge.MultipleChoice

            assertNotEquals(first.id, second.id)
            assertTrue(first.isCorrectChoice(first.correctIndex))
            assertFalse(first.isCorrectChoice((first.correctIndex + 1) % 4))
        }
    }

    @Test
    fun `generates valid logic puzzles across all difficulties`() {
        for (difficulty in ChallengeDifficulty.entries) {
            repeat(100) { seed ->
                val challenge = MindChallengeGenerator.generate(
                    difficulty = difficulty,
                    enabledCategories = setOf(ChallengeCategory.LOGIC),
                    random = Random(seed + 5000),
                ) as MindChallenge.MultipleChoice

                assertEquals(ChallengeCategory.LOGIC, challenge.category)
                assertEquals(difficulty, challenge.difficulty)
                assertTrue(challenge.prompt.isNotBlank())
                assertEquals(4, challenge.options.size)
                assertEquals(4, challenge.options.toSet().size)
                assertTrue(challenge.correctIndex in 0..3)
                assertTrue(challenge.isCorrectChoice(challenge.correctIndex))
                assertFalse(challenge.isCorrectChoice((challenge.correctIndex + 1) % 4))
            }
        }
    }

    @Test
    fun `empty category set falls back cleanly to all categories`() {
        val generated = MindChallengeGenerator.generate(
            difficulty = ChallengeDifficulty.EASY,
            enabledCategories = emptySet(),
            random = Random(7),
        )
        assertTrue(generated.category in ChallengeCategory.entries)
    }

    @Test
    fun `MindChallengeCategoriesCodec persists toggles and prevents empty category set`() {
        assertEquals(ChallengeCategory.entries.toSet(), MindChallengeCategoriesCodec.parse(null))
        assertEquals(ChallengeCategory.entries.toSet(), MindChallengeCategoriesCodec.parse("invalid"))

        val subset = setOf(ChallengeCategory.MATH, ChallengeCategory.READING)
        val roundTripped = MindChallengeCategoriesCodec.parse(MindChallengeCategoriesCodec.serialize(subset))
        assertEquals(subset, roundTripped)

        val downToOne = MindChallengeCategoriesCodec.toggle(subset, ChallengeCategory.MATH)
        assertEquals(setOf(ChallengeCategory.READING), downToOne)

        // Cannot disable the last remaining category
        val stillOne = MindChallengeCategoriesCodec.toggle(downToOne, ChallengeCategory.READING)
        assertEquals(setOf(ChallengeCategory.READING), stillOne)

        val addedBack = MindChallengeCategoriesCodec.toggle(stillOne, ChallengeCategory.LOGIC)
        assertEquals(setOf(ChallengeCategory.READING, ChallengeCategory.LOGIC), addedBack)
    }

    @Test
    fun `all 8 challenge categories generate valid exercises across all difficulties`() {
        assertEquals(8, ChallengeCategory.entries.size)
        for (category in ChallengeCategory.entries) {
            for (difficulty in ChallengeDifficulty.entries) {
                val challenge = MindChallengeGenerator.generate(
                    difficulty = difficulty,
                    enabledCategories = setOf(category),
                    random = Random(123 + category.ordinal + difficulty.ordinal * 10),
                )
                assertEquals(category, challenge.category)
                assertEquals(difficulty, challenge.difficulty)
                assertTrue(challenge.prompt.isNotBlank())
            }
        }
    }
}

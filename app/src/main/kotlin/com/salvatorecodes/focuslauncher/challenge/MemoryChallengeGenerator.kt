package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

object MemoryChallengeGenerator {

    fun generate(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default,
    ): MindChallenge {
        return if (random.nextBoolean()) {
            generateGridMemory(difficulty, random)
        } else {
            generateDigitMemory(difficulty, random)
        }
    }

    fun generateGridMemory(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default,
    ): MindChallenge.GridMemory {
        val gridSize: Int
        val targetCount: Int
        val previewMillis: Long

        when (difficulty) {
            ChallengeDifficulty.EASY -> {
                gridSize = 3
                targetCount = random.nextInt(3, 5)
                previewMillis = 3_500L
            }

            ChallengeDifficulty.MEDIUM -> {
                gridSize = 3
                targetCount = 5
                previewMillis = 3_500L
            }

            ChallengeDifficulty.HARD -> {
                gridSize = 4
                targetCount = random.nextInt(6, 8)
                previewMillis = 4_000L
            }
        }

        val totalCells = gridSize * gridSize
        val targetCells = (0 until totalCells).shuffled(random).take(targetCount).toSet()

        return MindChallenge.GridMemory(
            id = "mem_grid_${difficulty.name.lowercase()}_${random.nextInt(1_000_000)}",
            category = ChallengeCategory.MEMORY,
            difficulty = difficulty,
            prompt = "Remember the highlighted squares",
            gridSize = gridSize,
            targetCells = targetCells,
            previewMillis = previewMillis,
        )
    }

    fun generateDigitMemory(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default,
    ): MindChallenge.DigitMemory {
        val length: Int
        val reverseOrder: Boolean
        val previewMillis: Long

        when (difficulty) {
            ChallengeDifficulty.EASY -> {
                length = 4
                reverseOrder = false
                previewMillis = 3_000L
            }

            ChallengeDifficulty.MEDIUM -> {
                reverseOrder = random.nextBoolean()
                length = if (reverseOrder) 4 else 5
                previewMillis = 3_500L
            }

            ChallengeDifficulty.HARD -> {
                reverseOrder = random.nextBoolean()
                length = if (reverseOrder) 5 else 6
                previewMillis = 4_000L
            }
        }

        val digits = buildDigitString(length, random)
        val expected = if (reverseOrder) digits.reversed() else digits
        val prompt = if (reverseOrder) {
            "Remember these digits — type them in REVERSE order"
        } else {
            "Remember these digits"
        }

        return MindChallenge.DigitMemory(
            id = "mem_digits_${difficulty.name.lowercase()}_${random.nextInt(1_000_000)}",
            category = ChallengeCategory.MEMORY,
            difficulty = difficulty,
            prompt = prompt,
            digitsToShow = digits,
            expectedAnswer = expected,
            reverseOrder = reverseOrder,
            previewMillis = previewMillis,
        )
    }

    private fun buildDigitString(length: Int, random: Random): String {
        val builder = StringBuilder(length)
        var lastDigit = -1
        var repeatRun = 0
        repeat(length) {
            var digit: Int
            do {
                digit = random.nextInt(0, 10)
            } while (digit == lastDigit && repeatRun >= 1)
            repeatRun = if (digit == lastDigit) repeatRun + 1 else 0
            lastDigit = digit
            builder.append(digit)
        }
        return builder.toString()
    }
}

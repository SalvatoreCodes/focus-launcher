package com.salvatorecodes.focuslauncher.challenge

enum class ChallengeDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

enum class ChallengeCategory(val label: String) {
    MATH("Math"),
    READING("Reading"),
    SEQUENCE("Patterns"),
    LOGIC("Logic"),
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
}

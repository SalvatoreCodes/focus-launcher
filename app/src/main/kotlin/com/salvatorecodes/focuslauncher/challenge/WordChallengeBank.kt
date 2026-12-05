package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

object WordChallengeBank {

    private data class UnscrambleItem(
        val id: String,
        val difficulty: ChallengeDifficulty,
        val word: String,
        val clue: String,
    )

    private data class WordMcItem(
        val id: String,
        val difficulty: ChallengeDifficulty,
        val prompt: String,
        val correctAnswer: String,
        val distractors: List<String>,
    )

    private val UNSCRAMBLE_ITEMS = listOf(
        // EASY (5 letters)
        UnscrambleItem("w_u_e1", ChallengeDifficulty.EASY, "FOCUS", "Clear attention on one task"),
        UnscrambleItem("w_u_e2", ChallengeDifficulty.EASY, "QUIET", "Little or no sound"),
        UnscrambleItem("w_u_e3", ChallengeDifficulty.EASY, "BRAIN", "Organ inside the skull"),
        UnscrambleItem("w_u_e4", ChallengeDifficulty.EASY, "CLOCK", "Device that shows the time"),
        UnscrambleItem("w_u_e5", ChallengeDifficulty.EASY, "PAUSE", "Brief stop before continuing"),
        UnscrambleItem("w_u_e6", ChallengeDifficulty.EASY, "THINK", "Use your mind to reason"),
        // MEDIUM (6-7 letters)
        UnscrambleItem("w_u_m1", ChallengeDifficulty.MEDIUM, "MINDFUL", "Present and fully aware"),
        UnscrambleItem("w_u_m2", ChallengeDifficulty.MEDIUM, "SIMPLE", "Plain and free of clutter"),
        UnscrambleItem("w_u_m3", ChallengeDifficulty.MEDIUM, "HABITS", "Regular routines you repeat"),
        UnscrambleItem("w_u_m4", ChallengeDifficulty.MEDIUM, "SILENCE", "Complete absence of noise"),
        UnscrambleItem("w_u_m5", ChallengeDifficulty.MEDIUM, "CLARITY", "Clear and sharp understanding"),
        UnscrambleItem("w_u_m6", ChallengeDifficulty.MEDIUM, "BALANCE", "Steady and even proportion"),
        // HARD (8-9 letters)
        UnscrambleItem("w_u_h1", ChallengeDifficulty.HARD, "ATTENTION", "Sustained focus on one subject"),
        UnscrambleItem("w_u_h2", ChallengeDifficulty.HARD, "PATIENCE", "Waiting calmly without frustration"),
        UnscrambleItem("w_u_h3", ChallengeDifficulty.HARD, "DISCIPLINE", "Consistent self-control in action"),
        UnscrambleItem("w_u_h4", ChallengeDifficulty.HARD, "MONOCHROME", "Composed only of black, white, and gray"),
        UnscrambleItem("w_u_h5", ChallengeDifficulty.HARD, "SERENITY", "Deep calm and untroubled peace"),
        UnscrambleItem("w_u_h6", ChallengeDifficulty.HARD, "MEMORY", "Ability to retain and recall information"),
    )

    private val MC_ITEMS = listOf(
        // EASY — analogies & odd-one-out
        WordMcItem(
            id = "w_mc_e1",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Clock is to Time as Thermometer is to ___",
            correctAnswer = "Temperature",
            distractors = listOf("Distance", "Weight", "Volume"),
        ),
        WordMcItem(
            id = "w_mc_e2",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Which word does not belong?",
            correctAnswer = "Piano",
            distractors = listOf("Oak", "Maple", "Cedar"),
        ),
        WordMcItem(
            id = "w_mc_e3",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Page is to Book as Brick is to ___",
            correctAnswer = "Wall",
            distractors = listOf("Paper", "Ink", "Feather"),
        ),
        WordMcItem(
            id = "w_mc_e4",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Which word does not belong?",
            correctAnswer = "Compass",
            distractors = listOf("Circle", "Triangle", "Square"),
        ),
        WordMcItem(
            id = "w_mc_e5",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Key is to Lock as Password is to ___",
            correctAnswer = "Account",
            distractors = listOf("Window", "Ladder", "Carpet"),
        ),
        WordMcItem(
            id = "w_mc_e6",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Which word does not belong?",
            correctAnswer = "Bicycle",
            distractors = listOf("River", "Lake", "Ocean"),
        ),
        // MEDIUM — relationships & odd-one-out
        WordMcItem(
            id = "w_mc_m1",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Architect is to Blueprint as Composer is to ___",
            correctAnswer = "Score",
            distractors = listOf("Brick", "Telescope", "Canvas"),
        ),
        WordMcItem(
            id = "w_mc_m2",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Which word does not belong?",
            correctAnswer = "Granite",
            distractors = listOf("Copper", "Iron", "Silver"),
        ),
        WordMcItem(
            id = "w_mc_m3",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Drought is to Rain as Famine is to ___",
            correctAnswer = "Food",
            distractors = listOf("Wind", "Dust", "Shadow"),
        ),
        WordMcItem(
            id = "w_mc_m4",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Prologue is to Beginning as Epilogue is to ___",
            correctAnswer = "Ending",
            distractors = listOf("Middle", "Chapter", "Glossary"),
        ),
        WordMcItem(
            id = "w_mc_m5",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Which word does not belong?",
            correctAnswer = "Skeptical",
            distractors = listOf("Benevolent", "Generous", "Charitable"),
        ),
        WordMcItem(
            id = "w_mc_m6",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Odometer is to Mileage as Barometer is to ___",
            correctAnswer = "Air pressure",
            distractors = listOf("Voltage", "Depth", "Loudness"),
        ),
        // HARD — deeper analogies & vocabulary
        WordMcItem(
            id = "w_mc_h1",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Ephemeral is to Permanent as Candid is to ___",
            correctAnswer = "Deceptive",
            distractors = listOf("Brief", "Artless", "Fragile"),
        ),
        WordMcItem(
            id = "w_mc_h2",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Which word is closest in meaning to 'LACONIC'?",
            correctAnswer = "Concise",
            distractors = listOf("Verbose", "Careless", "Circular"),
        ),
        WordMcItem(
            id = "w_mc_h3",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Cacophony is to Sound as Clutter is to ___",
            correctAnswer = "Space",
            distractors = listOf("Silence", "Color", "Memory"),
        ),
        WordMcItem(
            id = "w_mc_h4",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Which word does not belong?",
            correctAnswer = "Mitigate",
            distractors = listOf("Amplify", "Escalate", "Intensify"),
        ),
        WordMcItem(
            id = "w_mc_h5",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Axiom is to Proof as Premise is to ___",
            correctAnswer = "Conclusion",
            distractors = listOf("Contradiction", "Assumption", "Digression"),
        ),
        WordMcItem(
            id = "w_mc_h6",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Which word is opposite in meaning to 'PRAGMATIC'?",
            correctAnswer = "Impractical",
            distractors = listOf("Realistic", "Methodical", "Thrifty"),
        ),
    )

    fun generate(
        difficulty: ChallengeDifficulty,
        avoidIds: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): MindChallenge {
        val unscramblePool = UNSCRAMBLE_ITEMS.filter { it.difficulty == difficulty }
        val mcPool = MC_ITEMS.filter { it.difficulty == difficulty }

        val pickUnscramble = when {
            unscramblePool.isEmpty() -> false
            mcPool.isEmpty() -> true
            else -> random.nextBoolean()
        }

        return if (pickUnscramble) {
            val fresh = unscramblePool.filterNot { it.id in avoidIds }
            val chosen = (fresh.ifEmpty { unscramblePool }).let { it[random.nextInt(it.size)] }
            val scrambled = scrambleWord(chosen.word, random)
            val spacedLetters = scrambled.toCharArray().joinToString("  ")
            MindChallenge.TextInput(
                id = chosen.id,
                category = ChallengeCategory.WORD,
                difficulty = difficulty,
                prompt = "Unscramble: $spacedLetters",
                helperHint = "Clue: ${chosen.clue}",
                acceptedAnswers = setOf(chosen.word),
            )
        } else {
            val fresh = mcPool.filterNot { it.id in avoidIds }
            val chosen = (fresh.ifEmpty { mcPool }).let { it[random.nextInt(it.size)] }
            val shuffledOptions = (listOf(chosen.correctAnswer) + chosen.distractors).shuffled(random)
            MindChallenge.MultipleChoice(
                id = chosen.id,
                category = ChallengeCategory.WORD,
                difficulty = difficulty,
                prompt = chosen.prompt,
                options = shuffledOptions,
                correctIndex = shuffledOptions.indexOf(chosen.correctAnswer),
            )
        }
    }

    internal fun scrambleWord(word: String, random: Random = Random.Default): String {
        if (word.length <= 1) return word
        val chars = word.toCharArray().toMutableList()
        repeat(12) {
            chars.shuffle(random)
            val candidate = chars.joinToString("")
            if (candidate != word) return candidate
        }
        // Deterministic fallback rotation guaranteed to differ when not all chars are identical
        val rotated = word.drop(1) + word.first()
        return if (rotated != word) rotated else word.reversed()
    }
}

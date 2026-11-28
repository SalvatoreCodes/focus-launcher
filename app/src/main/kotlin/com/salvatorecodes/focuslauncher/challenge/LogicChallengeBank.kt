package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

internal data class LogicPromptTemplate(
    val id: String,
    val difficulty: ChallengeDifficulty,
    val prompt: String,
    val correctOption: String,
    val distractors: List<String>,
)

internal object LogicChallengeBank {

    private val names = listOf("Aria", "Bram", "Cora", "Dante", "Elena", "Finn", "Iris", "Jude")
    private val days = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday",
    )

    private val curatedEntries: List<LogicPromptTemplate> = listOf(
        // EASY (6)
        LogicPromptTemplate(
            id = "logic_easy_01",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "All oak trees in the park have deep roots. This tree in the park is an oak. What must be true?",
            correctOption = "This tree has deep roots",
            distractors = listOf(
                "Only oak trees have deep roots",
                "Every tree in the park is an oak",
                "This tree is the tallest in the park",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_easy_02",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "A bottle and a cork together cost 110 cents. The bottle costs 100 cents more than the cork. How much does the cork cost?",
            correctOption = "5 cents",
            distractors = listOf(
                "10 cents",
                "15 cents",
                "20 cents",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_easy_03",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "You enter a dark room with one match, a candle, an oil lamp, and a fireplace. Which should you light first?",
            correctOption = "The match",
            distractors = listOf(
                "The candle",
                "The oil lamp",
                "The fireplace",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_easy_04",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "In a race, you overtake the person in second place. What place are you in now?",
            correctOption = "Second place",
            distractors = listOf(
                "First place",
                "Third place",
                "Fourth place",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_easy_05",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "Every book on the top shelf is a biography. No biography in this room has a red cover. What follows?",
            correctOption = "No book on the top shelf has a red cover",
            distractors = listOf(
                "All books on lower shelves have red covers",
                "Every biography is on the top shelf",
                "Some books on the top shelf have red covers",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_easy_06",
            difficulty = ChallengeDifficulty.EASY,
            prompt = "A drawer holds 6 black socks and 6 white socks in the dark. How many socks must you pull out to be certain of a matching pair?",
            correctOption = "3 socks",
            distractors = listOf(
                "2 socks",
                "4 socks",
                "7 socks",
            ),
        ),

        // MEDIUM (6)
        LogicPromptTemplate(
            id = "logic_med_01",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "If it rains, the trail is muddy. The trail is not muddy right now. What can you conclude for certain?",
            correctOption = "It is not raining",
            distractors = listOf(
                "It will rain tomorrow",
                "The sun is shining brightly",
                "No one walked on the trail today",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_med_02",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Five machines take 5 minutes to make 5 parts. How long would 100 machines take to make 100 parts?",
            correctOption = "5 minutes",
            distractors = listOf(
                "100 minutes",
                "20 minutes",
                "1 minute",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_med_03",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "A snail climbs 3 meters up a 10-meter wall each day and slips down 2 meters each night. On which day does it reach the top?",
            correctOption = "Day 8",
            distractors = listOf(
                "Day 10",
                "Day 9",
                "Day 7",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_med_04",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Out of 20 people at a meeting, 12 speak French and 11 speak Spanish. Everyone speaks at least one of the two. How many speak both?",
            correctOption = "3 people",
            distractors = listOf(
                "1 person",
                "5 people",
                "9 people",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_med_05",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "All folders marked 'Archive' are locked. Some locked folders contain photos. Which statement MUST be true?",
            correctOption = "No guarantee that Archive folders contain photos",
            distractors = listOf(
                "Every Archive folder contains photos",
                "No Archive folder contains photos",
                "All photo folders are marked Archive",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_med_06",
            difficulty = ChallengeDifficulty.MEDIUM,
            prompt = "Three boxes are mislabeled: 'Apples', 'Oranges', and 'Mixed'. You may pick one fruit from one box without looking inside. Which box do you pick from to relabel all three?",
            correctOption = "The box labeled 'Mixed'",
            distractors = listOf(
                "The box labeled 'Apples'",
                "The box labeled 'Oranges'",
                "It is impossible with one pick",
            ),
        ),

        // HARD (6)
        LogicPromptTemplate(
            id = "logic_hard_01",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Three people—Ana, Ben, and Cal—each wear a different color: red, blue, or green. Ana does not wear red. Ben wears neither red nor green. Who wears green?",
            correctOption = "Ana",
            distractors = listOf(
                "Ben",
                "Cal",
                "Cannot be determined",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_hard_02",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "A town has knights (always tell truth) and knaves (always lie). You meet A and B. A says: 'At least one of us is a knave.' What are A and B?",
            correctOption = "A is a knight and B is a knave",
            distractors = listOf(
                "Both A and B are knights",
                "Both A and B are knaves",
                "A is a knave and B is a knight",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_hard_03",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Four keys open four doors. If Key 1 is tried on each door in turn, at most how many failed tries can happen before you know which door every key opens?",
            correctOption = "6 tries",
            distractors = listOf(
                "4 tries",
                "10 tries",
                "12 tries",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_hard_04",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Rule: 'If a card has a vowel on one side, it has an even number on the other.' Four cards show: E, K, 4, 7. Which two cards must you flip to test the rule?",
            correctOption = "E and 7",
            distractors = listOf(
                "E and 4",
                "K and 7",
                "4 and 7",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_hard_05",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "Four friends sit in chairs 1 to 4 from left to right. Maya sits immediately left of Leo. Omar sits in chair 4, and Dana does not sit next to Maya. Who sits in chair 1?",
            correctOption = "Maya",
            distractors = listOf(
                "Leo",
                "Dana",
                "Cannot be determined",
            ),
        ),
        LogicPromptTemplate(
            id = "logic_hard_06",
            difficulty = ChallengeDifficulty.HARD,
            prompt = "A lily pad doubles in size each day. On Day 30 it covers the entire pond. On which day did it cover half the pond?",
            correctOption = "Day 29",
            distractors = listOf(
                "Day 15",
                "Day 20",
                "Day 28",
            ),
        ),
    )

    fun generate(
        difficulty: ChallengeDifficulty,
        avoidIds: Set<String>,
        random: Random,
    ): MindChallenge.MultipleChoice {
        val useProcedural = when (difficulty) {
            ChallengeDifficulty.EASY -> random.nextBoolean()
            ChallengeDifficulty.MEDIUM -> random.nextBoolean()
            ChallengeDifficulty.HARD -> random.nextInt(3) == 0
        }
        if (useProcedural) {
            return when (difficulty) {
                ChallengeDifficulty.EASY -> generateEasyProcedural(random)
                ChallengeDifficulty.MEDIUM -> generateMediumProcedural(random)
                ChallengeDifficulty.HARD -> generateHardOrderingProcedural(random)
            }
        }
        val pool = curatedEntries.filter { it.difficulty == difficulty }
        val filtered = pool.filterNot { it.id in avoidIds }.ifEmpty { pool }
        val chosen = filtered[random.nextInt(filtered.size)]
        return buildChoice(
            id = chosen.id,
            difficulty = difficulty,
            prompt = chosen.prompt,
            correct = chosen.correctOption,
            distractors = chosen.distractors,
            random = random,
        )
    }

    private fun generateEasyProcedural(random: Random): MindChallenge.MultipleChoice {
        return if (random.nextBoolean()) {
            val picked = names.shuffled(random).take(3)
            val a = picked[0]
            val b = picked[1]
            val c = picked[2]
            val askHighest = random.nextBoolean()
            val prompt = "$a is faster than $b, and $b is faster than $c. Who is the ${if (askHighest) "fastest" else "slowest"}?"
            val correct = if (askHighest) a else c
            val distractors = listOf(
                if (askHighest) b else a,
                if (askHighest) c else b,
                "Cannot be determined",
            )
            buildChoice(
                id = "logic_proc_easy_${random.nextInt(1_000_000)}",
                difficulty = ChallengeDifficulty.EASY,
                prompt = prompt,
                correct = correct,
                distractors = distractors,
                random = random,
            )
        } else {
            val todayIdx = random.nextInt(days.size)
            val offset = random.nextInt(2, 6)
            val targetIdx = (todayIdx + offset) % days.size
            val wrongIndices = days.indices.filter { it != targetIdx }.shuffled(random).take(3)
            buildChoice(
                id = "logic_proc_day_easy_${random.nextInt(1_000_000)}",
                difficulty = ChallengeDifficulty.EASY,
                prompt = "If today is ${days[todayIdx]}, what day of the week is it $offset days from now?",
                correct = days[targetIdx],
                distractors = wrongIndices.map { days[it] },
                random = random,
            )
        }
    }

    private fun generateMediumProcedural(random: Random): MindChallenge.MultipleChoice {
        return if (random.nextBoolean()) {
            val picked = names.shuffled(random).take(4)
            // Strict descending order: picked[0] > picked[1] > picked[2] > picked[3]
            val askSecond = random.nextBoolean()
            val prompt = "${picked[1]} finished ahead of ${picked[2]}. " +
                "${picked[3]} finished behind ${picked[2]}, and ${picked[0]} finished ahead of ${picked[1]}. " +
                "Who finished ${if (askSecond) "second" else "third"}?"
            val correct = if (askSecond) picked[1] else picked[2]
            val distractors = picked.filter { it != correct }
            buildChoice(
                id = "logic_proc_med_${random.nextInt(1_000_000)}",
                difficulty = ChallengeDifficulty.MEDIUM,
                prompt = prompt,
                correct = correct,
                distractors = distractors,
                random = random,
            )
        } else {
            val baseIdx = random.nextInt(days.size)
            val k = random.nextInt(2, 5)
            // k days before yesterday was days[baseIdx] => today = (baseIdx + 1 + k) % 7, tomorrow = (baseIdx + 2 + k) % 7
            val tomorrowIdx = (baseIdx + 2 + k) % days.size
            val wrongIndices = days.indices.filter { it != tomorrowIdx }.shuffled(random).take(3)
            buildChoice(
                id = "logic_proc_day_med_${random.nextInt(1_000_000)}",
                difficulty = ChallengeDifficulty.MEDIUM,
                prompt = "If $k days before yesterday was ${days[baseIdx]}, what day is tomorrow?",
                correct = days[tomorrowIdx],
                distractors = wrongIndices.map { days[it] },
                random = random,
            )
        }
    }

    private fun generateHardOrderingProcedural(random: Random): MindChallenge.MultipleChoice {
        val picked = names.shuffled(random).take(4)
        // Strict height order: picked[0] < picked[1] < picked[2] < picked[3] (tallest = picked[3])
        val askIndex = random.nextInt(1, 3) // 1 = second shortest, 2 = second tallest
        val questionWord = if (askIndex == 1) "second shortest" else "second tallest"
        val prompt = "${picked[0]} is shorter than ${picked[2]}. " +
            "${picked[1]} is taller than ${picked[0]} but shorter than ${picked[2]}. " +
            "${picked[3]} is taller than ${picked[2]}. Who is the $questionWord?"
        val correct = picked[askIndex]
        val distractors = picked.filter { it != correct }
        return buildChoice(
            id = "logic_proc_hard_${random.nextInt(1_000_000)}",
            difficulty = ChallengeDifficulty.HARD,
            prompt = prompt,
            correct = correct,
            distractors = distractors,
            random = random,
        )
    }

    private fun buildChoice(
        id: String,
        difficulty: ChallengeDifficulty,
        prompt: String,
        correct: String,
        distractors: List<String>,
        random: Random,
    ): MindChallenge.MultipleChoice {
        val options = (listOf(correct) + distractors).shuffled(random)
        return MindChallenge.MultipleChoice(
            id = id,
            category = ChallengeCategory.LOGIC,
            difficulty = difficulty,
            passage = null,
            prompt = prompt,
            options = options,
            correctIndex = options.indexOf(correct),
        )
    }
}

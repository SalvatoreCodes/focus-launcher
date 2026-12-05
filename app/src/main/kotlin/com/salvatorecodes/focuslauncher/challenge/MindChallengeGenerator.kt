package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

object MindChallengeGenerator {

    fun generate(
        difficulty: ChallengeDifficulty,
        enabledCategories: Set<ChallengeCategory>,
        avoidIds: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): MindChallenge {
        val activeCategories = enabledCategories.ifEmpty { ChallengeCategory.entries.toSet() }.toList()
        val chosenCategory = activeCategories[random.nextInt(activeCategories.size)]
        return when (chosenCategory) {
            ChallengeCategory.MATH -> generateMath(difficulty, random)
            ChallengeCategory.SUDOKU -> SudokuChallengeGenerator.generate(difficulty, random)
            ChallengeCategory.VISUAL_PATTERN -> VisualPatternGenerator.generate(difficulty, random)
            ChallengeCategory.SEQUENCE -> generateSequence(difficulty, random)
            ChallengeCategory.MEMORY -> MemoryChallengeGenerator.generate(difficulty, random)
            ChallengeCategory.READING -> ReadingChallengeBank.pick(difficulty, avoidIds, random)
            ChallengeCategory.WORD -> WordChallengeBank.generate(difficulty, avoidIds, random)
            ChallengeCategory.LOGIC -> LogicChallengeBank.generate(difficulty, avoidIds, random)
        }
    }

    private fun generateMath(
        difficulty: ChallengeDifficulty,
        random: Random,
    ): MindChallenge.NumericInput {
        val uid = random.nextInt(1_000_000)
        return when (difficulty) {
            ChallengeDifficulty.EASY -> {
                when (random.nextInt(3)) {
                    0 -> {
                        val a = random.nextInt(12, 60)
                        val b = random.nextInt(11, 50)
                        MindChallenge.NumericInput(
                            id = "math_easy_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "$a + $b = ?",
                            expectedAnswer = a + b,
                        )
                    }

                    1 -> {
                        val b = random.nextInt(11, 45)
                        val ans = random.nextInt(5, 45)
                        val a = b + ans
                        MindChallenge.NumericInput(
                            id = "math_easy_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "$a − $b = ?",
                            expectedAnswer = ans,
                        )
                    }

                    else -> {
                        val a = random.nextInt(3, 10)
                        val b = random.nextInt(3, 10)
                        MindChallenge.NumericInput(
                            id = "math_easy_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "$a × $b = ?",
                            expectedAnswer = a * b,
                        )
                    }
                }
            }

            ChallengeDifficulty.MEDIUM -> {
                when (random.nextInt(3)) {
                    0 -> {
                        val a = random.nextInt(12, 30)
                        val b = random.nextInt(4, 10)
                        MindChallenge.NumericInput(
                            id = "math_med_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "$a × $b = ?",
                            expectedAnswer = a * b,
                        )
                    }

                    1 -> {
                        val divisor = random.nextInt(4, 13)
                        val quotient = random.nextInt(6, 20)
                        val dividend = divisor * quotient
                        MindChallenge.NumericInput(
                            id = "math_med_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "$dividend ÷ $divisor = ?",
                            expectedAnswer = quotient,
                        )
                    }

                    else -> {
                        val a = random.nextInt(4, 12)
                        val b = random.nextInt(3, 10)
                        val c = random.nextInt(7, 29)
                        if (random.nextBoolean()) {
                            MindChallenge.NumericInput(
                                id = "math_med_$uid",
                                category = ChallengeCategory.MATH,
                                difficulty = difficulty,
                                prompt = "$c + $a × $b = ?",
                                expectedAnswer = c + a * b,
                            )
                        } else {
                            val total = a * b + random.nextInt(4, 25)
                            MindChallenge.NumericInput(
                                id = "math_med_$uid",
                                category = ChallengeCategory.MATH,
                                difficulty = difficulty,
                                prompt = "$total − $a × $b = ?",
                                expectedAnswer = total - a * b,
                            )
                        }
                    }
                }
            }

            ChallengeDifficulty.HARD -> {
                when (random.nextInt(4)) {
                    0 -> {
                        val a = random.nextInt(13, 30)
                        val b = random.nextInt(12, 25)
                        MindChallenge.NumericInput(
                            id = "math_hard_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "$a × $b = ?",
                            expectedAnswer = a * b,
                        )
                    }

                    1 -> {
                        val n = random.nextInt(11, 20)
                        val offset = random.nextInt(5, 36)
                        MindChallenge.NumericInput(
                            id = "math_hard_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "${n}² − $offset = ?",
                            expectedAnswer = n * n - offset,
                        )
                    }

                    2 -> {
                        val a = random.nextInt(6, 19)
                        val b = random.nextInt(5, 18)
                        val c = random.nextInt(3, 9)
                        val product = (a + b) * c
                        val d = random.nextInt(4, minOf(41, product + 1))
                        MindChallenge.NumericInput(
                            id = "math_hard_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "($a + $b) × $c − $d = ?",
                            expectedAnswer = product - d,
                        )
                    }

                    else -> {
                        val a = random.nextInt(3, 10)
                        val x = random.nextInt(4, 19)
                        val b = random.nextInt(5, 36)
                        val rhs = a * x + b
                        MindChallenge.NumericInput(
                            id = "math_hard_$uid",
                            category = ChallengeCategory.MATH,
                            difficulty = difficulty,
                            prompt = "${a}x + $b = $rhs",
                            helperHint = "Solve for x",
                            expectedAnswer = x,
                        )
                    }
                }
            }
        }
    }

    private fun generateSequence(
        difficulty: ChallengeDifficulty,
        random: Random,
    ): MindChallenge.NumericInput {
        val uid = random.nextInt(1_000_000)
        return when (difficulty) {
            ChallengeDifficulty.EASY -> {
                val (terms, next) = if (random.nextBoolean()) {
                    val start = random.nextInt(2, 26)
                    val step = random.nextInt(2, 13)
                    List(4) { i -> start + i * step } to (start + 4 * step)
                } else {
                    val step = random.nextInt(2, 9)
                    val nextVal = random.nextInt(1, 20)
                    val start = nextVal + 4 * step
                    List(4) { i -> start - i * step } to nextVal
                }
                MindChallenge.NumericInput(
                    id = "seq_easy_$uid",
                    category = ChallengeCategory.SEQUENCE,
                    difficulty = difficulty,
                    prompt = "${terms.joinToString(", ")}, ?",
                    helperHint = "Next number in sequence",
                    expectedAnswer = next,
                )
            }

            ChallengeDifficulty.MEDIUM -> {
                val (terms, next) = when (random.nextInt(3)) {
                    0 -> {
                        var current = random.nextInt(2, 16)
                        var delta = random.nextInt(1, 5)
                        val seq = mutableListOf(current)
                        repeat(4) {
                            current += delta
                            seq += current
                            delta += 1
                        }
                        seq.take(4) to seq[4]
                    }

                    1 -> {
                        val start = random.nextInt(2, 10)
                        List(4) { i -> start shl i } to (start shl 4)
                    }

                    else -> {
                        val up = random.nextInt(5, 15)
                        val down = random.nextInt(1, up)
                        var current = random.nextInt(5, 21)
                        val seq = mutableListOf(current)
                        repeat(5) { stepIdx ->
                            current += if (stepIdx % 2 == 0) up else -down
                            seq += current
                        }
                        seq.take(5) to seq[5]
                    }
                }
                MindChallenge.NumericInput(
                    id = "seq_med_$uid",
                    category = ChallengeCategory.SEQUENCE,
                    difficulty = difficulty,
                    prompt = "${terms.joinToString(", ")}, ?",
                    helperHint = "Next number in sequence",
                    expectedAnswer = next,
                )
            }

            ChallengeDifficulty.HARD -> {
                val (terms, next) = when (random.nextInt(3)) {
                    0 -> {
                        val a = random.nextInt(2, 10)
                        val b = random.nextInt(3, 12)
                        val t2 = a + b
                        val t3 = b + t2
                        val t4 = t2 + t3
                        val nextVal = t3 + t4
                        listOf(a, b, t2, t3, t4) to nextVal
                    }

                    1 -> {
                        val base = random.nextInt(1, 6)
                        val offset = random.nextInt(1, 13)
                        List(4) { i -> (base + i) * (base + i) + offset } to
                            ((base + 4) * (base + 4) + offset)
                    }

                    else -> {
                        var current = random.nextInt(2, 7)
                        val k = random.nextInt(1, 6)
                        val seq = mutableListOf(current)
                        repeat(4) {
                            current = current * 2 + k
                            seq += current
                        }
                        seq.take(4) to seq[4]
                    }
                }
                MindChallenge.NumericInput(
                    id = "seq_hard_$uid",
                    category = ChallengeCategory.SEQUENCE,
                    difficulty = difficulty,
                    prompt = "${terms.joinToString(", ")}, ?",
                    helperHint = "Next number in sequence",
                    expectedAnswer = next,
                )
            }
        }
    }
}

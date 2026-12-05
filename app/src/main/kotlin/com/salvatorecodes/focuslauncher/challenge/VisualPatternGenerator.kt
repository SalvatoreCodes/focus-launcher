package com.salvatorecodes.focuslauncher.challenge

import kotlin.random.Random

object VisualPatternGenerator {

    private val BASIC_SHAPES = listOf(
        PatternShape.CIRCLE,
        PatternShape.SQUARE,
        PatternShape.TRIANGLE,
        PatternShape.DIAMOND,
    )

    private val LATIN_BASES = listOf(
        intArrayOf(0, 1, 2, 1, 2, 0, 2, 0, 1),
        intArrayOf(0, 1, 2, 2, 0, 1, 1, 2, 0),
    )

    fun generate(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default,
    ): MindChallenge.VisualMatrix {
        val fullGrid = when (difficulty) {
            ChallengeDifficulty.EASY -> buildEasyGrid(random)
            ChallengeDifficulty.MEDIUM -> buildMediumGrid(random)
            ChallengeDifficulty.HARD -> buildHardGrid(random)
        }

        val answer = fullGrid[8]
        val distractors = buildDistractors(answer, fullGrid, random)
        val rawOptions = (listOf(answer) + distractors).shuffled(random)
        val correctIndex = rawOptions.indexOf(answer)

        val cells: List<MatrixTile?> = List(9) { idx ->
            if (idx == 8) null else fullGrid[idx]
        }

        return MindChallenge.VisualMatrix(
            id = "vispat_${difficulty.name.lowercase()}_${random.nextInt(1_000_000)}",
            category = ChallengeCategory.VISUAL_PATTERN,
            difficulty = difficulty,
            prompt = "Which tile completes the pattern?",
            cells = cells,
            options = rawOptions,
            correctIndex = correctIndex,
        )
    }

    private fun buildEasyGrid(random: Random): List<MatrixTile> {
        return when (random.nextInt(3)) {
            0 -> {
                // Each row keeps a constant shape while count increases 1 -> 2 -> 3 across columns
                val shapes = BASIC_SHAPES.shuffled(random).take(3)
                val fill = if (random.nextBoolean()) PatternFill.SOLID else PatternFill.OUTLINE
                List(9) { idx ->
                    val r = idx / 3
                    val c = idx % 3
                    MatrixTile.Geometric(
                        shape = shapes[r],
                        fill = fill,
                        count = c + 1,
                    )
                }
            }

            1 -> {
                // Single-attribute Latin square of shapes
                val shapes = BASIC_SHAPES.shuffled(random).take(3)
                val shapeIdx = randomLatinIndices(random)
                val fill = if (random.nextBoolean()) PatternFill.SOLID else PatternFill.OUTLINE
                List(9) { idx ->
                    MatrixTile.Geometric(
                        shape = shapes[shapeIdx[idx]],
                        fill = fill,
                        count = 1,
                    )
                }
            }

            else -> {
                // Directional pointer rotating 90 deg clockwise across columns
                val rowOffsets = listOf(0, 1, 2, 3).shuffled(random).take(3)
                val fill = if (random.nextBoolean()) PatternFill.SOLID else PatternFill.OUTLINE
                List(9) { idx ->
                    val r = idx / 3
                    val c = idx % 3
                    MatrixTile.Geometric(
                        shape = PatternShape.POINTER,
                        fill = fill,
                        count = 1,
                        rotationQuarterTurns = (rowOffsets[r] + c) % 4,
                    )
                }
            }
        }
    }

    private fun buildMediumGrid(random: Random): List<MatrixTile> {
        return when (random.nextInt(3)) {
            0 -> {
                // Dual Latin square: shape and fill each appear once per row & column
                val shapes = BASIC_SHAPES.shuffled(random).take(3)
                val fills = PatternFill.entries.shuffled(random)
                val shapeIdx = randomLatinIndices(random)
                val fillIdx = randomLatinIndices(random)
                List(9) { idx ->
                    MatrixTile.Geometric(
                        shape = shapes[shapeIdx[idx]],
                        fill = fills[fillIdx[idx]],
                        count = 1,
                    )
                }
            }

            1 -> {
                // 3x3 DotGrid Row Union (col2 = col0 OR col1)
                val grid = MutableList<MatrixTile>(9) { MatrixTile.DotGrid(0) }
                for (r in 0 until 3) {
                    var c0: Int
                    var c1: Int
                    var c2: Int
                    do {
                        c0 = randomDotMask(minBits = 1, maxBits = 4, random = random)
                        c1 = randomDotMask(minBits = 1, maxBits = 4, random = random)
                        c2 = c0 or c1
                    } while (c0 == c1 || c2 == c0 || c2 == c1 || c2.countOneBits() > 7)
                    grid[r * 3] = MatrixTile.DotGrid(c0)
                    grid[r * 3 + 1] = MatrixTile.DotGrid(c1)
                    grid[r * 3 + 2] = MatrixTile.DotGrid(c2)
                }
                grid
            }

            else -> {
                // Shape Latin square + count progression 1 -> 2 -> 3 across columns (or rows)
                val shapes = BASIC_SHAPES.shuffled(random).take(3)
                val shapeIdx = randomLatinIndices(random)
                val fill = PatternFill.entries[random.nextInt(PatternFill.entries.size)]
                val byRow = random.nextBoolean()
                List(9) { idx ->
                    val r = idx / 3
                    val c = idx % 3
                    MatrixTile.Geometric(
                        shape = shapes[shapeIdx[idx]],
                        fill = fill,
                        count = (if (byRow) r else c) + 1,
                    )
                }
            }
        }
    }

    private fun buildHardGrid(random: Random): List<MatrixTile> {
        return when (random.nextInt(2)) {
            0 -> {
                // 3-attribute Latin square: shape, fill, and count (1, 2, 3) all appear once per row & column
                val shapes = BASIC_SHAPES.shuffled(random).take(3)
                val fills = PatternFill.entries.shuffled(random)
                val counts = listOf(1, 2, 3).shuffled(random)
                val shapeIdx = randomLatinIndices(random)
                val fillIdx = randomLatinIndices(random)
                val countIdx = randomLatinIndices(random)
                List(9) { idx ->
                    MatrixTile.Geometric(
                        shape = shapes[shapeIdx[idx]],
                        fill = fills[fillIdx[idx]],
                        count = counts[countIdx[idx]],
                    )
                }
            }

            else -> {
                // 3x3 DotGrid Row XOR (col2 = col0 XOR col1, with overlap so dots cancel!)
                val grid = MutableList<MatrixTile>(9) { MatrixTile.DotGrid(0) }
                for (r in 0 until 3) {
                    var c0: Int
                    var c1: Int
                    var c2: Int
                    do {
                        c0 = randomDotMask(minBits = 2, maxBits = 5, random = random)
                        c1 = randomDotMask(minBits = 2, maxBits = 5, random = random)
                        c2 = c0 xor c1
                    } while (c0 == c1 || c2 == 0 || (c0 and c1) == 0)
                    grid[r * 3] = MatrixTile.DotGrid(c0)
                    grid[r * 3 + 1] = MatrixTile.DotGrid(c1)
                    grid[r * 3 + 2] = MatrixTile.DotGrid(c2)
                }
                grid
            }
        }
    }

    private fun buildDistractors(
        answer: MatrixTile,
        grid: List<MatrixTile>,
        random: Random,
    ): List<MatrixTile> {
        val result = linkedSetOf<MatrixTile>()
        val existingShapes = grid.filterIsInstance<MatrixTile.Geometric>().map { it.shape }.toSet()
        val existingFills = grid.filterIsInstance<MatrixTile.Geometric>().map { it.fill }.toSet()
        val existingCounts = grid.filterIsInstance<MatrixTile.Geometric>().map { it.count }.toSet()

        when (answer) {
            is MatrixTile.Geometric -> {
                val shapePool = (existingShapes + BASIC_SHAPES).toList()
                val fillPool = (existingFills + PatternFill.entries).toList()
                val countPool = (existingCounts + listOf(1, 2, 3)).toList()

                if (answer.shape == PatternShape.POINTER) {
                    for (turn in 0 until 4) {
                        val candidate = answer.copy(rotationQuarterTurns = turn)
                        if (candidate != answer) result += candidate
                    }
                } else {
                    var attempts = 0
                    while (result.size < 3 && attempts < 80) {
                        attempts++
                        val candidate = when (attempts % 3) {
                            0 -> answer.copy(shape = shapePool[random.nextInt(shapePool.size)])
                            1 -> answer.copy(fill = fillPool[random.nextInt(fillPool.size)])
                            else -> answer.copy(count = countPool[random.nextInt(countPool.size)])
                        }
                        if (candidate != answer) {
                            result += candidate
                        }
                    }
                    // Guaranteed fallback in case counts were all 1 and fills restricted
                    for (s in shapePool) {
                        for (f in fillPool) {
                            if (result.size >= 3) break
                            val candidate = answer.copy(shape = s, fill = f)
                            if (candidate != answer) result += candidate
                        }
                    }
                }
            }

            is MatrixTile.DotGrid -> {
                var attempts = 0
                while (result.size < 3 && attempts < 100) {
                    attempts++
                    val flipBit1 = 1 shl random.nextInt(9)
                    val mutated = if (random.nextBoolean()) {
                        answer.mask xor flipBit1
                    } else {
                        val flipBit2 = 1 shl random.nextInt(9)
                        answer.mask xor (flipBit1 or flipBit2)
                    }
                    if (mutated != 0 && mutated != answer.mask) {
                        result += MatrixTile.DotGrid(mutated)
                    }
                }
                var bit = 0
                while (result.size < 3 && bit < 9) {
                    val candidateMask = answer.mask xor (1 shl bit)
                    if (candidateMask != 0 && candidateMask != answer.mask) {
                        result += MatrixTile.DotGrid(candidateMask)
                    }
                    bit++
                }
            }
        }

        return result.take(3)
    }

    private fun randomLatinIndices(random: Random): IntArray {
        val base = LATIN_BASES[random.nextInt(LATIN_BASES.size)]
        val perm = listOf(0, 1, 2).shuffled(random)
        val rowPerm = listOf(0, 1, 2).shuffled(random)
        val colPerm = listOf(0, 1, 2).shuffled(random)
        val out = IntArray(9)
        for (r in 0 until 3) {
            for (c in 0 until 3) {
                out[r * 3 + c] = perm[base[rowPerm[r] * 3 + colPerm[c]]]
            }
        }
        return out
    }

    private fun randomDotMask(minBits: Int, maxBits: Int, random: Random): Int {
        val targetBits = random.nextInt(minBits, maxBits + 1)
        val chosen = (0 until 9).shuffled(random).take(targetBits)
        var mask = 0
        for (bit in chosen) {
            mask = mask or (1 shl bit)
        }
        return mask
    }
}

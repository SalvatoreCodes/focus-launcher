package com.salvatorecodes.focuslauncher.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.MatrixTile
import com.salvatorecodes.focuslauncher.challenge.MindChallenge
import com.salvatorecodes.focuslauncher.challenge.PatternFill
import com.salvatorecodes.focuslauncher.challenge.PatternShape
import com.salvatorecodes.focuslauncher.ui.ChallengeSession
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MindChallengeScreen(
    session: ChallengeSession,
    onSubmitNumeric: (String) -> Unit,
    onSubmitText: (String) -> Unit,
    onSubmitChoice: (Int) -> Unit,
    onSubmitSudoku: (List<Int>) -> Unit,
    onSubmitVisualMatrix: (Int) -> Unit,
    onSubmitGridMemory: (Set<Int>) -> Unit,
    onSubmitDigitMemory: (String) -> Unit,
    onNextPractice: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    val challenge = session.challenge

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 48.dp)
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = if (session.isPracticeSolved) "Done" else "Cancel",
                    color = colors.secondary,
                    fontSize = (15f * scale).sp,
                )
            }

            Text(
                text = "${challenge.category.label.uppercase()} · ${challenge.difficulty.label.uppercase()}",
                color = colors.muted,
                fontSize = (11f * scale).sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
            )
        }

        HorizontalDivider(color = colors.divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
        ) {
            val contextText = if (session.isPractice) {
                "Practice exercise"
            } else {
                "Before opening ${session.targetAppLabel.orEmpty()}"
            }
            Text(
                text = contextText,
                color = colors.muted,
                fontSize = (13f * scale).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                session.isPracticeSolved -> {
                    PracticeSolvedBody(
                        onNextPractice = onNextPractice,
                        onDone = onDismiss,
                    )
                }

                challenge is MindChallenge.NumericInput -> {
                    NumericChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSubmit = onSubmitNumeric,
                    )
                }

                challenge is MindChallenge.TextInput -> {
                    TextInputChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSubmit = onSubmitText,
                    )
                }

                challenge is MindChallenge.MultipleChoice -> {
                    MultipleChoiceChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSelectOption = onSubmitChoice,
                    )
                }

                challenge is MindChallenge.Sudoku -> {
                    SudokuChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSubmit = onSubmitSudoku,
                    )
                }

                challenge is MindChallenge.VisualMatrix -> {
                    VisualMatrixChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSelectOption = onSubmitVisualMatrix,
                    )
                }

                challenge is MindChallenge.GridMemory -> {
                    GridMemoryChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSubmit = onSubmitGridMemory,
                    )
                }

                challenge is MindChallenge.DigitMemory -> {
                    DigitMemoryChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSubmit = onSubmitDigitMemory,
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeSolvedBody(
    onNextPractice: () -> Unit,
    onDone: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Text(
        text = "Correct",
        color = colors.primary,
        fontSize = (30f * scale).sp,
        fontWeight = FontWeight.Light,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Your mind exercise is ready for timed apps.",
        color = colors.secondary,
        fontSize = (15f * scale).sp,
    )

    Spacer(modifier = Modifier.height(28.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(colors.primary)
            .clickable(onClick = onNextPractice),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Another exercise",
            color = colors.onPrimary,
            fontSize = (15f * scale).sp,
            fontWeight = FontWeight.Medium,
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(colors.surface)
            .border(width = 1.dp, color = colors.divider)
            .clickable(onClick = onDone),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Done",
            color = colors.primary,
            fontSize = (15f * scale).sp,
        )
    }
}

@Composable
private fun NumericChallengeBody(
    challenge: MindChallenge.NumericInput,
    feedbackMessage: String?,
    onSubmit: (String) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    var answer by remember(challenge.id) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(challenge.id) {
        focusRequester.requestFocus()
    }

    val promptSize = if (challenge.category == ChallengeCategory.MATH) 32f else 26f
    Text(
        text = challenge.prompt,
        color = colors.primary,
        fontSize = (promptSize * scale).sp,
        lineHeight = ((promptSize + 8f) * scale).sp,
        fontWeight = FontWeight.Light,
        style = TextStyle(fontFeatureSettings = "tnum"),
    )

    if (challenge.helperHint != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = challenge.helperHint,
            color = colors.muted,
            fontSize = (13f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(colors.surface)
            .border(width = 1.dp, color = colors.divider)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (answer.isEmpty()) {
            Text(
                text = "Type your answer",
                color = colors.muted,
                fontSize = (18f * scale).sp,
            )
        }
        BasicTextField(
            value = answer,
            onValueChange = { raw ->
                answer = raw.filter { it.isDigit() }
            },
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            textStyle = TextStyle(
                color = colors.primary,
                fontSize = (20f * scale).sp,
                fontFeatureSettings = "tnum",
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (answer.isNotBlank()) {
                        onSubmit(answer)
                    }
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )
    }

    FeedbackAndCheckButton(
        feedbackMessage = feedbackMessage,
        canSubmit = answer.isNotBlank(),
        onClick = { onSubmit(answer) },
    )
}

@Composable
private fun TextInputChallengeBody(
    challenge: MindChallenge.TextInput,
    feedbackMessage: String?,
    onSubmit: (String) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    var answer by remember(challenge.id) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(challenge.id) {
        focusRequester.requestFocus()
    }

    Text(
        text = challenge.prompt,
        color = colors.primary,
        fontSize = (24f * scale).sp,
        lineHeight = (32f * scale).sp,
        fontWeight = FontWeight.Light,
    )

    if (challenge.helperHint != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = challenge.helperHint,
            color = colors.muted,
            fontSize = (14f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(colors.surface)
            .border(width = 1.dp, color = colors.divider)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (answer.isEmpty()) {
            Text(
                text = "Type the word",
                color = colors.muted,
                fontSize = (18f * scale).sp,
            )
        }
        BasicTextField(
            value = answer,
            onValueChange = { raw ->
                answer = raw.filter { it.isLetter() }.uppercase()
            },
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            textStyle = TextStyle(
                color = colors.primary,
                fontSize = (20f * scale).sp,
                letterSpacing = 1.5.sp,
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (answer.isNotBlank()) {
                        onSubmit(answer)
                    }
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )
    }

    FeedbackAndCheckButton(
        feedbackMessage = feedbackMessage,
        canSubmit = answer.isNotBlank(),
        onClick = { onSubmit(answer) },
    )
}

@Composable
private fun MultipleChoiceChallengeBody(
    challenge: MindChallenge.MultipleChoice,
    feedbackMessage: String?,
    onSelectOption: (Int) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    if (challenge.passage != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(colors.divider),
            )
            Text(
                text = challenge.passage,
                color = colors.primary,
                fontSize = (16f * scale).sp,
                lineHeight = (24f * scale).sp,
                modifier = Modifier.padding(start = 14.dp, top = 2.dp, bottom = 2.dp),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    Text(
        text = challenge.prompt,
        color = colors.primary,
        fontSize = (18f * scale).sp,
        lineHeight = (25f * scale).sp,
        fontWeight = FontWeight.Medium,
    )

    if (feedbackMessage != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = feedbackMessage,
            color = colors.secondary,
            fontSize = (14f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    val optionLetters = listOf("A", "B", "C", "D")
    challenge.options.forEachIndexed { index, optionText ->
        val prefix = optionLetters.getOrElse(index) { "${index + 1}" }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .heightIn(min = 52.dp)
                .background(colors.surface)
                .border(width = 1.dp, color = colors.divider)
                .clickable { onSelectOption(index) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$prefix.",
                color = colors.muted,
                fontSize = (14f * scale).sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(end = 12.dp),
            )
            Text(
                text = optionText,
                color = colors.primary,
                fontSize = (15f * scale).sp,
                lineHeight = (21f * scale).sp,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SudokuChallengeBody(
    challenge: MindChallenge.Sudoku,
    feedbackMessage: String?,
    onSubmit: (List<Int>) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    var board by remember(challenge.id) { mutableStateOf(challenge.givenGrid) }
    var selectedCell by remember(challenge.id) {
        mutableIntStateOf(challenge.givenGrid.indexOfFirst { it == 0 })
    }

    Text(
        text = challenge.prompt,
        color = colors.primary,
        fontSize = (17f * scale).sp,
        lineHeight = (23f * scale).sp,
        fontWeight = FontWeight.Medium,
    )

    Spacer(modifier = Modifier.height(18.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 336.dp)
            .aspectRatio(1f)
            .border(width = 2.dp, color = colors.primary),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0 until challenge.gridSize) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    for (c in 0 until challenge.gridSize) {
                        val idx = r * challenge.gridSize + c
                        val isGiven = challenge.givenGrid[idx] != 0
                        val value = board[idx]
                        val isSelected = selectedCell == idx

                        val rightBorder = if (c < challenge.gridSize - 1 && (c + 1) % challenge.boxCols == 0) 2.dp else 1.dp
                        val bottomBorder = if (r < challenge.gridSize - 1 && (r + 1) % challenge.boxRows == 0) 2.dp else 1.dp

                        val cellBg = when {
                            isSelected -> colors.primary
                            isGiven -> colors.surface
                            else -> colors.background
                        }
                        val cellTextColor = when {
                            isSelected -> colors.onPrimary
                            isGiven -> colors.muted
                            else -> colors.primary
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(cellBg)
                                .then(
                                    if (!isGiven) {
                                        Modifier.clickable { selectedCell = idx }
                                    } else {
                                        Modifier
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Inner hairline/box dividers drawn inside cell edges cleanly
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val dividerPx = 1.dp.toPx()
                                val boxPx = 2.dp.toPx()
                                if (c < challenge.gridSize - 1) {
                                    val w = if ((c + 1) % challenge.boxCols == 0) boxPx else dividerPx
                                    val lineColor = if ((c + 1) % challenge.boxCols == 0) colors.primary else colors.divider
                                    drawLine(
                                        color = lineColor,
                                        start = Offset(size.width - w / 2f, 0f),
                                        end = Offset(size.width - w / 2f, size.height),
                                        strokeWidth = w,
                                    )
                                }
                                if (r < challenge.gridSize - 1) {
                                    val w = if ((r + 1) % challenge.boxRows == 0) boxPx else dividerPx
                                    val lineColor = if ((r + 1) % challenge.boxRows == 0) colors.primary else colors.divider
                                    drawLine(
                                        color = lineColor,
                                        start = Offset(0f, size.height - w / 2f),
                                        end = Offset(size.width, size.height - w / 2f),
                                        strokeWidth = w,
                                    )
                                }
                            }
                            if (value != 0) {
                                Text(
                                    text = value.toString(),
                                    color = cellTextColor,
                                    fontSize = ((if (challenge.gridSize <= 4) 22f else 18f) * scale).sp,
                                    fontWeight = if (isGiven) FontWeight.Normal else FontWeight.Medium,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Digit keypad (1..N) + Clear
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (digit in 1..challenge.gridSize) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .background(colors.surface)
                    .border(width = 1.dp, color = colors.divider)
                    .clickable(enabled = selectedCell in board.indices && challenge.givenGrid[selectedCell] == 0) {
                        val updated = board.toMutableList()
                        updated[selectedCell] = digit
                        board = updated
                        val nextEmpty = findNextEmptyIndex(
                            board = updated,
                            givenGrid = challenge.givenGrid,
                            fromIndex = selectedCell,
                        )
                        if (nextEmpty >= 0) {
                            selectedCell = nextEmpty
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = digit.toString(),
                    color = colors.primary,
                    fontSize = (18f * scale).sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1.2f)
                .heightIn(min = 48.dp)
                .background(colors.surface)
                .border(width = 1.dp, color = colors.divider)
                .clickable(enabled = selectedCell in board.indices && challenge.givenGrid[selectedCell] == 0) {
                    val updated = board.toMutableList()
                    updated[selectedCell] = 0
                    board = updated
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "×",
                color = colors.secondary,
                fontSize = (18f * scale).sp,
            )
        }
    }

    FeedbackAndCheckButton(
        feedbackMessage = feedbackMessage,
        canSubmit = board.none { it == 0 },
        onClick = { onSubmit(board) },
    )
}

private fun findNextEmptyIndex(
    board: List<Int>,
    givenGrid: List<Int>,
    fromIndex: Int,
): Int {
    val n = board.size
    for (offset in 1..n) {
        val idx = (fromIndex + offset) % n
        if (givenGrid[idx] == 0 && board[idx] == 0) return idx
    }
    return -1
}

@Composable
private fun VisualMatrixChallengeBody(
    challenge: MindChallenge.VisualMatrix,
    feedbackMessage: String?,
    onSelectOption: (Int) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Text(
        text = challenge.prompt,
        color = colors.primary,
        fontSize = (18f * scale).sp,
        lineHeight = (24f * scale).sp,
        fontWeight = FontWeight.Medium,
    )

    Spacer(modifier = Modifier.height(16.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 264.dp)
            .aspectRatio(1f)
            .border(width = 1.dp, color = colors.divider),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    for (c in 0 until 3) {
                        val tile = challenge.cells[r * 3 + c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (tile == null) colors.surface else colors.background)
                                .border(width = 0.5.dp, color = colors.divider),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (tile == null) {
                                Text(
                                    text = "?",
                                    color = colors.primary,
                                    fontSize = (24f * scale).sp,
                                    fontWeight = FontWeight.Light,
                                )
                            } else {
                                MatrixTileCanvas(
                                    tile = tile,
                                    foreground = colors.primary,
                                    background = colors.background,
                                    muted = colors.divider,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (feedbackMessage != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = feedbackMessage,
            color = colors.secondary,
            fontSize = (14f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    val optionLetters = listOf("A", "B", "C", "D")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (col in 0 until 2) {
                    val optionIdx = row * 2 + col
                    val optionTile = challenge.options[optionIdx]
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .background(colors.surface)
                            .border(width = 1.dp, color = colors.divider)
                            .clickable { onSelectOption(optionIdx) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${optionLetters[optionIdx]}.",
                            color = colors.muted,
                            fontSize = (14f * scale).sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        MatrixTileCanvas(
                            tile = optionTile,
                            foreground = colors.primary,
                            background = colors.surface,
                            muted = colors.divider,
                            modifier = Modifier
                                .size(56.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixTileCanvas(
    tile: MatrixTile,
    foreground: Color,
    background: Color,
    muted: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        when (tile) {
            is MatrixTile.DotGrid -> {
                val cellW = size.width / 3f
                val cellH = size.height / 3f
                val radius = minOf(cellW, cellH) * 0.28f
                val stroke = Stroke(width = 1.5.dp.toPx())
                for (bit in 0 until 9) {
                    val r = bit / 3
                    val c = bit % 3
                    val cx = cellW * (c + 0.5f)
                    val cy = cellH * (r + 0.5f)
                    val active = (tile.mask and (1 shl bit)) != 0
                    if (active) {
                        drawCircle(
                            color = foreground,
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Fill,
                        )
                    } else {
                        drawCircle(
                            color = muted,
                            radius = radius * 0.72f,
                            center = Offset(cx, cy),
                            style = stroke,
                        )
                    }
                }
            }

            is MatrixTile.Geometric -> {
                val count = tile.count.coerceIn(1, 3)
                val centers = when (count) {
                    1 -> listOf(Offset(size.width / 2f, size.height / 2f))
                    2 -> listOf(
                        Offset(size.width * 0.31f, size.height * 0.5f),
                        Offset(size.width * 0.69f, size.height * 0.5f),
                    )
                    else -> listOf(
                        Offset(size.width * 0.5f, size.height * 0.29f),
                        Offset(size.width * 0.29f, size.height * 0.69f),
                        Offset(size.width * 0.71f, size.height * 0.69f),
                    )
                }
                val baseRadius = when (count) {
                    1 -> minOf(size.width, size.height) * 0.34f
                    2 -> minOf(size.width, size.height) * 0.20f
                    else -> minOf(size.width, size.height) * 0.17f
                }
                val strokePx = 2.dp.toPx()

                for (center in centers) {
                    rotate(
                        degrees = tile.rotationQuarterTurns * 90f,
                        pivot = center,
                    ) {
                        drawGeometricShape(
                            shape = tile.shape,
                            fill = tile.fill,
                            center = center,
                            radius = baseRadius,
                            foreground = foreground,
                            background = background,
                            strokePx = strokePx,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGeometricShape(
    shape: PatternShape,
    fill: PatternFill,
    center: Offset,
    radius: Float,
    foreground: Color,
    background: Color,
    strokePx: Float,
) {
    val drawOuter: (Boolean) -> Unit = { isFill ->
        val style = if (isFill) Fill else Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val color = if (isFill) foreground else foreground
        when (shape) {
            PatternShape.CIRCLE -> drawCircle(color = color, radius = radius, center = center, style = style)
            PatternShape.SQUARE -> {
                val side = radius * 1.72f
                drawRect(
                    color = color,
                    topLeft = Offset(center.x - side / 2f, center.y - side / 2f),
                    size = Size(side, side),
                    style = style,
                )
            }
            PatternShape.TRIANGLE -> {
                val path = Path().apply {
                    for (i in 0 until 3) {
                        val angleRad = Math.toRadians(-90.0 + i * 120.0)
                        val px = center.x + (radius * 1.12f * cos(angleRad)).toFloat()
                        val py = center.y + (radius * 1.12f * sin(angleRad)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path = path, color = color, style = style)
            }
            PatternShape.DIAMOND -> {
                val path = Path().apply {
                    moveTo(center.x, center.y - radius * 1.05f)
                    lineTo(center.x + radius * 1.05f, center.y)
                    lineTo(center.x, center.y + radius * 1.05f)
                    lineTo(center.x - radius * 1.05f, center.y)
                    close()
                }
                drawPath(path = path, color = color, style = style)
            }
            PatternShape.POINTER -> {
                // Up-pointing arrow/chevron; rotationQuarterTurns rotates it 0/90/180/270 deg
                val path = Path().apply {
                    moveTo(center.x, center.y - radius * 1.05f)
                    lineTo(center.x + radius * 0.85f, center.y + radius * 0.85f)
                    lineTo(center.x, center.y + radius * 0.35f)
                    lineTo(center.x - radius * 0.85f, center.y + radius * 0.85f)
                    close()
                }
                drawPath(path = path, color = color, style = style)
            }
        }
    }

    when (fill) {
        PatternFill.OUTLINE -> drawOuter(false)
        PatternFill.SOLID -> drawOuter(true)
        PatternFill.DOUBLE -> {
            drawOuter(false)
            val innerScale = 0.45f
            when (shape) {
                PatternShape.CIRCLE -> drawCircle(color = foreground, radius = radius * innerScale, center = center, style = Fill)
                PatternShape.SQUARE -> {
                    val innerSide = radius * 1.72f * innerScale
                    drawRect(
                        color = foreground,
                        topLeft = Offset(center.x - innerSide / 2f, center.y - innerSide / 2f),
                        size = Size(innerSide, innerSide),
                        style = Fill,
                    )
                }
                else -> {
                    drawCircle(color = foreground, radius = radius * 0.32f, center = center, style = Fill)
                }
            }
            // Keep background parameter referenced cleanly
            if (background.alpha < 0f) Unit
        }
    }
}

@Composable
private fun GridMemoryChallengeBody(
    challenge: MindChallenge.GridMemory,
    feedbackMessage: String?,
    onSubmit: (Set<Int>) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    var isPreviewPhase by remember(challenge.id) { mutableStateOf(true) }
    var progress by remember(challenge.id) { mutableFloatStateOf(1f) }
    var selectedCells by remember(challenge.id) { mutableStateOf(emptySet<Int>()) }

    LaunchedEffect(challenge.id, isPreviewPhase) {
        if (!isPreviewPhase) return@LaunchedEffect
        val stepMs = 50L
        var elapsed = 0L
        while (elapsed < challenge.previewMillis && isPreviewPhase) {
            progress = 1f - (elapsed.toFloat() / challenge.previewMillis.toFloat())
            delay(stepMs)
            elapsed += stepMs
        }
        isPreviewPhase = false
    }

    Text(
        text = if (isPreviewPhase) challenge.prompt else "Tap the ${challenge.targetCells.size} squares you saw",
        color = colors.primary,
        fontSize = (18f * scale).sp,
        lineHeight = (24f * scale).sp,
        fontWeight = FontWeight.Medium,
    )

    Spacer(modifier = Modifier.height(14.dp))

    if (isPreviewPhase) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(colors.divider),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(colors.primary),
            )
        }
    } else {
        Text(
            text = "${selectedCells.size} / ${challenge.targetCells.size} selected",
            color = colors.muted,
            fontSize = (13f * scale).sp,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 280.dp)
            .aspectRatio(1f),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (r in 0 until challenge.gridSize) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (c in 0 until challenge.gridSize) {
                        val idx = r * challenge.gridSize + c
                        val isLit = if (isPreviewPhase) {
                            idx in challenge.targetCells
                        } else {
                            idx in selectedCells
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (isLit) colors.primary else colors.surface)
                                .border(
                                    width = 1.dp,
                                    color = if (isLit) colors.primary else colors.divider,
                                )
                                .then(
                                    if (!isPreviewPhase) {
                                        Modifier.clickable {
                                            selectedCells = if (idx in selectedCells) {
                                                selectedCells - idx
                                            } else {
                                                selectedCells + idx
                                            }
                                        }
                                    } else {
                                        Modifier
                                    },
                                ),
                        )
                    }
                }
            }
        }
    }

    if (feedbackMessage != null && !isPreviewPhase) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = feedbackMessage,
            color = colors.secondary,
            fontSize = (14f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(22.dp))

    if (isPreviewPhase) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(colors.surface)
                .border(width = 1.dp, color = colors.divider)
                .clickable { isPreviewPhase = false },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "I'm ready",
                color = colors.primary,
                fontSize = (15f * scale).sp,
            )
        }
    } else {
        val canSubmit = selectedCells.size == challenge.targetCells.size
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(if (canSubmit) colors.primary else colors.surface)
                .border(
                    width = 1.dp,
                    color = if (canSubmit) colors.primary else colors.divider,
                )
                .clickable(enabled = canSubmit) { onSubmit(selectedCells) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Check",
                color = if (canSubmit) colors.onPrimary else colors.muted,
                fontSize = (15f * scale).sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun DigitMemoryChallengeBody(
    challenge: MindChallenge.DigitMemory,
    feedbackMessage: String?,
    onSubmit: (String) -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    var isPreviewPhase by remember(challenge.id) { mutableStateOf(true) }
    var progress by remember(challenge.id) { mutableFloatStateOf(1f) }
    var answer by remember(challenge.id) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(challenge.id, isPreviewPhase) {
        if (isPreviewPhase) {
            val stepMs = 50L
            var elapsed = 0L
            while (elapsed < challenge.previewMillis && isPreviewPhase) {
                progress = 1f - (elapsed.toFloat() / challenge.previewMillis.toFloat())
                delay(stepMs)
                elapsed += stepMs
            }
            isPreviewPhase = false
        } else {
            focusRequester.requestFocus()
        }
    }

    Text(
        text = if (isPreviewPhase) {
            challenge.prompt
        } else if (challenge.reverseOrder) {
            "Enter the digits in REVERSE order"
        } else {
            "Enter the digits in order"
        },
        color = colors.primary,
        fontSize = (18f * scale).sp,
        lineHeight = (24f * scale).sp,
        fontWeight = FontWeight.Medium,
    )

    Spacer(modifier = Modifier.height(16.dp))

    if (isPreviewPhase) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(colors.divider),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(colors.primary),
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = challenge.digitsToShow.toCharArray().joinToString("  "),
            color = colors.primary,
            fontSize = (34f * scale).sp,
            fontWeight = FontWeight.Light,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )

        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(colors.surface)
                .border(width = 1.dp, color = colors.divider)
                .clickable { isPreviewPhase = false },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "I'm ready",
                color = colors.primary,
                fontSize = (15f * scale).sp,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .background(colors.surface)
                .border(width = 1.dp, color = colors.divider)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (answer.isEmpty()) {
                Text(
                    text = "${challenge.expectedAnswer.length} digits",
                    color = colors.muted,
                    fontSize = (18f * scale).sp,
                )
            }
            BasicTextField(
                value = answer,
                onValueChange = { raw ->
                    answer = raw.filter { it.isDigit() }
                },
                singleLine = true,
                cursorBrush = SolidColor(colors.primary),
                textStyle = TextStyle(
                    color = colors.primary,
                    fontSize = (22f * scale).sp,
                    letterSpacing = 2.sp,
                    fontFeatureSettings = "tnum",
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (answer.length == challenge.expectedAnswer.length) {
                            onSubmit(answer)
                        }
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
        }

        FeedbackAndCheckButton(
            feedbackMessage = feedbackMessage,
            canSubmit = answer.length == challenge.expectedAnswer.length,
            onClick = { onSubmit(answer) },
        )
    }
}

@Composable
private fun FeedbackAndCheckButton(
    feedbackMessage: String?,
    canSubmit: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    if (feedbackMessage != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = feedbackMessage,
            color = colors.secondary,
            fontSize = (14f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(if (canSubmit) colors.primary else colors.surface)
            .border(
                width = 1.dp,
                color = if (canSubmit) colors.primary else colors.divider,
            )
            .clickable(enabled = canSubmit, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Check",
            color = if (canSubmit) colors.onPrimary else colors.muted,
            fontSize = (15f * scale).sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

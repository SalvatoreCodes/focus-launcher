package com.salvatorecodes.focuslauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.challenge.ChallengeCategory
import com.salvatorecodes.focuslauncher.challenge.MindChallenge
import com.salvatorecodes.focuslauncher.ui.ChallengeSession
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale

@Composable
fun MindChallengeScreen(
    session: ChallengeSession,
    onSubmitNumeric: (String) -> Unit,
    onSubmitChoice: (Int) -> Unit,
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

            Spacer(modifier = Modifier.height(18.dp))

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

                challenge is MindChallenge.MultipleChoice -> {
                    MultipleChoiceChallengeBody(
                        challenge = challenge,
                        feedbackMessage = session.feedbackMessage,
                        onSelectOption = onSubmitChoice,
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

    if (feedbackMessage != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = feedbackMessage,
            color = colors.secondary,
            fontSize = (14f * scale).sp,
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    val canSubmit = answer.isNotBlank()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(if (canSubmit) colors.primary else colors.surface)
            .border(
                width = 1.dp,
                color = if (canSubmit) colors.primary else colors.divider,
            )
            .clickable(enabled = canSubmit) { onSubmit(answer) },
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

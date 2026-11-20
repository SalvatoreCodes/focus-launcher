package com.salvatorecodes.focuslauncher.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onOpenDrawer: () -> Unit,
    onOpenGoogle: () -> Unit,
    onOpenNoteApp: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    val context = LocalContext.current
    val thresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
    val backgroundInteraction = remember { MutableInteractionSource() }

    val dateObject = remember(state.currentTimeMillis) { Date(state.currentTimeMillis) }
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeText = remember(state.currentTimeMillis, is24Hour) {
        val pattern = if (is24Hour) "HH:mm" else "h:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(dateObject)
    }
    val amPmText = remember(state.currentTimeMillis, is24Hour) {
        if (is24Hour) null else SimpleDateFormat("a", Locale.getDefault()).format(dateObject)
    }
    val dateLine = remember(state.currentTimeMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObject)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                var dragX = 0f
                var dragY = 0f
                var triggered = false
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                        triggered = false
                    },
                    onDrag = { _, dragAmount ->
                        if (triggered) return@detectDragGestures
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                        when {
                            // Down to up -> open Google
                            dragY < -thresholdPx && abs(dragY) > abs(dragX) * 1.2f -> {
                                triggered = true
                                onOpenGoogle()
                            }

                            // Right to left -> open All apps
                            dragX < -thresholdPx && abs(dragX) > abs(dragY) * 1.2f -> {
                                triggered = true
                                onOpenDrawer()
                            }

                            // Left to right -> open note-taking app (or prompt to pick)
                            dragX > thresholdPx && abs(dragX) > abs(dragY) * 1.2f -> {
                                triggered = true
                                onOpenNoteApp()
                            }
                        }
                    },
                )
            }
            .combinedClickable(
                interactionSource = backgroundInteraction,
                indication = null,
                onClick = {},
                onLongClick = onOpenSettings,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 24.dp),
        ) {
            Spacer(modifier = Modifier.weight(0.28f))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .clickable(onClick = onOpenClock)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = timeText,
                        color = colors.primary,
                        fontSize = (64f * scale).sp,
                        fontWeight = FontWeight.Light,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    if (amPmText != null) {
                        Text(
                            text = amPmText,
                            color = colors.secondary,
                            fontSize = (18f * scale).sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(start = 8.dp, bottom = 12.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onOpenCalendar),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = dateLine,
                        color = colors.secondary,
                        fontSize = (17f * scale).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.72f))

            // Bottom Corners: Flashlight (left) & Camera (right)
            Box(modifier = Modifier.fillMaxWidth()) {
                val isFlashOn = state.flashlightState.isOn
                val isFlashAvailable = state.flashlightState.isAvailable

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isFlashOn) colors.primary else Color.Transparent)
                        .clickable(
                            enabled = isFlashAvailable,
                            role = Role.Button,
                            onClick = onToggleFlashlight,
                        )
                        .semantics {
                            contentDescription = if (isFlashOn) {
                                "Turn off flashlight"
                            } else {
                                "Turn on flashlight"
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    FlashlightGlyph(
                        isOn = isFlashOn,
                        tint = when {
                            isFlashOn -> colors.onPrimary
                            isFlashAvailable -> colors.primary
                            else -> colors.muted
                        },
                        modifier = Modifier.size(24.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = onOpenCamera,
                        )
                        .semantics { contentDescription = "Open camera" },
                    contentAlignment = Alignment.Center,
                ) {
                    CameraGlyph(
                        tint = colors.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashlightGlyph(
    isOn: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = w * 0.08f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // Subtle upward light rays when torch is active
        if (isOn) {
            drawLine(
                color = tint,
                start = Offset(w * 0.50f, h * 0.06f),
                end = Offset(w * 0.50f, h * 0.16f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.28f, h * 0.11f),
                end = Offset(w * 0.34f, h * 0.19f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.72f, h * 0.11f),
                end = Offset(w * 0.66f, h * 0.19f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }

        // Minimalist vertical torch silhouette (head -> taper -> handle)
        val torchPath = Path().apply {
            moveTo(w * 0.31f, h * 0.25f)
            lineTo(w * 0.69f, h * 0.25f)
            lineTo(w * 0.69f, h * 0.37f)
            lineTo(w * 0.59f, h * 0.49f)
            lineTo(w * 0.59f, h * 0.89f)
            lineTo(w * 0.41f, h * 0.89f)
            lineTo(w * 0.41f, h * 0.49f)
            lineTo(w * 0.31f, h * 0.37f)
            close()
        }
        drawPath(path = torchPath, color = tint, style = stroke)

        // Power switch dot on handle
        drawCircle(
            color = tint,
            radius = w * 0.045f,
            center = Offset(w * 0.50f, h * 0.64f),
        )
    }
}

@Composable
private fun CameraGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = w * 0.08f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // Camera body with top viewfinder shoulder
        val bodyPath = Path().apply {
            moveTo(w * 0.12f, h * 0.36f)
            lineTo(w * 0.30f, h * 0.36f)
            lineTo(w * 0.37f, h * 0.23f)
            lineTo(w * 0.63f, h * 0.23f)
            lineTo(w * 0.70f, h * 0.36f)
            lineTo(w * 0.88f, h * 0.36f)
            lineTo(w * 0.88f, h * 0.81f)
            lineTo(w * 0.12f, h * 0.81f)
            close()
        }
        drawPath(path = bodyPath, color = tint, style = stroke)

        // Center lens ring
        drawCircle(
            color = tint,
            radius = w * 0.16f,
            center = Offset(w * 0.50f, h * 0.58f),
            style = stroke,
        )

        // Top-right shutter/indicator dot
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.72f, h * 0.43f),
            size = Size(w * 0.06f, w * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
    }
}

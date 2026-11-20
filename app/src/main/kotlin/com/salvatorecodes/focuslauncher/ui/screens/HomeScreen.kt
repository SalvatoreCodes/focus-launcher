package com.salvatorecodes.focuslauncher.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.ProfileType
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
    onOpenSettings: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppMenu: (AppEntry) -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenDialer: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenDigitalWellbeing: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onDismissDefaultHomePrompt: () -> Unit,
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
    val dateLine = remember(state.currentTimeMillis, state.settings.showBattery, state.batteryPercent) {
        val dateStr = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObject)
        if (state.settings.showBattery && state.batteryPercent != null) {
            "$dateStr  ·  ${state.batteryPercent}%"
        } else {
            dateStr
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(state.settings.enableSideSwipes) {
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
                            dragY < -thresholdPx && abs(dragY) > abs(dragX) * 1.2f -> {
                                triggered = true
                                onOpenDrawer()
                            }

                            state.settings.enableSideSwipes &&
                                dragX < -thresholdPx &&
                                abs(dragX) > abs(dragY) * 1.2f -> {
                                triggered = true
                                onOpenCamera()
                            }

                            state.settings.enableSideSwipes &&
                                dragX > thresholdPx &&
                                abs(dragX) > abs(dragY) * 1.2f -> {
                                triggered = true
                                onOpenDialer()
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
                .padding(horizontal = 28.dp, vertical = 20.dp),
        ) {
            if (!state.isDefaultHome && !state.defaultHomePromptDismissed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onRequestDefaultHome),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "Set Focus as default launcher →",
                            color = colors.secondary,
                            fontSize = (13f * scale).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onDismissDefaultHomePrompt)
                            .semantics { contentDescription = "Dismiss default launcher prompt" },
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = "×",
                            color = colors.muted,
                            fontSize = (18f * scale).sp,
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Clock, Date, and Subtle Usage Line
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
                        fontSize = (54f * scale).sp,
                        fontWeight = FontWeight.Light,
                        maxLines = 1,
                        style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                    )
                    if (amPmText != null) {
                        Text(
                            text = amPmText,
                            color = colors.secondary,
                            fontSize = (16f * scale).sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(start = 8.dp, bottom = 10.dp),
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
                        fontSize = (15f * scale).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (state.settings.showUsageStats) {
                    val hasPermission = state.usageSummary.hasPermission
                    val usageLabel = if (hasPermission) {
                        state.usageSummary.formatSummary()
                    } else {
                        "Enable screen time · Usage access"
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(
                                onClick = if (hasPermission) onOpenDigitalWellbeing else onOpenUsageAccess,
                            ),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = usageLabel,
                            color = if (hasPermission) colors.secondary else colors.muted,
                            fontSize = (13f * scale).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }

            // Pinned Essentials (or restrained empty guidance)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            ) {
                if (state.pinnedEntries.isEmpty()) {
                    Text(
                        text = "Long-press any app in All apps to pin it here",
                        color = colors.muted,
                        fontSize = (15f * scale).sp,
                    )
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onOpenDrawer),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "Open all apps →",
                            color = colors.secondary,
                            fontSize = (16f * scale).sp,
                        )
                    }
                } else {
                    for (entry in state.pinnedEntries) {
                        PinnedAppRow(
                            entry = entry,
                            onClick = { onLaunchApp(entry) },
                            onLongClick = { onOpenAppMenu(entry) },
                        )
                    }
                }
            }

            // Bottom Minimal Utility Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                if (state.settings.showBottomActions) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onOpenDialer),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "Phone",
                            color = colors.secondary,
                            fontSize = (14f * scale).sp,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onOpenDrawer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "All apps",
                        color = colors.primary,
                        fontSize = (14f * scale).sp,
                        fontWeight = FontWeight.Medium,
                    )
                }

                if (state.settings.showBottomActions) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onOpenCamera),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = "Camera",
                            color = colors.secondary,
                            fontSize = (14f * scale).sp,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedAppRow(
    entry: AppEntry,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    val suffix = buildString {
        when (entry.profileType) {
            ProfileType.WORK -> append("  [Work]")
            ProfileType.CLONE -> append("  [Clone]")
            ProfileType.PERSONAL,
            ProfileType.PRIVATE,
            -> Unit
        }
        if (entry.isSuspended) {
            append("  (Paused)")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = entry.label,
            color = if (entry.isSuspended) colors.muted else colors.primary,
            fontSize = (22f * scale).sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                color = colors.muted,
                fontSize = (12f * scale).sp,
                maxLines = 1,
            )
        }
    }
}

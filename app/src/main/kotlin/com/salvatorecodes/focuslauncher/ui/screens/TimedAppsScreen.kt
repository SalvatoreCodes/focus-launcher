package com.salvatorecodes.focuslauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.data.AppSearchFilter
import com.salvatorecodes.focuslauncher.data.SearchableItem
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale

@Composable
fun TimedAppsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onToggleTimedApp: (AppEntry) -> Unit,
    onClearAll: () -> Unit,
    onOpenAppGuardSettings: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    var query by remember { mutableStateOf("") }

    val apps = state.appsState.regularApps
    val timedSet = state.settings.timedApps

    val (enabledApps, otherApps) = remember(apps, timedSet) {
        val enabled = apps.filter { it.key in timedSet }
        val others = apps.filter { it.key !in timedSet }
        enabled to others
    }

    val searchMatches = remember(apps, query) {
        if (query.isBlank()) {
            emptyList()
        } else {
            AppSearchFilter.filterAndRank(
                items = apps.map { SearchableItem(it, it.label) },
                rawQuery = query,
            )
        }
    }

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
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 48.dp)
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = "Back to settings" },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "←",
                    color = colors.primary,
                    fontSize = (20f * scale).sp,
                )
            }
            Text(
                text = "App timers",
                color = colors.primary,
                fontSize = (20f * scale).sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            if (timedSet.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onClearAll)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = "Clear",
                        color = colors.secondary,
                        fontSize = (14f * scale).sp,
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps",
                        color = colors.muted,
                        fontSize = (16f * scale).sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(colors.primary),
                    textStyle = TextStyle(
                        color = colors.primary,
                        fontSize = (16f * scale).sp,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .clickable { query = "" }
                        .semantics { contentDescription = "Clear search" },
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = "×",
                        color = colors.secondary,
                        fontSize = (18f * scale).sp,
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider)

        if (!state.isAppGuardEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .clickable(onClick = onOpenAppGuardSettings)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "Enable 'Focus App Guard' in Accessibility to block Recents bypass →",
                    color = colors.secondary,
                    fontSize = (13f * scale).sp,
                )
            }
            HorizontalDivider(color = colors.divider)
        }

        if (!state.canDrawOverlays) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .clickable(onClick = onOpenOverlaySettings)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "Enable 'Display over other apps' to auto-close apps when time ends →",
                    color = colors.secondary,
                    fontSize = (13f * scale).sp,
                )
            }
            HorizontalDivider(color = colors.divider)
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            if (query.isNotBlank()) {
                if (searchMatches.isEmpty()) {
                    item(key = "empty_search") {
                        Text(
                            text = "No matching apps",
                            color = colors.muted,
                            fontSize = (14f * scale).sp,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                        )
                    }
                } else {
                    items(
                        items = searchMatches,
                        key = { "s_${it.key.serialize()}" },
                    ) { entry ->
                        TimedAppRow(
                            entry = entry,
                            enabled = entry.key in timedSet,
                            onToggle = { onToggleTimedApp(entry) },
                        )
                    }
                }
            } else {
                if (enabledApps.isNotEmpty()) {
                    item(key = "hdr_enabled") {
                        TimedSectionHeader("Enabled (${enabledApps.size})")
                    }
                    items(
                        items = enabledApps,
                        key = { "e_${it.key.serialize()}" },
                    ) { entry ->
                        TimedAppRow(
                            entry = entry,
                            enabled = true,
                            onToggle = { onToggleTimedApp(entry) },
                        )
                    }
                }

                item(key = "hdr_all") {
                    TimedSectionHeader("All apps")
                }
                items(
                    items = otherApps,
                    key = { "a_${it.key.serialize()}" },
                ) { entry ->
                    TimedAppRow(
                        entry = entry,
                        enabled = false,
                        onToggle = { onToggleTimedApp(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TimedSectionHeader(title: String) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Text(
        text = title.uppercase(),
        color = colors.muted,
        fontSize = (11f * scale).sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 6.dp),
    )
}

@Composable
private fun TimedAppRow(
    entry: AppEntry,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    val profileSuffix = when (entry.profileType) {
        ProfileType.WORK -> "  [Work]"
        ProfileType.CLONE -> "  [Clone]"
        ProfileType.PERSONAL,
        ProfileType.PRIVATE,
        -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onToggle)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = entry.label,
                color = colors.primary,
                fontSize = (17f * scale).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (profileSuffix.isNotEmpty()) {
                Text(
                    text = profileSuffix,
                    color = colors.muted,
                    fontSize = (12f * scale).sp,
                    maxLines = 1,
                )
            }
        }

        Switch(
            checked = enabled,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = colors.secondary,
                uncheckedTrackColor = colors.surface,
                uncheckedBorderColor = colors.divider,
            ),
        )
    }
}

package com.salvatorecodes.focuslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.AppShortcutEntry
import com.salvatorecodes.focuslauncher.model.MAX_PINNED_APPS
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    entry: AppEntry,
    pinnedKeys: List<AppKey>,
    shortcuts: List<AppShortcutEntry>,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onLaunchShortcut: (AppShortcutEntry) -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val pinIndex = pinnedKeys.indexOf(entry.key)
    val isPinned = pinIndex >= 0
    val canPinMore = pinnedKeys.size < MAX_PINNED_APPS
    val isPinAllowed = entry.profileType != ProfileType.PRIVATE

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.primary,
        scrimColor = Color(0x99000000),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 32.dp, height = 3.dp)
                    .background(colors.divider),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Text(
                    text = entry.label,
                    color = colors.primary,
                    fontSize = (20f * scale).sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                val profileLabel = when (entry.profileType) {
                    ProfileType.PERSONAL -> null
                    ProfileType.WORK -> "Work"
                    ProfileType.CLONE -> "Clone"
                    ProfileType.PRIVATE -> "Private"
                }
                val subtitle = if (profileLabel != null) {
                    "${entry.key.packageName} · $profileLabel"
                } else {
                    entry.key.packageName
                }
                Text(
                    text = subtitle,
                    color = colors.muted,
                    fontSize = (12f * scale).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            HorizontalDivider(color = colors.divider)

            if (isPinAllowed) {
                when {
                    isPinned -> {
                        SheetActionRow(
                            label = "Unpin from home",
                            enabled = true,
                            onClick = {
                                onTogglePin()
                                onDismiss()
                            },
                        )
                        if (pinIndex > 0) {
                            SheetActionRow(
                                label = "Move up",
                                enabled = true,
                                onClick = {
                                    onMoveUp()
                                    onDismiss()
                                },
                            )
                        }
                        if (pinIndex < pinnedKeys.lastIndex) {
                            SheetActionRow(
                                label = "Move down",
                                enabled = true,
                                onClick = {
                                    onMoveDown()
                                    onDismiss()
                                },
                            )
                        }
                    }

                    canPinMore -> {
                        SheetActionRow(
                            label = "Pin to home",
                            enabled = true,
                            onClick = {
                                onTogglePin()
                                onDismiss()
                            },
                        )
                    }

                    else -> {
                        SheetActionRow(
                            label = "Home full ($MAX_PINNED_APPS/$MAX_PINNED_APPS)",
                            enabled = false,
                            onClick = {},
                        )
                    }
                }
            }

            if (shortcuts.isNotEmpty()) {
                HorizontalDivider(color = colors.divider)
                Text(
                    text = "SHORTCUTS",
                    color = colors.muted,
                    fontSize = (11f * scale).sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
                )
                for (shortcut in shortcuts) {
                    SheetActionRow(
                        label = shortcut.shortLabel,
                        enabled = true,
                        onClick = { onLaunchShortcut(shortcut) },
                    )
                }
            }

            HorizontalDivider(color = colors.divider)

            SheetActionRow(
                label = "App info",
                enabled = true,
                onClick = onOpenAppInfo,
            )

            if (!entry.isSystemApp) {
                SheetActionRow(
                    label = "Uninstall",
                    enabled = true,
                    onClick = onUninstall,
                )
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            color = if (enabled) colors.primary else colors.muted,
            fontSize = (17f * scale).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

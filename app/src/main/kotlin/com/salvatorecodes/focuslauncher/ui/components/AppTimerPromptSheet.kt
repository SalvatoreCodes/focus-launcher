package com.salvatorecodes.focuslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.salvatorecodes.focuslauncher.timer.APP_TIMER_PRESET_MINUTES
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTimerPromptSheet(
    appLabel: String,
    canDrawOverlays: Boolean,
    activeTimerRemainingText: String?,
    onSelectMinutes: (Int) -> Unit,
    onContinueActive: () -> Unit,
    onGrantOverlayPermission: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text(
                text = appLabel,
                color = colors.primary,
                fontSize = (20f * scale).sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "How long do you want to spend here?",
                color = colors.secondary,
                fontSize = (14f * scale).sp,
            )

            if (!canDrawOverlays) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .background(colors.surfaceElevated)
                        .border(width = 1.dp, color = colors.divider)
                        .clickable(onClick = onGrantOverlayPermission)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "Auto-close requires 'Display over other apps' · Grant →",
                        color = colors.secondary,
                        fontSize = (13f * scale).sp,
                    )
                }
            }

            if (activeTimerRemainingText != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .background(colors.primary)
                        .clickable(onClick = onContinueActive)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Continue ($activeTimerRemainingText)",
                        color = colors.onPrimary,
                        fontSize = (15f * scale).sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (minutes in APP_TIMER_PRESET_MINUTES) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .background(colors.surfaceElevated)
                            .border(width = 1.dp, color = colors.divider)
                            .clickable { onSelectMinutes(minutes) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$minutes min",
                            color = colors.primary,
                            fontSize = (15f * scale).sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Cancel",
                    color = colors.secondary,
                    fontSize = (14f * scale).sp,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

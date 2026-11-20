package com.salvatorecodes.focuslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.data.AppSearchFilter
import com.salvatorecodes.focuslauncher.data.NoteAppSuggestions
import com.salvatorecodes.focuslauncher.data.NoteCandidate
import com.salvatorecodes.focuslauncher.data.SearchableItem
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.AppKey
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteAppPickerSheet(
    apps: List<AppEntry>,
    selectedKey: AppKey?,
    onSelect: (AppEntry) -> Unit,
    onClear: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val (suggested, remaining) = remember(apps) {
        NoteAppSuggestions.partitionNoteCandidates(
            apps.map { NoteCandidate(item = it, label = it.label, packageName = it.key.packageName) },
        )
    }

    val hasAffineInstalled = remember(apps) {
        apps.any { NoteAppSuggestions.isAffine(it.label, it.key.packageName) }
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
                .imePadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Choose note-taking app",
                        color = colors.primary,
                        fontSize = (19f * scale).sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Opens when you slide left to right on Home",
                        color = colors.muted,
                        fontSize = (13f * scale).sp,
                    )
                }

                if (selectedKey != null && onClear != null) {
                    Box(
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .clickable {
                                onClear()
                                onDismiss()
                            },
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = "Clear",
                            color = colors.secondary,
                            fontSize = (13f * scale).sp,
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
                            fontSize = (15f * scale).sp,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(colors.primary),
                        textStyle = TextStyle(
                            color = colors.primary,
                            fontSize = (15f * scale).sp,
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

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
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
                            key = { "search_${it.key.serialize()}" },
                        ) { entry ->
                            PickerAppRow(
                                entry = entry,
                                badge = badgeFor(entry, selectedKey),
                                onClick = { onSelect(entry) },
                            )
                        }
                    }
                } else {
                    if (!hasAffineInstalled) {
                        item(key = "affine_hint") {
                            Text(
                                text = "AFFiNE not installed — pick any app below",
                                color = colors.muted,
                                fontSize = (12f * scale).sp,
                                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
                            )
                        }
                    }

                    if (suggested.isNotEmpty()) {
                        item(key = "hdr_suggested") {
                            PickerSectionHeader("Suggested")
                        }
                        items(
                            items = suggested,
                            key = { "sug_${it.key.serialize()}" },
                        ) { entry ->
                            PickerAppRow(
                                entry = entry,
                                badge = badgeFor(entry, selectedKey),
                                onClick = { onSelect(entry) },
                            )
                        }
                    }

                    if (remaining.isNotEmpty()) {
                        item(key = "hdr_all") {
                            PickerSectionHeader("All apps")
                        }
                        items(
                            items = remaining,
                            key = { "rem_${it.key.serialize()}" },
                        ) { entry ->
                            PickerAppRow(
                                entry = entry,
                                badge = badgeFor(entry, selectedKey),
                                onClick = { onSelect(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun badgeFor(entry: AppEntry, selectedKey: AppKey?): String? = when {
    entry.key == selectedKey -> "Selected"
    NoteAppSuggestions.isAffine(entry.label, entry.key.packageName) -> "Preferred"
    else -> null
}

@Composable
private fun PickerSectionHeader(title: String) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current

    Text(
        text = title.uppercase(),
        color = colors.muted,
        fontSize = (11f * scale).sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun PickerAppRow(
    entry: AppEntry,
    badge: String?,
    onClick: () -> Unit,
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
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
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

        if (badge != null) {
            Text(
                text = badge,
                color = colors.secondary,
                fontSize = (12f * scale).sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

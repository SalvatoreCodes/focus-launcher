package com.salvatorecodes.focuslauncher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salvatorecodes.focuslauncher.data.AppSearchFilter
import com.salvatorecodes.focuslauncher.model.AppEntry
import com.salvatorecodes.focuslauncher.model.ProfileType
import com.salvatorecodes.focuslauncher.ui.LauncherUiState
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusColors
import com.salvatorecodes.focuslauncher.ui.theme.LocalFocusTextScale
import kotlinx.coroutines.launch

private val RAIL_LETTERS: List<Char> = ('A'..'Z').toList() + '#'

private sealed interface DrawerItem {
    data class Header(val letter: Char) : DrawerItem
    data class App(val entry: AppEntry) : DrawerItem
}

@Composable
fun AppDrawerScreen(
    state: LauncherUiState,
    onQueryChange: (String) -> Unit,
    onLaunchTopMatch: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppMenu: (AppEntry) -> Unit,
    onToggleWorkProfile: () -> Unit,
    onTogglePrivateSpace: () -> Unit,
    onBackHome: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = LocalFocusColors.current
    val scale = LocalFocusTextScale.current
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    val isSearching = state.searchQuery.isNotBlank()

    LaunchedEffect(state.settings.autoOpenKeyboard) {
        if (state.settings.autoOpenKeyboard) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            keyboardController?.hide()
            focusManager.clearFocus()
        }
    }

    val (drawerItems, sectionIndices) = remember(state.filteredRegularApps, isSearching) {
        if (isSearching) {
            state.filteredRegularApps.map { DrawerItem.App(it) } to emptyMap<Char, Int>()
        } else {
            val items = mutableListOf<DrawerItem>()
            val indices = LinkedHashMap<Char, Int>()
            var lastLetter: Char? = null
            for (app in state.filteredRegularApps) {
                val letter = AppSearchFilter.indexLetterFor(app.label)
                if (letter != lastLetter) {
                    indices.putIfAbsent(letter, items.size)
                    items += DrawerItem.Header(letter)
                    lastLetter = letter
                }
                items += DrawerItem.App(app)
            }
            items to indices
        }
    }

    val showPrivateContainer = state.appsState.privateProfileHandle != null &&
        (state.settings.showPrivateSpace ||
            state.searchQuery.trim().equals("private space", ignoreCase = true))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Minimal Search Header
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
                    .clickable(onClick = {
                        keyboardController?.hide()
                        onBackHome()
                    })
                    .semantics { contentDescription = "Back to home" },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "←",
                    color = colors.primary,
                    fontSize = (20f * scale).sp,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (state.searchQuery.isEmpty()) {
                    Text(
                        text = "Search apps",
                        color = colors.muted,
                        fontSize = (17f * scale).sp,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(colors.primary),
                    textStyle = TextStyle(
                        color = colors.primary,
                        fontSize = (17f * scale).sp,
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Go,
                        capitalization = KeyboardCapitalization.None,
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = { onLaunchTopMatch() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }

            if (isSearching) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .clickable { onQueryChange("") }
                        .semantics { contentDescription = "Clear search" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "×",
                        color = colors.secondary,
                        fontSize = (20f * scale).sp,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .clickable {
                            keyboardController?.hide()
                            onOpenSettings()
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = "Settings",
                        color = colors.secondary,
                        fontSize = (14f * scale).sp,
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider)

        if (state.appsState.workProfileHandle != null && !isSearching) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val isPaused = state.appsState.isWorkProfilePaused
                Text(
                    text = if (isPaused) "Work profile · Paused" else "Work profile · Active",
                    color = colors.secondary,
                    fontSize = (13f * scale).sp,
                )
                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onToggleWorkProfile),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = if (isPaused) "Resume" else "Pause",
                        color = colors.primary,
                        fontSize = (13f * scale).sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            HorizontalDivider(color = colors.divider)
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val showEmptySearch = isSearching &&
                drawerItems.isEmpty() &&
                (!showPrivateContainer || state.filteredPrivateApps.isEmpty())

            if (showEmptySearch) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No matching apps",
                        color = colors.muted,
                        fontSize = (15f * scale).sp,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = if (!isSearching && sectionIndices.isNotEmpty()) 40.dp else 24.dp,
                        top = 8.dp,
                        bottom = 28.dp,
                    ),
                ) {
                    items(
                        items = drawerItems,
                        key = { item ->
                            when (item) {
                                is DrawerItem.Header -> "hdr_${item.letter}"
                                is DrawerItem.App -> "app_${item.entry.key.serialize()}"
                            }
                        },
                    ) { item ->
                        when (item) {
                            is DrawerItem.Header -> {
                                Text(
                                    text = item.letter.toString(),
                                    color = colors.muted,
                                    fontSize = (12f * scale).sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
                                )
                            }

                            is DrawerItem.App -> {
                                DrawerAppRow(
                                    entry = item.entry,
                                    onClick = {
                                        keyboardController?.hide()
                                        onLaunchApp(item.entry)
                                    },
                                    onLongClick = {
                                        keyboardController?.hide()
                                        onOpenAppMenu(item.entry)
                                    },
                                )
                            }
                        }
                    }

                    if (showPrivateContainer) {
                        item(key = "private_space_divider") {
                            HorizontalDivider(
                                color = colors.divider,
                                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
                            )
                        }

                        item(key = "private_space_header") {
                            val isLocked = state.appsState.isPrivateSpaceLocked
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (isLocked) "Private · Locked" else "Private · Unlocked",
                                    color = colors.secondary,
                                    fontSize = (13f * scale).sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 48.dp)
                                        .heightIn(min = 48.dp)
                                        .clickable(onClick = onTogglePrivateSpace),
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    Text(
                                        text = if (isLocked) "Unlock" else "Lock",
                                        color = colors.primary,
                                        fontSize = (13f * scale).sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }

                        if (state.appsState.isPrivateSpaceLocked) {
                            item(key = "private_space_locked_hint") {
                                Text(
                                    text = "Hidden while locked",
                                    color = colors.muted,
                                    fontSize = (14f * scale).sp,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        } else if (state.filteredPrivateApps.isEmpty()) {
                            item(key = "private_space_empty") {
                                Text(
                                    text = if (isSearching) "No matching private apps" else "No private apps",
                                    color = colors.muted,
                                    fontSize = (14f * scale).sp,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        } else {
                            items(
                                items = state.filteredPrivateApps,
                                key = { entry -> "priv_${entry.key.serialize()}" },
                            ) { entry ->
                                DrawerAppRow(
                                    entry = entry,
                                    onClick = {
                                        keyboardController?.hide()
                                        onLaunchApp(entry)
                                    },
                                    onLongClick = {
                                        keyboardController?.hide()
                                        onOpenAppMenu(entry)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (!isSearching && sectionIndices.isNotEmpty()) {
                AlphabetFastScrollRail(
                    sectionIndices = sectionIndices,
                    onJumpToIndex = { index ->
                        keyboardController?.hide()
                        coroutineScope.launch {
                            listState.scrollToItem(index)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp, top = 8.dp, bottom = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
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
            fontSize = (18f * scale).sp,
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

@Composable
private fun AlphabetFastScrollRail(
    sectionIndices: Map<Char, Int>,
    onJumpToIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFocusColors.current

    fun jumpForY(y: Float, heightPx: Float) {
        if (heightPx <= 0f) return
        val fraction = (y / heightPx).coerceIn(0f, 0.9999f)
        val letterIdx = (fraction * RAIL_LETTERS.size).toInt().coerceIn(0, RAIL_LETTERS.lastIndex)
        val direct = sectionIndices[RAIL_LETTERS[letterIdx]]
        if (direct != null) {
            onJumpToIndex(direct)
            return
        }
        for (offset in 1..RAIL_LETTERS.size) {
            val down = RAIL_LETTERS.getOrNull(letterIdx + offset)?.let { sectionIndices[it] }
            if (down != null) {
                onJumpToIndex(down)
                return
            }
            val up = RAIL_LETTERS.getOrNull(letterIdx - offset)?.let { sectionIndices[it] }
            if (up != null) {
                onJumpToIndex(up)
                return
            }
        }
    }

    Column(
        modifier = modifier
            .width(28.dp)
            .fillMaxHeight()
            .pointerInput(sectionIndices) {
                detectTapGestures { offset ->
                    jumpForY(offset.y, size.height.toFloat())
                }
            }
            .pointerInput(sectionIndices) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    jumpForY(change.position.y, size.height.toFloat())
                }
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (letter in RAIL_LETTERS) {
            val isPresent = letter in sectionIndices
            Text(
                text = letter.toString(),
                color = if (isPresent) colors.secondary else colors.muted.copy(alpha = 0.4f),
                fontSize = 10.sp,
                fontWeight = if (isPresent) FontWeight.Medium else FontWeight.Normal,
            )
        }
    }
}

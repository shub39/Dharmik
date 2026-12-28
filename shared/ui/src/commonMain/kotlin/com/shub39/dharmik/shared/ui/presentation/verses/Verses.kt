/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.dharmik.shared.ui.presentation.verses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.core.domain.GitaVerse
import com.shub39.dharmik.shared.ui.navigation.LocalBackButtonVisibility
import com.shub39.dharmik.shared.ui.presentation.components.LazierDefaults
import com.shub39.dharmik.shared.ui.presentation.components.PageFill
import com.shub39.dharmik.shared.ui.presentation.components.pageTopBarScrim
import com.shub39.dharmik.shared.ui.presentation.components.transparentTopAppBarColors
import com.shub39.dharmik.shared.ui.presentation.verses.components.VersePage
import com.shub39.dharmik.shared.ui.util.copyToClipboard
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.add_collection
import dharmik.shared.ui.generated.resources.add_to_collection
import dharmik.shared.ui.generated.resources.arrow_back
import dharmik.shared.ui.generated.resources.arrow_forward
import dharmik.shared.ui.generated.resources.bhagvad_gita
import dharmik.shared.ui.generated.resources.chapter_template
import dharmik.shared.ui.generated.resources.more
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun Verses(
    modifier: Modifier = Modifier,
    state: VersesState,
    action: (VersesAction) -> Unit,
    onBack: () -> Unit,
    onAddToCollection: (GitaVerse) -> Unit,
) =
    PageFill(modifier = modifier.background(colorScheme.background)) {
        val verses = state.currentVerses

        if (verses.isEmpty()) return@PageFill

        val clipboardManager = LocalClipboard.current
        val coroutineScope = rememberCoroutineScope()

        var menuExpanded by remember { mutableStateOf(false) }
        val playback = state.playback

        // The page is observed instead of read, so paging does not recompose the reader.
        LaunchedEffect(state.pagerState) {
            snapshotFlow { state.pagerState.currentPage }
                .collect { page -> action(VersesAction.ChangeVerse(page, coroutineScope)) }
        }

        // Playback drives the pager: when a queued verse starts playing, page to it.
        LaunchedEffect(playback.currentTrack, playback.isPlaying) {
            val playing = playback.currentTrack?.takeIf { it.chapter == verses.first().chapter }
            if (playback.isPlaying && playing != null) {
                state.pagerState.animateScrollToPage(playing.verse.toInt() - 1)
            }
        }

        Scaffold(
            modifier = Modifier.widthIn(max = 700.dp),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text =
                                if (!state.saveBookMarks) {
                                    stringResource(Res.string.bhagvad_gita)
                                } else {
                                    stringResource(
                                        Res.string.chapter_template,
                                        verses.first().chapter,
                                    )
                                }
                        )
                    },
                    modifier = Modifier.pageTopBarScrim(),
                    colors = transparentTopAppBarColors(),
                    navigationIcon = {
                        if (LocalBackButtonVisibility.current) {
                            FilledTonalIconButton(
                                onClick = {
                                    action(VersesAction.Pause)
                                    onBack()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.arrow_back),
                                    contentDescription = "Go Back",
                                )
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    painter = painterResource(Res.drawable.more),
                                    contentDescription = "More options",
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(text = stringResource(Res.string.add_to_collection))
                                    },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.add_collection),
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        verses.getOrNull(state.pagerState.currentPage)?.let { verse
                                            ->
                                            onAddToCollection(verse)
                                        }
                                    },
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                BottomAppBar(
                    modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                ) {
                    VersePageBar(
                        pagerState = state.pagerState,
                        count = verses.size,
                        coroutineScope = coroutineScope,
                    ) { page ->
                        action(VersesAction.ChangeVerse(page, coroutineScope))
                    }
                }
            },
        ) { padding ->
            HorizontalPager(
                state = state.pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { index -> verses[index].key },
                contentPadding =
                    PaddingValues(
                        start = padding.calculateLeftPadding(LocalLayoutDirection.current),
                        end = padding.calculateRightPadding(LocalLayoutDirection.current),
                    ),
            ) { index ->
                VersePage(
                    index = index,
                    verse = verses[index],
                    state = state,
                    contentPadding =
                        PaddingValues(
                            start = 8.dp,
                            end = 8.dp,
                            top = padding.calculateTopPadding() + 16.dp,
                            bottom =
                                padding.calculateBottomPadding() +
                                    LazierDefaults.pageBottomPadding(),
                        ),
                    onAction = action,
                    onCopy = { text ->
                        coroutineScope.launch { copyToClipboard(clipboardManager, text) }
                    },
                )
            }
        }
    }

/**
 * The verse slider and its arrows. The page is read here rather than in [Verses], so paging does
 * not recompose the reader.
 */
@Composable
private fun RowScope.VersePageBar(
    pagerState: PagerState,
    count: Int,
    coroutineScope: CoroutineScope,
    onPageChange: (Int) -> Unit,
) {
    val steps =
        when {
            count > 100 -> (count - 2) / 5
            count > 50 -> (count - 2) / 3
            else -> count - 2
        }.coerceAtLeast(0)

    // The track has one notch per verse, so it is rebuilt when the verse count changes.
    val sliderState =
        remember(count) {
            SliderState(
                value = pagerState.currentPage.toFloat(),
                steps = steps,
                trackRange = 0f..(count - 1).toFloat(),
            )
        }

    val currentPage = pagerState.currentPage

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { sliderState.value = it.toFloat() }
    }

    FilledTonalIconButton(
        onClick = { onPageChange(currentPage - 1) },
        enabled = currentPage > 0,
        shapes = IconButtonDefaults.shapes(),
    ) {
        Icon(painter = painterResource(Res.drawable.arrow_back), contentDescription = "Previous")
    }

    Slider(
        modifier = Modifier.weight(1f),
        state = sliderState,
        onValueChange = { sliderState.value = it },
        onValueChangeFinished = {
            val target = sliderState.value.roundToInt().coerceIn(0, count - 1)
            if (target != pagerState.currentPage) {
                coroutineScope.launch { pagerState.animateScrollToPage(target) }
            }
        },
    )

    FilledTonalIconButton(
        onClick = { onPageChange(currentPage + 1) },
        shapes = IconButtonDefaults.shapes(),
        enabled = currentPage < count - 1,
    ) {
        Icon(painter = painterResource(Res.drawable.arrow_forward), contentDescription = "Next")
    }
}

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
package com.shub39.dharmik.shared.ui.presentation.chapters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.ui.presentation.components.LazierBlur
import com.shub39.dharmik.shared.ui.presentation.components.LazierColumn
import com.shub39.dharmik.shared.ui.presentation.components.LazierDefaults
import com.shub39.dharmik.shared.ui.presentation.components.PageFill
import com.shub39.dharmik.shared.ui.segmentedListItemShapes
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.arrow_forward_ios
import dharmik.shared.ui.generated.resources.chapter_template
import dharmik.shared.ui.generated.resources.play
import dharmik.shared.ui.generated.resources.play_chapter
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The chapter list. A chapter is a playlist of all of its verses, so the leading icon of every row
 * is a play button that starts listening to it.
 */
@Composable
fun Chapters(
    modifier: Modifier = Modifier,
    state: ChaptersState,
    currentSelected: Int?,
    onNavigateToVerses: (chapter: Long) -> Unit,
    onPlayChapter: (chapter: Long) -> Unit,
    onRequestPlay: (() -> Unit) -> Unit,
) =
    PageFill(modifier = modifier.background(colorScheme.background)) {
        Scaffold(modifier = Modifier.widthIn(max = 700.dp)) { paddingValues ->
            LazierColumn(
                contentPadding =
                    LazierDefaults.contentPaddingWith(paddingValues, horizontalEdge = 8.dp),
                // No top bar to fade under, the list starts below the status bar instead.
                blur = LazierBlur.None,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(
                    count = state.chapters,
                    key = { index -> index.toLong() },
                    contentType = { "chapter" },
                ) { index ->
                    val chapter = index + 1
                    ListItem(
                        shapes = segmentedListItemShapes(index, state.chapters),
                        selected = index == currentSelected,
                        onClick = { onNavigateToVerses(chapter.toLong()) },
                        colors =
                            ListItemDefaults.colors(containerColor = colorScheme.surfaceContainer),
                        content = {
                            Text(text = stringResource(Res.string.chapter_template, chapter))
                        },
                        leadingContent = {
                            FilledTonalIconButton(
                                onClick = { onRequestPlay { onPlayChapter(chapter.toLong()) } },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.play),
                                    contentDescription = stringResource(Res.string.play_chapter),
                                )
                            }
                        },
                        trailingContent = {
                            Icon(
                                painter = painterResource(Res.drawable.arrow_forward_ios),
                                contentDescription = "Open Chapter",
                            )
                        },
                    )
                }
            }
        }
    }

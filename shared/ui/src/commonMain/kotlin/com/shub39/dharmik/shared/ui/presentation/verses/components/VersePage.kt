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
package com.shub39.dharmik.shared.ui.presentation.verses.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.core.domain.GitaVerse
import com.shub39.dharmik.shared.core.domain.VerseCardState
import com.shub39.dharmik.shared.ui.presentation.components.LazierColumn
import com.shub39.dharmik.shared.ui.presentation.components.ListSelect
import com.shub39.dharmik.shared.ui.presentation.components.VerseCard
import com.shub39.dharmik.shared.ui.presentation.verses.VersesAction
import com.shub39.dharmik.shared.ui.presentation.verses.VersesState
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.autoplay
import dharmik.shared.ui.generated.resources.content_copy
import dharmik.shared.ui.generated.resources.favorite
import dharmik.shared.ui.generated.resources.favorite_border
import dharmik.shared.ui.generated.resources.pause
import dharmik.shared.ui.generated.resources.play
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun VersePage(
    index: Int,
    verse: GitaVerse,
    state: VersesState,
    contentPadding: PaddingValues,
    onAction: (VersesAction) -> Unit,
    onCopy: (String) -> Unit,
) {
    val scrollState = rememberLazyListState()
    val isFavorite = verse.key in state.favoriteKeys
    val isPlaying = state.playback.isPlaying

    LazierColumn(
        state = scrollState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ToggleButton(
                    checked = isFavorite,
                    onCheckedChange = { onAction(VersesAction.SetFave(verse)) },
                    shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter =
                            painterResource(
                                if (isFavorite) Res.drawable.favorite
                                else Res.drawable.favorite_border
                            ),
                        contentDescription = null,
                    )
                }

                ToggleButton(
                    checked = false,
                    onCheckedChange = {
                        onCopy(
                            when (state.verseCardState) {
                                VerseCardState.ENGLISH -> verse.translations.shriPurohitSwami
                                VerseCardState.HINDI -> verse.translations.swamiTejomayananda
                                VerseCardState.SANSKRIT -> verse.text
                            }
                        )
                    },
                    shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.content_copy),
                        contentDescription = null,
                    )
                }

                ToggleButton(
                    checked = isPlaying,
                    onCheckedChange = {
                        if (isPlaying) {
                            onAction(VersesAction.Pause)
                        } else {
                            onAction(VersesAction.Play(index))
                        }
                    },
                    shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter =
                            painterResource(
                                if (isPlaying) Res.drawable.pause else Res.drawable.play
                            ),
                        contentDescription = "Play/Pause",
                    )
                }

                ToggleButton(
                    checked = state.autoPlay,
                    onCheckedChange = { onAction(VersesAction.SetAutoPlay(!state.autoPlay)) },
                    shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.autoplay),
                        contentDescription = "Autoplay",
                    )
                }
            }
        }

        item {
            AnimatedContent(targetState = state.verseCardState) { vcState ->
                VerseCard(
                    verse = verse,
                    fontSize = state.fontSize,
                    modifier = Modifier.fillMaxWidth(),
                    state = vcState,
                )
            }
        }

        item {
            ListSelect(
                title = null,
                options = VerseCardState.entries.toList(),
                selected = state.verseCardState,
                onSelectedChange = { onAction(VersesAction.SetVerseCardState(it)) },
                labelProvider = { Text(text = it.fullName) },
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item { TranslationsDisplay(translations = verse.translations, onCopy = onCopy) }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item { CommentariesDisplay(commentaries = verse.commentaries, onCopy = onCopy) }
    }
}

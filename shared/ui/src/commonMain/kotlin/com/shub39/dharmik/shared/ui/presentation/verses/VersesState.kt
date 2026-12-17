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

import androidx.compose.foundation.pager.PagerState
import com.shub39.dharmik.shared.core.domain.Audios
import com.shub39.dharmik.shared.core.domain.GitaVerse
import com.shub39.dharmik.shared.core.domain.PlaybackState
import com.shub39.dharmik.shared.core.domain.VerseCardState

data class VersesState(
    val currentVerses: List<GitaVerse> = emptyList(),
    val audioFiles: List<Audios> = emptyList(),
    val saveBookMarks: Boolean = true,
    /** Whether playback continues with the next verse when one finishes. */
    val autoPlay: Boolean = false,
    /** Identity of the favourited verses, for a hash lookup instead of a [GitaVerse] list scan. */
    val favoriteKeys: Set<Long> = emptySet(),
    /** The app-wide session this screen plays through. */
    val playback: PlaybackState = PlaybackState(),
    val verseCardState: VerseCardState = VerseCardState.SANSKRIT,
    val pagerState: PagerState = PagerState { 0 },
    val fontSize: Float = 16f,
)

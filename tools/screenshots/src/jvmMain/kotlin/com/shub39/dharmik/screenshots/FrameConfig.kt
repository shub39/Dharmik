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
package com.shub39.dharmik.screenshots

import androidx.compose.ui.graphics.Color
import com.shub39.dharmik.shared.core.domain.LongPair
import com.shub39.dharmik.shared.core.domain.VerseCardState
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The app screen drawn inside a marketing frame.
 *
 * `COLLECTIONS_SPLIT` mirrors the app's own `ListDetailScene`: the collection list next to the
 * selected collection, 40/60, which is what a wide window shows.
 */
@Serializable
enum class ScreenKind {
    HOME,
    CHAPTERS,
    VERSES,
    PLAYER,
    COLLECTIONS,
    COLLECTION_DETAIL,
    COLLECTIONS_SPLIT,
    SETTINGS,
}

/** Aspect ratio of the frame. Phone frames are 1620x2880, wide frames 3840x2160. */
@Serializable
enum class FrameLayout {
    PHONE,
    WIDE,
}

/**
 * A synthetic input replayed before the picture is taken.
 *
 * The screens keep their scroll position and the expanded translation row in local composition
 * state, which a fixture cannot set, so the frame describes the interaction instead: [scrollBy] is
 * a drag of that many pixels (negative scrolls the content down) and [tap] is a click at a frame
 * pixel coordinate.
 */
@Serializable data class Gesture(val tap: List<Int>? = null, val scrollBy: Int? = null)

/**
 * One marketing screenshot, as described by `frames.json`.
 *
 * Everything a copywriter or designer may want to change lives here and not in Kotlin: the file
 * name, the headline, which screen is shown, which fixtures it uses, how far it is scrolled and the
 * palette of the frame.
 *
 * @param file the PNG file name inside the output directory, e.g. `1.png`.
 * @param headline the bold copy in the top left corner.
 * @param screen which app screen is rendered inside the panel.
 * @param layout phone (portrait) or wide (landscape) frame.
 * @param chapter the chapter whose verses are loaded from the bundled fixture files.
 * @param verse zero based page of the verses pager.
 * @param verseCardState `ENGLISH`, `HINDI` or `SANSKRIT`, null keeps the screen default.
 * @param favoriteRefs verses shown as favourites on the home screen, `["1.4", "11.1"]`.
 * @param bookmarkRef the reading bookmark, `"5.12"`, null hides the bookmark row.
 * @param collection name of the collection shown by the collection screens.
 * @param playing whether the player screen shows a running session.
 * @param positionMillis playback position of the player screen.
 * @param durationMillis track length of the player screen.
 * @param variant audio variant of the player screen, `MOOL`, `HINDI` or `ENGLISH`.
 * @param gesture interactions replayed before the frame is captured.
 * @param background frame background, `#rrggbb`.
 * @param seedColor Material seed colour of the app inside the panel, `#rrggbb`.
 * @param headlineColor colour of the headline, `#rrggbb`.
 */
@Serializable
data class FrameConfig(
    val file: String,
    val headline: String,
    val screen: ScreenKind,
    val layout: FrameLayout = FrameLayout.PHONE,
    val chapter: Int = 12,
    val verse: Int = 0,
    val verseCardState: String? = null,
    val favoriteRefs: List<String> = emptyList(),
    val bookmarkRef: String? = null,
    val collection: String? = null,
    val playing: Boolean = false,
    val positionMillis: Long = 0L,
    val durationMillis: Long = 0L,
    val variant: String? = null,
    val gesture: List<Gesture> = emptyList(),
    val background: String,
    val seedColor: String,
    val headlineColor: String,
)

/** Parses `#rgb`, `#rrggbb` and `#aarrggbb` colours. */
fun String.toColour(): Color {
    val hex = removePrefix("#")
    val argb =
        when (hex.length) {
            6 -> 0xFF000000L or hex.toLong(16)
            8 -> hex.toLong(16)
            else -> error("Unsupported colour '$this', expected #rrggbb or #aarrggbb")
        }
    return Color(argb.toInt())
}

/** `HINDI` -> [VerseCardState.HINDI], null stays null. */
fun String?.toVerseCardState(): VerseCardState? =
    VerseCardState.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }

/** `"5.12"` -> `LongPair(5, 11)`, chapter and zero based verse index. */
fun String.toVerseRef(): LongPair {
    val parts = split('.')
    require(parts.size == 2) { "Unsupported verse reference '$this', expected chapter.verse" }
    return LongPair(
        first = requireNotNull(parts[0].trim().toLongOrNull()) { "Bad chapter in '$this'" },
        second = requireNotNull(parts[1].trim().toLongOrNull()) { "Bad verse in '$this'" } - 1,
    )
}

private val framesJson = Json { ignoreUnknownKeys = true }

/** Parses the frame list, keeping the order of the JSON array. */
fun parseFrames(json: String): List<FrameConfig> = framesJson.decodeFromString(json)

/** `1.png` -> `1`, used by the `--only` flag. */
fun FrameConfig.number(): Int = file.removeSuffix(".png").toIntOrNull() ?: -1

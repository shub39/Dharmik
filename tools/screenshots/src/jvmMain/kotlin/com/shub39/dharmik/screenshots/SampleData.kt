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

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import com.shub39.dharmik.shared.core.domain.AppTheme
import com.shub39.dharmik.shared.core.domain.AudioTrack
import com.shub39.dharmik.shared.core.domain.AudioVariant
import com.shub39.dharmik.shared.core.domain.Collections
import com.shub39.dharmik.shared.core.domain.GitaFile
import com.shub39.dharmik.shared.core.domain.GitaVerse
import com.shub39.dharmik.shared.core.domain.LongPair
import com.shub39.dharmik.shared.core.domain.PlaybackState
import com.shub39.dharmik.shared.core.domain.Playlist
import com.shub39.dharmik.shared.core.domain.PlaylistSource
import com.shub39.dharmik.shared.core.domain.VerseCardState
import com.shub39.dharmik.shared.core.domain.VerseCollection
import com.shub39.dharmik.shared.core.domain.chapterPlaylist
import com.shub39.dharmik.shared.core.media.MediaPlayerState
import com.shub39.dharmik.shared.ui.presentation.chapters.ChaptersState
import com.shub39.dharmik.shared.ui.presentation.collections.CollectionDetailState
import com.shub39.dharmik.shared.ui.presentation.collections.CollectionVerseItem
import com.shub39.dharmik.shared.ui.presentation.collections.CollectionsState
import com.shub39.dharmik.shared.ui.presentation.home.HomeState
import com.shub39.dharmik.shared.ui.presentation.player.PlayerState
import com.shub39.dharmik.shared.ui.presentation.settings.SettingsState
import com.shub39.dharmik.shared.ui.presentation.verses.VersesState
import com.shub39.dharmik.shared.ui.theme.Theme
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The fixtures the screens are rendered with.
 *
 * The verses are the real Bhagavad Gita JSON files the app ships, loaded from the repository's
 * `gita/text` directory, so the frames show real text instead of lorem ipsum. Collections live in
 * this module's `collections.json` and use the collections of the current store listing.
 */
object SampleData {
    private val json = Json { ignoreUnknownKeys = true }

    private val chapters = mutableMapOf<Int, List<GitaVerse>>()

    private val collections by lazy { loadCollections() }

    /**
     * Verses of [chapter], read from the repository's `gita/text` directory.
     *
     * The app ships those files, but its generated `composeResources` copy is git ignored, so the
     * renderer reads the sources instead of keeping a second copy of ~6 MB of verse text next to
     * itself. The renderer only ever runs from inside the repository, so the root is always there.
     */
    fun chapter(chapter: Int): List<GitaVerse> =
        chapters.getOrPut(chapter) {
            val file = File(findRepoRoot(), "gita/text/bhagavad_gita_chapter_$chapter.json")
            check(file.isFile) { "Missing chapter file ${file.path}" }
            json.decodeFromString<GitaFile>(file.readText()).gitaVerses
        }

    /** Looks up a verse by its `chapter.verse` reference, e.g. `"5.12"`. */
    fun verse(ref: String): GitaVerse {
        val mark = ref.toVerseRef()
        return requireNotNull(verseOrNull(mark.first, mark.second + 1)) {
            "Missing verse $ref in the fixtures"
        }
    }

    private fun verseOrNull(chapter: Long, verse: Long): GitaVerse? =
        chapter(chapter.toInt()).firstOrNull { it.verse == verse }

    fun home(frame: FrameConfig) =
        HomeState(
            fontSize = 16f,
            verseCardState = frame.verseCardState.toVerseCardState() ?: VerseCardState.ENGLISH,
            favorites = frame.favoriteRefs.map { verse(it) },
            currentBookMark = frame.bookmarkRef?.toVerseRef() ?: LongPair(1, 0),
        )

    fun chapters() = ChaptersState(chapters = 18)

    /** The verses screen needs a [androidx.compose.foundation.pager.PagerState], hence Compose. */
    @Composable
    fun verses(frame: FrameConfig): VersesState {
        val verses = chapter(frame.chapter)
        val pagerState =
            rememberPagerState(initialPage = frame.verse.coerceIn(0, verses.lastIndex)) {
                verses.size
            }

        return VersesState(
            currentVerses = verses,
            audioFiles = emptyList(),
            saveBookMarks = true,
            autoPlay = false,
            favoriteKeys = frame.favoriteRefs.map { verse(it).key }.toSet(),
            playback = PlaybackState(),
            verseCardState = frame.verseCardState.toVerseCardState() ?: VerseCardState.ENGLISH,
            pagerState = pagerState,
            fontSize = 16f,
        )
    }

    fun player(frame: FrameConfig): PlayerState {
        val variant = frame.variant.toAudioVariant() ?: AudioVariant.ENGLISH
        val collection = frame.collection?.let { name -> collections.first { it.name == name } }

        val playlist =
            if (collection != null) {
                Playlist(
                    source = PlaylistSource.Collection(collection.id, collection.name),
                    tracks =
                        collection.verses.map {
                            AudioTrack(chapter = it.verse.first, verse = it.verse.second + 1)
                        },
                )
            } else {
                chapterPlaylist(frame.chapter.toLong())
            }

        val index = frame.verse.coerceIn(0, (playlist.tracks.size - 1).coerceAtLeast(0))
        val track = playlist.tracks.getOrNull(index)
        val verse = track?.let { verseOrNull(it.chapter, it.verse) }

        return PlayerState(
            playback =
                PlaybackState(
                    playlist = playlist,
                    index = index,
                    playerState =
                        if (frame.playing) MediaPlayerState.Playing else MediaPlayerState.Paused,
                    positionMillis = frame.positionMillis,
                    durationMillis = frame.durationMillis,
                    variant = variant,
                ),
            verseCardState = variant.toVerseCardState(),
            verseText = verse?.forVariant(variant) ?: "",
            isPlus = true,
        )
    }

    fun collections() = CollectionsState(collections = collections, isPlus = true)

    fun collectionDetail(frame: FrameConfig): CollectionDetailState {
        val collection =
            collections.firstOrNull { it.name == frame.collection } ?: collections.first()

        return CollectionDetailState(
            collection = collection,
            verses =
                collection.verses.mapNotNull { collected ->
                    verseOrNull(collected.verse.first, collected.verse.second + 1)?.let { gitaVerse
                        ->
                        CollectionVerseItem(
                            id = collected.id,
                            chapter = gitaVerse.chapter,
                            verse = gitaVerse.verse,
                            notes = collected.notes,
                            gitaVerse = gitaVerse,
                        )
                    }
                },
            isPlus = true,
            verseCardState = frame.verseCardState.toVerseCardState() ?: VerseCardState.ENGLISH,
            fontSize = 16f,
        )
    }

    fun settings(frame: FrameConfig) =
        SettingsState(
            fontSize = 16f,
            verseCardState = VerseCardState.ENGLISH,
            theme = Theme(appTheme = AppTheme.DARK, seedColor = frame.seedColor.toColour()),
            currentVersion = "1.0.0",
        )

    private fun loadCollections(): List<Collections> {
        val fixtures: List<CollectionFixture> =
            json.decodeFromString(readResource("/collections.json"))

        return fixtures.mapIndexed { index, fixture ->
            Collections(
                id = index + 1L,
                name = fixture.name,
                description = fixture.description,
                index = index,
                verses =
                    fixture.verses.mapIndexed { verseIndex, collected ->
                        VerseCollection(
                            id = (index + 1L) * 100 + verseIndex,
                            index = verseIndex,
                            verse = collected.verse.toVerseRef(),
                            notes = collected.notes,
                        )
                    },
            )
        }
    }

    /** One entry of `collections.json`. */
    @Serializable
    private data class CollectionFixture(
        val name: String,
        val description: String,
        val verses: List<CollectionVerseFixture> = emptyList(),
    )

    @Serializable
    private data class CollectionVerseFixture(val verse: String, val notes: String = "")
}

/** The text of the verse in the language that is playing. */
fun GitaVerse.forVariant(variant: AudioVariant): String =
    when (variant) {
        AudioVariant.MOOL -> text
        AudioVariant.HINDI -> translations.swamiTejomayananda
        AudioVariant.ENGLISH -> translations.shriPurohitSwami
    }

/** `ENGLISH` -> [AudioVariant.ENGLISH], null stays null. */
fun String?.toAudioVariant(): AudioVariant? =
    AudioVariant.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }

/** The verse card language that matches the audio variant. */
fun AudioVariant.toVerseCardState(): VerseCardState =
    when (this) {
        AudioVariant.MOOL -> VerseCardState.SANSKRIT
        AudioVariant.HINDI -> VerseCardState.HINDI
        AudioVariant.ENGLISH -> VerseCardState.ENGLISH
    }

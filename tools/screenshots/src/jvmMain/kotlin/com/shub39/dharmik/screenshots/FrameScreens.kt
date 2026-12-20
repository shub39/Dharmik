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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.window.core.layout.WindowSizeClass
import com.materialkolor.PaletteStyle
import com.shub39.dharmik.shared.core.domain.AppTheme
import com.shub39.dharmik.shared.ui.navigation.Chapters as ChaptersRoute
import com.shub39.dharmik.shared.ui.navigation.Collections as CollectionsRoute
import com.shub39.dharmik.shared.ui.navigation.Home as HomeRoute
import com.shub39.dharmik.shared.ui.navigation.NavRail
import com.shub39.dharmik.shared.ui.navigation.Player as PlayerRoute
import com.shub39.dharmik.shared.ui.navigation.Route
import com.shub39.dharmik.shared.ui.presentation.chapters.Chapters
import com.shub39.dharmik.shared.ui.presentation.collections.CollectionDetail
import com.shub39.dharmik.shared.ui.presentation.collections.Collections
import com.shub39.dharmik.shared.ui.presentation.components.LocalNavBarVisible
import com.shub39.dharmik.shared.ui.presentation.home.Home
import com.shub39.dharmik.shared.ui.presentation.player.Player
import com.shub39.dharmik.shared.ui.presentation.settings.Settings
import com.shub39.dharmik.shared.ui.presentation.verses.Verses
import com.shub39.dharmik.shared.ui.theme.DharmikTheme
import com.shub39.dharmik.shared.ui.theme.Theme
import com.shub39.dharmik.shared.ui.util.LocalWindowSizeClass

/**
 * The theme, window size class and chrome a frame's screens are rendered with.
 *
 * The seed colour drives every Material surface inside the panel, which is how the current
 * screenshots were made: a dark scheme tinted by the frame's palette.
 */
@Composable
fun FrameComposition(frame: FrameConfig) {
    val metrics = FrameMetrics.of(frame.layout)

    DharmikTheme(
        theme =
            Theme(
                appTheme = AppTheme.DARK,
                seedColor = frame.seedColor.toColour(),
                paletteStyle = PaletteStyle.Content,
                materialYou = false,
            )
    ) {
        MarketingFrame(
            metrics = metrics,
            background = frame.background.toColour(),
            headlineColor = frame.headlineColor.toColour(),
            headline = frame.headline,
        ) {
            CompositionLocalProvider(
                LocalDensity provides Density(metrics.appDensity, fontScale = 1f),
                LocalWindowSizeClass provides frame.layout.sizeClass(metrics),
                // The screens draw their own bottom navigation, so the pages get no clearance for
                // the floating bar of the real app.
                LocalNavBarVisible provides false,
            ) {
                FrameShell(frame) { FrameScreen(frame) }
            }
        }
    }
}

/**
 * The window size class the app is given: the panel measured in app dp, minus the navigation rail
 * on a wide frame, which is what the app sees once the rail has taken its share of the width.
 */
private fun FrameLayout.sizeClass(metrics: FrameMetrics): WindowSizeClass =
    when (this) {
        FrameLayout.PHONE ->
            WindowSizeClass(
                minWidthDp = metrics.contentWidthDp,
                minHeightDp = metrics.contentHeightDp,
            )
        FrameLayout.WIDE ->
            WindowSizeClass(
                minWidthDp = metrics.contentWidthDp - NAV_RAIL_WIDTH_DP,
                minHeightDp = metrics.contentHeightDp,
            )
    }

private const val NAV_RAIL_WIDTH_DP = 80

/**
 * Mirrors `ResponsiveNavigationSceneDecorator`: a wide window gets the real navigation rail next to
 * the scene, a compact one gets the scene alone.
 */
@Composable
private fun FrameShell(frame: FrameConfig, content: @Composable () -> Unit) {
    if (frame.layout != FrameLayout.WIDE) {
        content()
        return
    }

    Row(modifier = Modifier.fillMaxSize()) {
        NavRail(currentRoute = frame.screen.topLevelRoute(), onNavigate = {})
        Box(modifier = Modifier.weight(1f)) { content() }
    }
}

/** The destination the rail marks as selected while [this] screen is shown. */
private fun ScreenKind.topLevelRoute(): Route =
    when (this) {
        ScreenKind.HOME -> HomeRoute
        ScreenKind.CHAPTERS -> ChaptersRoute
        ScreenKind.VERSES -> ChaptersRoute
        ScreenKind.PLAYER -> PlayerRoute(chapter = 12)
        ScreenKind.COLLECTIONS,
        ScreenKind.COLLECTION_DETAIL,
        ScreenKind.COLLECTIONS_SPLIT -> CollectionsRoute
        ScreenKind.SETTINGS -> HomeRoute
    }

/** Renders the app screen of [frame] inside the marketing frame panel. */
@Composable
private fun FrameScreen(frame: FrameConfig) {
    when (frame.screen) {
        ScreenKind.HOME ->
            Home(state = SampleData.home(frame), onNavigateToVerses = {}, onNavigateToSettings = {})

        ScreenKind.CHAPTERS ->
            Chapters(
                state = SampleData.chapters(),
                currentSelected = null,
                onNavigateToVerses = {},
                onPlayChapter = {},
                onRequestPlay = {},
            )

        ScreenKind.VERSES ->
            Verses(
                state = SampleData.verses(frame),
                action = {},
                onBack = {},
                onAddToCollection = {},
            )

        ScreenKind.PLAYER ->
            Player(
                state = SampleData.player(frame),
                positionProvider = { frame.positionMillis },
                onAction = {},
                onNavigateToPaywall = {},
            )

        ScreenKind.COLLECTIONS ->
            Collections(
                state = SampleData.collections(),
                currentSelected = null,
                onAction = {},
                onNavigateToDetail = {},
                onPlayCollection = {},
                onRequestWrite = {},
                onRequestPlay = {},
            )

        ScreenKind.COLLECTION_DETAIL -> CollectionDetailPane(frame)

        // ListDetailScene: 40/60 list and detail.
        ScreenKind.COLLECTIONS_SPLIT ->
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(0.4f).fillMaxHeight()) {
                    Collections(
                        state = SampleData.collections(),
                        currentSelected = SampleData.collections().collections.first().id,
                        onAction = {},
                        onNavigateToDetail = {},
                        onPlayCollection = {},
                        onRequestWrite = {},
                        onRequestPlay = {},
                    )
                }
                Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) {
                    CollectionDetailPane(frame)
                }
            }

        ScreenKind.SETTINGS ->
            Settings(
                state = SampleData.settings(frame),
                onAction = {},
                onNavigateToAbout = {},
                onNavigateToChangelog = {},
                onNavigateToPaywall = {},
                onNavigateBack = {},
            )
    }
}

@Composable
private fun CollectionDetailPane(frame: FrameConfig) {
    CollectionDetail(
        state = SampleData.collectionDetail(frame),
        onAction = {},
        onNavigateToVerses = { _, _ -> },
        onBack = {},
        onRequestWrite = {},
    )
}

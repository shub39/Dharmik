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
package com.shub39.dharmik.shared.ui.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.ui.LocalProgressiveBlurEnabled
import com.shub39.dharmik.shared.ui.progressiveBlurPossible
import com.shub39.dharmik.shared.ui.util.LocalWindowSizeClass
import com.shub39.dharmik.shared.ui.util.WindowSize.Companion.isWidthCompact

/** Space reserved by the app chrome that is drawn on top of the page content. */
object PageInsets {
    /** Height of the floating navigation bar that overlays the page on compact windows. */
    val NavBarHeight: Dp = 80.dp

    /** Standard gap between page content and the window edges. */
    val Edge: Dp = 16.dp
}

/** Which edges of a lazily laid out page fade out behind the app chrome. */
enum class LazierBlur {
    /** No blur at all. */
    None,

    /** Fade out at the top edge, behind the top bar. */
    Top,
}

/**
 * Whether the navigation bar is drawn over the page. Provided by the navigation host, because the
 * bar only belongs to the top level destinations and is hidden on everything that is pushed on top
 * of them.
 */
val LocalNavBarVisible = staticCompositionLocalOf { true }

/** Defaults shared by the page level scroll containers. */
object LazierDefaults {
    private val EdgeBlur: Dp = 24.dp

    private val TopEdgeBlurSpec: BlurRadiusSpec =
        BlurRadiusSpec.verticalGradient(
            listOf(BlurStop(0f, EdgeBlur), BlurStop(0.13f, 0.dp), BlurStop(1f, 0.dp))
        )

    /**
     * Bottom space taken by the floating navigation bar that overlays the page, or zero when the
     * navigation rail is used or the bar is hidden.
     */
    @Composable
    fun navBarClearance(): Dp =
        if (LocalWindowSizeClass.current.isWidthCompact() && LocalNavBarVisible.current) {
            PageInsets.NavBarHeight
        } else {
            0.dp
        }

    /**
     * Bottom padding of a page level scroll container: the window edge, the space taken by the
     * overlaid navigation bar, plus any extra breathing room asked for by the screen.
     */
    @Composable
    fun pageBottomPadding(extra: Dp = 0.dp): Dp = PageInsets.Edge + navBarClearance() + extra

    /** Edge padding, plus clearance for the overlaid navigation bar on compact windows. */
    @Composable
    fun pagePadding(horizontalEdge: Dp = PageInsets.Edge): PaddingValues =
        PaddingValues(
            start = horizontalEdge,
            end = horizontalEdge,
            top = PageInsets.Edge,
            bottom = pageBottomPadding(),
        )

    /**
     * Adds [pagePadding] on top of the padding handed over by `Scaffold`. Use this for scroll
     * containers that are not a [LazierColumn], for example the player.
     */
    @Composable
    fun contentPaddingWith(
        scaffoldPadding: PaddingValues,
        horizontalEdge: Dp = PageInsets.Edge,
    ): PaddingValues {
        val direction = LocalLayoutDirection.current
        val page = pagePadding(horizontalEdge)

        return PaddingValues(
            start =
                scaffoldPadding.calculateStartPadding(direction) +
                    page.calculateStartPadding(direction),
            end =
                scaffoldPadding.calculateEndPadding(direction) +
                    page.calculateEndPadding(direction),
            top = scaffoldPadding.calculateTopPadding() + page.calculateTopPadding(),
            bottom = scaffoldPadding.calculateBottomPadding() + page.calculateBottomPadding(),
        )
    }

    /**
     * Applies the progressive edge blur requested by [blur], if the platform supports it and the
     * user has not turned it off in the settings.
     */
    @Composable
    fun Modifier.lazierEdgeBlur(blur: LazierBlur): Modifier {
        val spec = edgeBlurSpec(blur) ?: return this

        return this.blur(blurRadiusSpec = spec)
    }

    /**
     * Progressive blur that fades the scrolling content out at the requested edges. Returns null
     * when no blur is requested, when the platform cannot render progressive blur, or when the user
     * disabled it through [LocalProgressiveBlurEnabled].
     */
    @Composable
    fun edgeBlurSpec(edges: LazierBlur): BlurRadiusSpec? {
        if (edges == LazierBlur.None || !progressiveBlurPossible()) return null
        if (!LocalProgressiveBlurEnabled.current) return null

        return when (edges) {
            LazierBlur.Top -> TopEdgeBlurSpec
            LazierBlur.None -> null
        }
    }
}

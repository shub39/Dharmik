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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.ui.util.LocalWindowSizeClass
import com.shub39.dharmik.shared.ui.util.isWidthCompact

private val NavBarHeight: Dp = 80.dp
private val PageEdge: Dp = 16.dp

/**
 * Whether the navigation bar is drawn over the page. Provided by the navigation host, because the
 * bar only belongs to the top level destinations and is hidden on everything that is pushed on top
 * of them.
 */
val LocalNavBarVisible = staticCompositionLocalOf { true }

@Composable
private fun navBarClearance(): Dp =
    if (LocalWindowSizeClass.current.isWidthCompact() && LocalNavBarVisible.current) {
        NavBarHeight
    } else {
        0.dp
    }

/** Bottom padding of a page level scroll container: the window edge plus the overlaid nav bar. */
@Composable fun pageBottomPadding(extra: Dp = 0.dp): Dp = PageEdge + navBarClearance() + extra

/** Adds the page padding on top of the padding handed over by `Scaffold`. */
@Composable
fun pageContentPadding(
    scaffoldPadding: PaddingValues,
    horizontalEdge: Dp = PageEdge,
): PaddingValues {
    val direction = LocalLayoutDirection.current
    val page =
        PaddingValues(
            start = horizontalEdge,
            end = horizontalEdge,
            top = PageEdge,
            bottom = pageBottomPadding(),
        )

    return PaddingValues(
        start =
            scaffoldPadding.calculateStartPadding(direction) +
                page.calculateStartPadding(direction),
        end = scaffoldPadding.calculateEndPadding(direction) + page.calculateEndPadding(direction),
        top = scaffoldPadding.calculateTopPadding() + page.calculateTopPadding(),
        bottom = scaffoldPadding.calculateBottomPadding() + page.calculateBottomPadding(),
    )
}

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

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.shub39.dharmik.shared.ui.LocalProgressiveBlurEnabled
import com.shub39.dharmik.shared.ui.progressiveBlurPossible

/**
 * Gradient drawn behind a page top bar, so that content scrolling underneath it fades out instead
 * of colliding with the bar. Use together with [transparentTopAppBarColors], otherwise the bar
 * paints over the gradient.
 */
@Composable
fun pageTopBarGradient(): Brush {
    val useProgressiveBlur = progressiveBlurPossible() && LocalProgressiveBlurEnabled.current
    val background = colorScheme.background

    return remember(useProgressiveBlur, background) {
        if (useProgressiveBlur) {
            // Content is faded out by the progressive blur, so the gradient only has to blend the
            // bar into the page.
            Brush.verticalGradient(
                0f to background,
                0.5f to background.copy(alpha = 0.7f),
                0.8f to background.copy(alpha = 0.5f),
                1f to background.copy(alpha = 0f),
            )
        } else {
            // Without the blur the gradient is the only thing keeping the scrolling content from
            // colliding with the top bar, so it stays opaque for longer.
            Brush.verticalGradient(
                0f to background,
                0.35f to background.copy(alpha = 0.98f),
                0.7f to background.copy(alpha = 0.9f),
                1f to Color.Transparent,
            )
        }
    }
}

/** Paints [pageTopBarGradient] behind the bar it is applied to. */
@Composable fun Modifier.pageTopBarScrim(): Modifier = this.background(brush = pageTopBarGradient())

/** Top bar colours that let [pageTopBarScrim] show through the bar. */
@Composable
fun transparentTopAppBarColors(): TopAppBarColors =
    TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
    )

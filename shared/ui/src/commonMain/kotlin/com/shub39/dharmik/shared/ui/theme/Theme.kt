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
package com.shub39.dharmik.shared.ui.theme

import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.shub39.dharmik.shared.core.domain.AppTheme
import com.shub39.dharmik.shared.core.theme.defaultProgressiveBlurEnabled

data class Theme(
    val appTheme: AppTheme = AppTheme.SYSTEM,
    val withAmoled: Boolean = false,
    val seedColor: Color = Color(0xFFFF7800),
    val paletteStyle: PaletteStyle = PaletteStyle.Content,
    val materialYou: Boolean = false,
    val isProgressiveBlurEnabled: Boolean = defaultProgressiveBlurEnabled(),
)

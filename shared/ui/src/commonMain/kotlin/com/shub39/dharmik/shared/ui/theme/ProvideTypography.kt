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

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dharmik.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.Font

/**
 * The fonts of the app, resolved once by [DharmikTheme]. A `FontFamily` takes part in `TextStyle`
 * equality, so a fresh instance per call site also defeats the text layout cache.
 */
data class AppFonts(
    val body: FontFamily,
    val sanskrit: FontFamily,
    val hindi: FontFamily,
    val title: FontFamily,
)

val LocalSanskritFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

val LocalHindiFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

val LocalTitleFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

@Composable fun getSanskritFont() = LocalSanskritFont.current

@Composable fun getHindiFont() = LocalHindiFont.current

@Composable fun getTitleFont() = LocalTitleFont.current

/** Loads the fonts once; [Font] is memoised by the resources library, the wrappers are not. */
@Composable
fun rememberAppFonts(): AppFonts {
    val body = Font(Res.font.google_sans_flex)
    val sanskrit = Font(Res.font.sanskrit_font)
    val hindi = Font(Res.font.hindi_font)
    val title = Font(Res.font.fraunces, weight = FontWeight.Black)

    return remember {
        AppFonts(
            body = FontFamily(body),
            sanskrit = FontFamily(sanskrit),
            hindi = FontFamily(hindi),
            title = FontFamily(title),
        )
    }
}

private val TYPOGRAPHY = Typography()

@Composable
fun provideTypography(fonts: AppFonts = rememberAppFonts()): Typography =
    remember(fonts) {
        Typography(
            displayLarge = TYPOGRAPHY.displayLarge.copy(fontFamily = fonts.body),
            displayMedium = TYPOGRAPHY.displayMedium.copy(fontFamily = fonts.body),
            displaySmall = TYPOGRAPHY.displaySmall.copy(fontFamily = fonts.body),
            headlineLarge = TYPOGRAPHY.headlineLarge.copy(fontFamily = fonts.body),
            headlineMedium = TYPOGRAPHY.headlineMedium.copy(fontFamily = fonts.body),
            headlineSmall = TYPOGRAPHY.headlineSmall.copy(fontFamily = fonts.body),
            titleLarge = TYPOGRAPHY.titleLarge.copy(fontFamily = fonts.body),
            titleMedium = TYPOGRAPHY.titleMedium.copy(fontFamily = fonts.body),
            titleSmall = TYPOGRAPHY.titleSmall.copy(fontFamily = fonts.body),
            bodyLarge = TYPOGRAPHY.bodyLarge.copy(fontFamily = fonts.body),
            bodyMedium = TYPOGRAPHY.bodyMedium.copy(fontFamily = fonts.body),
            bodySmall = TYPOGRAPHY.bodySmall.copy(fontFamily = fonts.body),
            labelLarge = TYPOGRAPHY.labelLarge.copy(fontFamily = fonts.body),
            labelMedium = TYPOGRAPHY.labelMedium.copy(fontFamily = fonts.body),
            labelSmall = TYPOGRAPHY.labelSmall.copy(fontFamily = fonts.body),
        )
    }

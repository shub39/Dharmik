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
package com.shub39.dharmik.shared.ui.presentation.settings.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// yeeted from nsh07/Tomato
@Composable
fun LicenseBottomSheet(onDismissRequest: () -> Unit) {
    val typography = MaterialTheme.typography

    val contentStyle =
        SpanStyle(
            fontSize = typography.titleMedium.fontSize,
            fontFamily = typography.titleMedium.fontFamily,
        )

    val headingStyle =
        SpanStyle(
            fontSize = typography.titleLarge.fontSize,
            fontFamily = typography.bodyLarge.fontFamily,
        )

    val paragraphs = remember {
        licenseParagraphs(contentStyle, headingStyle, typography.titleLarge.lineHeight)
    }

    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetMaxWidth = 500.dp) {
        LazyColumn(
            modifier = Modifier.clip(shapes.large).heightIn(max = 500.dp),
            contentPadding = PaddingValues(16.dp),
        ) {
            item {
                Text(
                    "GNU GENERAL PUBLIC LICENSE",
                    style = typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp).fillMaxWidth(),
                )
                Text(
                    "Version 3, 29 June 2007",
                    style = typography.titleSmall,
                    fontFamily = typography.bodyMedium.fontFamily,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                )
            }
            items(items = paragraphs, contentType = { "paragraph" }) {
                Text(
                    it,
                    style = typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

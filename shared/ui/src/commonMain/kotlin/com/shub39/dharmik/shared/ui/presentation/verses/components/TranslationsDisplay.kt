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
package com.shub39.dharmik.shared.ui.presentation.verses.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.core.domain.Translations
import com.shub39.dharmik.shared.ui.presentation.components.ExpandableListItem
import com.shub39.dharmik.shared.ui.segmentedListItemShapes
import com.shub39.dharmik.shared.ui.theme.getHindiFont
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.translations
import org.jetbrains.compose.resources.stringResource

private val TRANSLATION_SELECTORS: List<Pair<String, (Translations) -> String>> =
    listOf(
        "Sri Harikrishnadas Goenka" to { it: Translations -> it.sriHarikrishnadasGoenka },
        "Swami Ramsukhdas" to { it: Translations -> it.swamiRamsukhdas },
        "Swami Tejomayananda" to { it: Translations -> it.swamiTejomayananda },
        "Swami Adidevananda" to { it: Translations -> it.swamiAdidevananda },
        "Swami Gambirananda" to { it: Translations -> it.swamiGambirananda },
        "Swami Sivananda" to { it: Translations -> it.swamiSivananda },
        "Dr. S Sankaranarayan" to { it: Translations -> it.drSSankaranarayan },
        "Shri Purohit Swami" to { it: Translations -> it.shriPurohitSwami },
    )

private fun Translations.visibleEntries(): List<Pair<String, String>> =
    buildList(TRANSLATION_SELECTORS.size) {
        TRANSLATION_SELECTORS.forEach { [name, text] ->
            val value = text(this@visibleEntries)
            if (value.isNotEmpty()) add(name to value)
        }
    }

@Composable
fun TranslationsDisplay(translations: Translations, onCopy: (String) -> Unit) {
    var currentSelected by rememberSaveable { mutableStateOf("") }

    val entries = remember(translations) { translations.visibleEntries() }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(Res.string.translations),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(8.dp),
        )

        entries.forEachIndexed { index, [key, value] ->
            val isExpanded = currentSelected == key

            ExpandableListItem(
                title = key,
                expanded = isExpanded,
                onExpandedChange = { expanded -> currentSelected = if (expanded) key else "" },
                shape = segmentedListItemShapes(index, entries.size).shape,
                onLongClick =
                    if (isExpanded) {
                        { onCopy(value) }
                    } else null,
                onLongClickLabel = "Copy",
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = getHindiFont(),
                )
            }
        }
    }
}

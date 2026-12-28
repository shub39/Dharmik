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
import com.shub39.dharmik.shared.core.domain.Commentaries
import com.shub39.dharmik.shared.ui.presentation.components.ExpandableListItem
import com.shub39.dharmik.shared.ui.segmentedListItemShapes
import com.shub39.dharmik.shared.ui.theme.getHindiFont
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.commentaries
import org.jetbrains.compose.resources.stringResource

private val COMMENTARY_SELECTORS: List<Pair<String, (Commentaries) -> String?>> =
    listOf(
        "Swami Ramsukhdas" to { it: Commentaries -> it.swamiRamsukhdas },
        "Sri Harikrishnadas Goenka" to { it: Commentaries -> it.sriHarikrishnadasGoenka },
        "Sri Anandgiri" to { it: Commentaries -> it.sriAnandgiri },
        "Sri Dhanpati" to { it: Commentaries -> it.sriDhanpati },
        "Sri Madhavacharya" to { it: Commentaries -> it.sriMadhavacharya },
        "Sri Neelkanth" to { it: Commentaries -> it.sriNeelkanth },
        "Sri Ramanuja" to { it: Commentaries -> it.sriRamanuja },
        "Sri Sridhara Swami" to { it: Commentaries -> it.sriSridharaSwami },
        "Sri Vedantadeshikacharya Venkatanatha" to
            { it: Commentaries ->
                it.sriVedantadeshikacharyaVenkatanatha
            },
        "Swami Chinmayananda" to { it: Commentaries -> it.swamiChinmayananda },
        "Sri Abhinavgupta" to { it: Commentaries -> it.sriAbhinavgupta },
        "Sri Jayatritha" to { it: Commentaries -> it.sriJayatritha },
        "Sri Madhusudan Saraswati" to { it: Commentaries -> it.sriMadhusudanSaraswati },
        "Sri Purushottamji" to { it: Commentaries -> it.sriPurushottamji },
        "Sri Shankaracharya" to { it: Commentaries -> it.sriShankaracharya },
        "Sri Vallabhacharya" to { it: Commentaries -> it.sriVallabhacharya },
        "Swami Sivananda" to { it: Commentaries -> it.swamiSivananda },
        "Swami Gambirananda" to { it: Commentaries -> it.swamiGambirananda },
        "Dr. S Sankaranarayan" to { it: Commentaries -> it.drSSankaranarayan },
        "Swami Adidevananda" to { it: Commentaries -> it.swamiAdidevananda },
    )

private fun Commentaries.visibleEntries(): List<Pair<String, String>> =
    buildList(COMMENTARY_SELECTORS.size) {
        COMMENTARY_SELECTORS.forEach { (name, text) ->
            val value = text(this@visibleEntries)?.takeIf { it.isNotEmpty() }
            if (value != null) add(name to value)
        }
    }

@Composable
fun CommentariesDisplay(commentaries: Commentaries, onCopy: (String) -> Unit) {
    var currentSelected by rememberSaveable { mutableStateOf("") }

    val entries = remember(commentaries) { commentaries.visibleEntries() }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(Res.string.commentaries),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(8.dp),
        )

        entries.forEachIndexed { index, (key, value) ->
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

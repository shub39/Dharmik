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
package com.shub39.dharmik.shared.ui.presentation.collections.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shub39.dharmik.shared.core.domain.VerseCardState
import com.shub39.dharmik.shared.ui.presentation.collections.CollectionDetailAction
import com.shub39.dharmik.shared.ui.presentation.collections.CollectionVerseItem
import com.shub39.dharmik.shared.ui.presentation.removeExtraLineBreaks
import com.shub39.dharmik.shared.ui.segmentedListItemShapes
import com.shub39.dharmik.shared.ui.theme.getHindiFont
import com.shub39.dharmik.shared.ui.theme.getSanskritFont
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.cancel
import dharmik.shared.ui.generated.resources.collection
import dharmik.shared.ui.generated.resources.collections_empty
import dharmik.shared.ui.generated.resources.delete
import dharmik.shared.ui.generated.resources.delete_collection
import dharmik.shared.ui.generated.resources.delete_collection_message
import dharmik.shared.ui.generated.resources.edit
import dharmik.shared.ui.generated.resources.edit_note
import dharmik.shared.ui.generated.resources.remove_verse
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal fun LazyListScope.collectionVerseItems(
    verses: List<CollectionVerseItem>,
    verseCardState: VerseCardState,
    fontSize: Float,
    onNavigateToVerses: (chapter: Long, verseNumber: Long) -> Unit,
    onRequestWrite: (() -> Unit) -> Unit,
    onAction: (CollectionDetailAction) -> Unit,
) {
    if (verses.isEmpty()) {
        item { CollectionVersesEmpty() }
        return
    }

    itemsIndexed(items = verses, key = { _, item -> item.id }, contentType = { _, _ -> "verse" }) {
        index,
        item ->
        SegmentedListItem(
            onClick = { onNavigateToVerses(item.chapter, item.verse) },
            shapes = segmentedListItemShapes(index, verses.size),
            colors = ListItemDefaults.colors(containerColor = colorScheme.surfaceContainer),
            content = {
                val text =
                    remember(item.chapter, item.verse, verseCardState) {
                        when (verseCardState) {
                            VerseCardState.ENGLISH -> item.gitaVerse.translations.shriPurohitSwami

                            VerseCardState.HINDI -> item.gitaVerse.translations.swamiTejomayananda

                            VerseCardState.SANSKRIT -> item.gitaVerse.text
                        }.removeExtraLineBreaks()
                    }

                Text(
                    text = text,
                    fontFamily =
                        when (verseCardState) {
                            VerseCardState.ENGLISH,
                            VerseCardState.HINDI -> getHindiFont()
                            VerseCardState.SANSKRIT -> getSanskritFont()
                        },
                    fontSize = fontSize.sp,
                    lineHeight = fontSize.plus(3).sp,
                )
            },
            supportingContent = {
                Column {
                    Text(
                        text = "Chapter ${item.chapter}, Verse ${item.verse}",
                        color = colorScheme.primary,
                    )

                    if (item.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = item.notes, color = colorScheme.onSurfaceVariant)
                    }
                }
            },
            trailingContent = {
                Row {
                    IconButton(
                        onClick = {
                            onRequestWrite { onAction(CollectionDetailAction.EditNotes(item)) }
                        }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.edit),
                            contentDescription = stringResource(Res.string.edit_note),
                        )
                    }

                    IconButton(
                        onClick = {
                            onRequestWrite { onAction(CollectionDetailAction.RemoveVerse(item.id)) }
                        }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.delete),
                            contentDescription = stringResource(Res.string.remove_verse),
                        )
                    }
                }
            },
        )
    }
}

@Composable
internal fun CollectionVersesEmpty() {
    Column(
        modifier = Modifier.heightIn(min = 320.dp).fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier =
                Modifier.size(48.dp)
                    .background(
                        color = colorScheme.primaryContainer,
                        shape = MaterialShapes.Sunny.toShape(),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.collection),
                contentDescription = null,
                tint = colorScheme.onPrimaryContainer,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = stringResource(Res.string.collections_empty), textAlign = TextAlign.Center)
    }
}

@Composable
internal fun CollectionDeleteDialog(onAction: (CollectionDetailAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(CollectionDetailAction.DismissDelete) },
        icon = { Icon(painter = painterResource(Res.drawable.delete), contentDescription = null) },
        title = { Text(text = stringResource(Res.string.delete_collection)) },
        text = { Text(text = stringResource(Res.string.delete_collection_message)) },
        confirmButton = {
            TextButton(onClick = { onAction(CollectionDetailAction.ConfirmDelete) }) {
                Text(text = stringResource(Res.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(CollectionDetailAction.DismissDelete) }) {
                Text(text = stringResource(Res.string.cancel))
            }
        },
    )
}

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
package com.shub39.dharmik.shared.ui.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.core.domain.Changelog
import com.shub39.dharmik.shared.core.domain.VersionEntry
import com.shub39.dharmik.shared.ui.detachedItemShape
import com.shub39.dharmik.shared.ui.endItemShape
import com.shub39.dharmik.shared.ui.leadingItemShape
import com.shub39.dharmik.shared.ui.listItemColors
import com.shub39.dharmik.shared.ui.middleItemShape
import com.shub39.dharmik.shared.ui.presentation.components.LazierColumn
import com.shub39.dharmik.shared.ui.presentation.components.LazierDefaults
import com.shub39.dharmik.shared.ui.presentation.components.pageTopBarScrim
import com.shub39.dharmik.shared.ui.presentation.components.transparentTopAppBarColors
import com.shub39.dharmik.shared.ui.theme.DharmikTheme
import com.shub39.dharmik.shared.ui.theme.getTitleFont
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.arrow_back
import dharmik.shared.ui.generated.resources.changelog
import dharmik.shared.ui.generated.resources.navigate_back
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun Changelog(modifier: Modifier = Modifier, changelog: Changelog, onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = Modifier.pageTopBarScrim(),
                colors = transparentTopAppBarColors(),
                title = {
                    Text(text = stringResource(Res.string.changelog), fontFamily = getTitleFont())
                },
                navigationIcon = {
                    FilledTonalIconButton(onClick = onBack) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.arrow_back),
                            contentDescription = stringResource(Res.string.navigate_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val versionStyle = MaterialTheme.typography.headlineSmall.copy(fontFamily = getTitleFont())

        LazierColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = LazierDefaults.contentPaddingWith(padding),
        ) {
            changelog.forEach { versionEntry ->
                item { Text(text = versionEntry.version, style = versionStyle) }

                item { Spacer(modifier = Modifier.height(8.dp)) }

                itemsIndexed(
                    items = versionEntry.changes,
                    key = { index, _ -> "${versionEntry.version}#$index" },
                    contentType = { _, _ -> "change" },
                ) { index, change ->
                    val shape =
                        when {
                            versionEntry.changes.size == 1 -> detachedItemShape()
                            index == 0 -> leadingItemShape()
                            index == versionEntry.changes.size - 1 -> endItemShape()
                            else -> middleItemShape()
                        }

                    ListItem(
                        colors = listItemColors(),
                        modifier = Modifier.clip(shape),
                        content = { Text(text = change) },
                    )
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Preview
@Composable
private fun ChangelogPreview() {
    DharmikTheme {
        Changelog(
            changelog =
                listOf(
                    VersionEntry(
                        version = "1.0.0",
                        changes = listOf("Initial release", "Added new feature"),
                    ),
                    VersionEntry(
                        version = "1.1.0",
                        changes = listOf("Bug fixes", "Improved performance"),
                    ),
                ),
            onBack = {},
        )
    }
}

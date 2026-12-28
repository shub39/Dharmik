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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.shub39.dharmik.shared.ui.presentation.components.LazierColumn
import com.shub39.dharmik.shared.ui.presentation.components.LazierDefaults
import com.shub39.dharmik.shared.ui.presentation.components.PageFill
import com.shub39.dharmik.shared.ui.presentation.components.pageTopBarScrim
import com.shub39.dharmik.shared.ui.presentation.components.transparentTopAppBarColors
import com.shub39.dharmik.shared.ui.presentation.settings.components.AboutSection
import com.shub39.dharmik.shared.ui.presentation.settings.components.AppearanceSection
import com.shub39.dharmik.shared.ui.presentation.settings.components.AttributionSection
import com.shub39.dharmik.shared.ui.presentation.settings.components.DharmikPlusItem
import com.shub39.dharmik.shared.ui.presentation.settings.components.OfflineAudioItem
import com.shub39.dharmik.shared.ui.theme.getTitleFont
import dharmik.shared.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun Settings(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToChangelog: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateBack: () -> Unit,
) =
    PageFill(modifier = modifier.background(colorScheme.background)) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        val listState = rememberLazyListState()

        Scaffold(
            modifier =
                Modifier.widthIn(max = 700.dp)
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                LargeFlexibleTopAppBar(
                    title = {
                        Text(
                            text = stringResource(Res.string.settings),
                            fontFamily = getTitleFont(),
                        )
                    },
                    navigationIcon = {
                        FilledTonalIconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.arrow_back),
                                contentDescription = stringResource(Res.string.navigate_back),
                            )
                        }
                    },
                    modifier = Modifier.pageTopBarScrim(),
                    colors = transparentTopAppBarColors(),
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { paddingValues ->
            LazierColumn(
                state = listState,
                contentPadding =
                    LazierDefaults.contentPaddingWith(paddingValues, horizontalEdge = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item { DharmikPlusItem(onNavigateToPaywall = onNavigateToPaywall) }

                item { AppearanceSection(state = state, onAction = onAction) }

                item { OfflineAudioItem(state = state, onAction = onAction) }

                item { AttributionSection() }

                item {
                    AboutSection(
                        state = state,
                        onNavigateToAbout = onNavigateToAbout,
                        onNavigateToChangelog = onNavigateToChangelog,
                    )
                }
            }
        }
    }

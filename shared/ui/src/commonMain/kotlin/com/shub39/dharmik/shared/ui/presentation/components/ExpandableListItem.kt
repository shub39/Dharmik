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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dharmik.shared.ui.generated.resources.Res
import dharmik.shared.ui.generated.resources.dropdown
import dharmik.shared.ui.generated.resources.dropup
import org.jetbrains.compose.resources.painterResource

private val HeaderMinHeight = 56.dp
private val ItemPadding = 16.dp

/**
 * A list item whose body is revealed underneath the header with a vertical expand/shrink.
 *
 * The header and the revealed body live in one [Column], so the item's height always follows the
 * animation. `ListItem` cannot do this: it chooses its container height from whether the
 * `supportingContent` slot produced a placeable, which snaps between the one-line and two-line
 * heights instead of collapsing smoothly.
 *
 * @param title header text.
 * @param expanded whether the body is shown.
 * @param onExpandedChange invoked with the requested state when the item is clicked.
 * @param shape clip shape, use `segmentedListItemShapes(index, count).shape` for grouped lists.
 * @param onLongClick optional long press action, only reachable while [expanded] is true.
 * @param content body revealed below the header.
 */
@Composable
fun ExpandableListItem(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val expansionState = remember { MutableTransitionState(expanded) }
    if (expansionState.targetState != expanded) expansionState.targetState = expanded

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .combinedClickable(
                        onClickLabel = if (expanded) "Collapse" else "Expand",
                        onLongClickLabel = onLongClickLabel,
                        onLongClick = onLongClick,
                        onClick = { onExpandedChange(!expanded) },
                    )
        ) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = HeaderMinHeight)
                        .padding(horizontal = ItemPadding, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    painter =
                        painterResource(
                            if (expanded) Res.drawable.dropup else Res.drawable.dropdown
                        ),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visibleState = expansionState,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(start = ItemPadding, end = ItemPadding, bottom = ItemPadding),
                    content = content,
                )
            }
        }
    }
}

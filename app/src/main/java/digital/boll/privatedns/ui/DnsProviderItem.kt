/*
 * Private DNS
 * Copyright (c) 2027 Bolle (changes) - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.privatedns.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import digital.boll.privatedns.datastore.SwipeAction
import androidx.compose.runtime.setValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import digital.boll.privatedns.R
import digital.boll.privatedns.datastore.DnsProvider
import sh.calvin.reorderable.ReorderableCollectionItemScope

@Composable
fun DnsProviderItem(
    dnsProvider: DnsProvider,
    index: Int,
    scope: ReorderableCollectionItemScope,
    first: Boolean,
    isDragging: Boolean,
    onToggle: (checked: Boolean) -> Unit,
    last: Boolean,
    selected: Boolean,
    endOfCard: Boolean,
    protectDraft: Boolean,
    onMove: (Int) -> Unit,
    onEdit: () -> Unit,
    onReorder: () -> Unit,
    onDelete: (index: Int) -> Unit,
    swipeRight: SwipeAction,
    swipeLeft: SwipeAction,
) {
    val hapticFeedback = LocalHapticFeedback.current

    fun swipeTo(action: SwipeAction) = when (action) {
        SwipeAction.Delete -> ({ onDelete(index) }).takeUnless { protectDraft }
        SwipeAction.Edit -> onEdit
        SwipeAction.Toggle -> { -> onToggle(!dnsProvider.enabled) }
        SwipeAction.None -> null
    }
    val background = if (selected) MaterialTheme.colorScheme.secondaryContainer else cardColor()
    val elevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)

    val deleteLabel = stringResource(R.string.delete)
    var menuOpen by remember { mutableStateOf(false) }
    val symbol = symbolOf(dnsProvider.symbol)
    val hasLabel = !dnsProvider.label.isNullOrBlank()

    Surface(
        shadowElevation = elevation,
        shape = cardShape(first, last = endOfCard),
        color = background,
        modifier = Modifier.padding(horizontal = 12.dp).cardSegmentLine(first, last = endOfCard),
    ) {
        SwipeBox(
            toRight = swipeTo(swipeRight)?.let { swipeSide(swipeRight, dnsProvider.enabled, it) },
            toLeft = swipeTo(swipeLeft)?.let { swipeSide(swipeLeft, dnsProvider.enabled, it) },
        ) {
            // Keep the menu outside the row so it does not push the switch aside.
            Box {
            SettingsItem(
                icon = drawableIcon(R.drawable.ic_dns_on),
                title = dnsProvider.label?.takeIf { hasLabel } ?: dnsProvider.hostname,
                summary = if (hasLabel) dnsProvider.hostname else null,
                onClick = onEdit,
                onLongClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    menuOpen = true
                },
                modifier = Modifier
                    .background(background)
                    .lineAbove(!first)
                    .padding(top = if (first && !hasLabel) 1.dp else 0.dp)
                    .semantics {
                        customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDelete(index); true })
                    },
                leading = symbol?.let {
                    {
                        Icon(
                            painter = painterResource(it.drawable),
                            contentDescription = stringResource(R.string.icon),
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                },
            ) {
                if (!first || !last) {
                    Icon(painter = painterResource(R.drawable.ic_drag_handle),
                        contentDescription = stringResource(R.string.drag_to_reorder),
                        modifier = with(scope) {
                            Modifier
                                .size(48.dp)
                                // Runs after the handle has seen the touch and hides it from the row's long press.
                                .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false).consume() } }
                                .draggableHandle(onDragStarted = {
                                    hapticFeedback.performHapticFeedback(
                                        HapticFeedbackType.GestureThresholdActivate)
                                }, onDragStopped = {
                                    onReorder()
                                })
                                .padding(12.dp)
                        },
                        tint = secondaryText())
                }
                Switch(checked = dnsProvider.enabled, onCheckedChange = onToggle)
            }
            Box(Modifier.matchParentSize().wrapContentWidth(Alignment.Start)) {
                AnchoredMenu(menuOpen, { menuOpen = false }, MaterialTheme.colorScheme.background) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit)) },
                        onClick = { menuOpen = false; onEdit() },
                    )
                    if (!first) DropdownMenuItem(
                        text = { Text(stringResource(R.string.move_up)) },
                        onClick = { menuOpen = false; onMove(-1) },
                    )
                    if (!last) DropdownMenuItem(
                        text = { Text(stringResource(R.string.move_down)) },
                        onClick = { menuOpen = false; onMove(1) },
                    )
                    DropdownMenuItem(
                        text = { Text(deleteLabel) },
                        onClick = { menuOpen = false; onDelete(index) },
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun swipeSide(action: SwipeAction, enabled: Boolean, onSwipe: () -> Unit): SwipeSide {
    val delete = action == SwipeAction.Delete
    val (icon, description) = when (action) {
        SwipeAction.Delete -> R.drawable.ic_delete to R.string.delete
        SwipeAction.Edit -> R.drawable.ic_edit to R.string.edit
        else -> if (enabled) R.drawable.ic_toggle_off to R.string.swipe_turn_off else R.drawable.ic_toggle_on to R.string.swipe_turn_on
    }
    return SwipeSide(painterResource(icon), stringResource(description), destructive = delete, removes = delete, onSwipe = onSwipe)
}

/*
 * Private DNS
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import digital.boll.privatedns.R
import digital.boll.privatedns.datastore.SwipeAction

@Composable
fun swipeActionLabel(action: SwipeAction): String = stringResource(
    when (action) {
        SwipeAction.Edit -> R.string.edit
        SwipeAction.Delete -> R.string.delete
        SwipeAction.Toggle -> R.string.swipe_toggle
        SwipeAction.None -> R.string.swipe_none
    }
)

@Composable
fun SwipeActionsRow(right: SwipeAction, left: SwipeAction, onClick: () -> Unit) {
    val value = stringResource(R.string.swipe_summary, swipeActionLabel(right), swipeActionLabel(left))
    SettingsChoice(drawableIcon(R.drawable.ic_chevron_right), stringResource(R.string.swipe), value, onClick = onClick)
}

@Composable
fun SwipeActionsDialog(
    right: SwipeAction,
    left: SwipeAction,
    onConfirm: (right: SwipeAction, left: SwipeAction) -> Unit,
    onDismiss: () -> Unit,
) {
    var toRight by rememberSaveable { mutableStateOf(right) }
    var toLeft by rememberSaveable { mutableStateOf(left) }
    val options = SwipeAction.entries.map { it to swipeActionLabel(it) }
    ChoiceFrame(
        stringResource(R.string.swipe), onDismiss,
        confirm = { TextButton(onClick = { onConfirm(toRight, toLeft); onDismiss() }) { Text(stringResource(R.string.ok)) } },
    ) {
        ChoiceHeading(stringResource(R.string.swipe_to_right))
        options.forEach { (value, label) -> ChoiceOption(value == toRight, { toRight = value }) { SyllableText(label, LocalTextStyle.current) } }
        ChoiceHeading(stringResource(R.string.swipe_to_left), nextGroup = true)
        options.forEach { (value, label) -> ChoiceOption(value == toLeft, { toLeft = value }) { SyllableText(label, LocalTextStyle.current) } }
    }
}

@Composable
private fun ChoiceHeading(title: String, nextGroup: Boolean = false) {
    val side = if (LocalChoiceSheet.current) 16.dp else 0.dp
    Text(
        title,
        Modifier.fillMaxWidth().padding(start = side, end = side, top = if (nextGroup) 24.dp else 0.dp, bottom = 8.dp),
        MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleMedium,
    )
}

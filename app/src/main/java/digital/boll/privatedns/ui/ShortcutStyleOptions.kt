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

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import digital.boll.privatedns.R

@Composable
internal fun ShortcutStyleOptions(graphite: Boolean, onChange: (Boolean) -> Unit) {
    val groupLabel = stringResource(R.string.shortcut_style_label)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp)) {
        Text(stringResource(R.string.shortcut_section_symbols), style = MaterialTheme.typography.bodyLarge)
        SegmentRow(
            labels = listOf(stringResource(R.string.shortcut_style_transparent), stringResource(R.string.shortcut_style_graphite)),
            selected = if (graphite) 1 else 0,
            onSelect = { onChange(it == 1) },
            modifier = Modifier.padding(top = 8.dp).semantics { contentDescription = groupLabel },
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = colors.primaryContainer,
                activeContentColor = colors.onPrimaryContainer,
            ),
        )
    }
}

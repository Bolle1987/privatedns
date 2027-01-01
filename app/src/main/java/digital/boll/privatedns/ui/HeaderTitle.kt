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

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

private const val HeaderTitleShrinkMin = 0.7f

@Composable
internal fun HeaderTitle(title: String, modifier: Modifier = Modifier, fontWeight: FontWeight? = null) {
    val style = LocalTextStyle.current.merge(TextStyle(fontWeight = fontWeight))
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val fitted = remember(title, style, width) {
            val sizes = generateSequence(style.fontSize.value) { it - 0.5f }
                .takeWhile { it >= style.fontSize.value * HeaderTitleShrinkMin }
                .map { style.copy(fontSize = it.sp) }.toList()
            sizes.firstOrNull { measurer.measure(title, it, maxLines = 1, softWrap = false).size.width <= width } ?: sizes.last()
        }
        Text(title, style = fitted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

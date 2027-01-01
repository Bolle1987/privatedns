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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import digital.boll.privatedns.R

class Symbol(val key: String, @DrawableRes val drawable: Int, @StringRes val label: Int)

val symbols = listOf(
    Symbol("shield", R.drawable.ic_symbol_shield, R.string.symbol_shield),
    Symbol("home", R.drawable.ic_symbol_home, R.string.symbol_home),
    Symbol("family", R.drawable.ic_symbol_family, R.string.symbol_family),
    Symbol("world", R.drawable.ic_symbol_world, R.string.symbol_world),
    Symbol("lock", R.drawable.ic_symbol_lock, R.string.symbol_lock),
    Symbol("ads", R.drawable.ic_symbol_ads, R.string.symbol_ads),
    Symbol("server", R.drawable.ic_symbol_server, R.string.symbol_server),
    Symbol("work", R.drawable.ic_symbol_work, R.string.symbol_work),
    Symbol("school", R.drawable.ic_symbol_school, R.string.symbol_school),
    Symbol("child", R.drawable.ic_symbol_child, R.string.symbol_child),
    Symbol("travel", R.drawable.ic_symbol_travel, R.string.symbol_travel),
    Symbol("cafe", R.drawable.ic_symbol_cafe, R.string.symbol_cafe),
    Symbol("wifi", R.drawable.ic_symbol_wifi, R.string.symbol_wifi),
    Symbol("games", R.drawable.ic_symbol_games, R.string.symbol_games),
    Symbol("filter", R.drawable.ic_symbol_filter, R.string.symbol_filter),
    Symbol("privacy", R.drawable.ic_symbol_privacy, R.string.symbol_privacy),
    Symbol("speed", R.drawable.ic_symbol_speed, R.string.symbol_speed),
    Symbol("cloud", R.drawable.ic_symbol_cloud, R.string.symbol_cloud),
    Symbol("router", R.drawable.ic_symbol_router, R.string.symbol_router),
    Symbol("star", R.drawable.ic_symbol_star, R.string.symbol_star),
    Symbol("heart", R.drawable.ic_symbol_heart, R.string.symbol_heart),
)

fun symbolOf(key: String?): Symbol? = key?.let { symbols.firstOrNull { symbol -> symbol.key == it } }

private const val COLUMNS = 4

private val SymbolFontSizeMin = 9.sp

private fun fitLabels(labels: List<String>, room: Int, base: TextStyle, measurer: TextMeasurer): TextStyle {
    val sizes = generateSequence(base.fontSize.value) { it - 0.5f }.takeWhile { it >= SymbolFontSizeMin.value }
    return sizes.map { base.copy(fontSize = it.sp) }.firstOrNull { style ->
        val whole = style.copy(hyphens = Hyphens.None)
        labels.all { label ->
            label.split(' ').all { measurer.measure(it, whole, maxLines = 1, softWrap = false).size.width <= room }
        }
    } ?: base.copy(fontSize = SymbolFontSizeMin)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymbolPickerPage(
    visible: Boolean,
    selectedKey: String?,
    onSelect: (key: String?) -> Unit,
    onBack: () -> Unit,
) {
    FadePage(visible, onBack) {
        Surface(Modifier.fillMaxSize(), color = pageColor()) {
            Scaffold(
                containerColor = pageColor(),
            contentColor = MaterialTheme.colorScheme.onSurface,
                topBar = {
                    TopAppBar(
                        modifier = Modifier.systemGestureExclusion(),
                        navigationIcon = {
                            LabelledIconButton(stringResource(R.string.back), onClick = onBack) {
                                Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
                            }
                        },
                        title = { HeaderTitle(stringResource(R.string.symbols_title)) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = pageColor(),
                            scrolledContainerColor = pageColor(),
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                },
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
                    SettingsGroup {
                        val cells = listOf<Symbol?>(null) + symbols
                        val labels = cells.map { stringResource(it?.label ?: R.string.default_icon) }
                        val base = MaterialTheme.typography.labelSmall
                        val measurer = rememberTextMeasurer()
                        val density = LocalDensity.current
                        BoxWithConstraints(Modifier.fillMaxWidth().padding(8.dp)) {
                            // Minus the 2 dp padding on each side of a cell.
                            val room = constraints.maxWidth / COLUMNS - with(density) { 4.dp.roundToPx() }
                            val labelStyle = remember(labels, room, base) { fitLabels(labels, room, base, measurer) }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                cells.zip(labels).chunked(COLUMNS).forEach { rowCells ->
                                    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
                                        rowCells.forEach { (symbol, label) ->
                                            SymbolCell(
                                                drawable = symbol?.drawable ?: R.drawable.ic_dns_on,
                                                label = label,
                                                style = labelStyle,
                                                selected = symbol?.key == selectedKey,
                                                onClick = { onSelect(symbol?.key) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        repeat(COLUMNS - rowCells.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SymbolCell(drawable: Int, label: String, style: TextStyle, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryContainer else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painterResource(drawable), contentDescription = null, Modifier.size(28.dp),
            tint = if (selected) colors.onPrimaryContainer else colors.onSurface,
        )
        SyllableText(
            label, style = style, textAlign = TextAlign.Center,
            color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        )
    }
}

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

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.privatedns.R
import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.shortcut.LauncherActions
import digital.boll.privatedns.shortcut.ShortcutSelection
import digital.boll.privatedns.ui.theme.PrivateDnsTheme
import digital.boll.privatedns.viewmodel.AppShortcutsViewModel

internal class ShortcutDraft(saved: ShortcutSelection, private val maximum: Int) {
    var value by mutableStateOf(saved.normalized(saved.order, maximum))
        private set
    private var edited = false

    fun accept(saved: ShortcutSelection) {
        if (edited && saved != value) return
        edited = false
        value = saved.normalized(saved.order, maximum)
    }

    fun toggle(id: String, checked: Boolean) {
        edit(value.toggle(id, checked, maximum))
    }

    fun move(id: String, to: Int) {
        edit(value.move(id, to))
    }

    private fun edit(next: ShortcutSelection) {
        if (next == value) return
        value = next
        edited = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShortcutsScreen(viewModel: AppShortcutsViewModel, onBack: () -> Unit) {
    val launcher = viewModel.launcher.collectAsStateWithLifecycle().value ?: return
    val saved = launcher.selection
    val labels = shortcutLabels(launcher.providers)
    val pinSupported = viewModel.pinShortcutSupported
    val graphite by viewModel.graphite.collectAsStateWithLifecycle()
    val maximum = viewModel.maximum
    val draft = remember(launcher.providers, maximum) { ShortcutDraft(saved, maximum) }
    LaunchedEffect(draft, saved) { draft.accept(saved) }
    fun save() = viewModel.saveSelection(draft.value)
    val state = rememberLazyListState()
    PrivateDnsTheme {
        CompositionLocalProvider(LocalRowStyle provides rowStyle(list = false)) {
            Scaffold(
                containerColor = pageColor(),
                contentColor = MaterialTheme.colorScheme.onSurface,
                topBar = {
                    TopAppBar(
                        modifier = Modifier.systemGestureExclusion(),
                        title = { HeaderTitle(stringResource(R.string.launcher_shortcuts_title)) },
                        navigationIcon = { LabelledIconButton(stringResource(R.string.back), onClick = onBack) {
                            Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
                        } },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = pageColor(), titleContentColor = MaterialTheme.colorScheme.onSurface),
                    )
                },
            ) { padding ->
                LazyColumn(state = state, modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                    contentPadding = PaddingValues(bottom = 24.dp)) {
                    item(key = "shortcut-style") {
                        SettingsGroup { ShortcutStyleOptions(graphite, viewModel::setGraphite) }
                    }
                    item(key = "shortcut-entries") {
                        SettingsGroup {
                            Column {
                                Text(stringResource(R.string.shortcut_section_entries),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                                val pinLabel = stringResource(R.string.pin_to_home)
                                ToggleOrderList(
                                    draft.value.order,
                                    modifier = Modifier.padding(bottom = 6.dp),
                                    label = { labels[it] ?: it },
                                    checked = { it in draft.value.enabled },
                                    onCheckedChange = { id, checked -> draft.toggle(id, checked); save() },
                                    onMove = draft::move,
                                    selectable = { it in draft.value.enabled || draft.value.enabled.size < maximum },
                                    onMoveEnd = { save() },
                                    minHeight = ToggleOrderPageRow,
                                    start = 16.dp,
                                    row = { Modifier.lineAbove(it > 0) },
                                    extra = { id ->
                                        if (pinSupported && id != LauncherActions.SETTINGS) {
                                            LabelledIconButton("$pinLabel: ${labels[id] ?: id}", onClick = { viewModel.pin(id) }) {
                                                Icon(painterResource(R.drawable.ic_pin_to_home), "$pinLabel: ${labels[id] ?: id}")
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                    item(key = "shortcut-hint") {
                        if (draft.value.order.size > 4) SettingsHint(stringResource(R.string.shortcut_maximum_hint))
                        SettingsHint(stringResource(R.string.launcher_shortcuts_hint))
                    }
                }
            }
        }
    }
}

@Composable
private fun shortcutLabels(providers: List<DnsProvider>): Map<String, String> {
    val settings = stringResource(R.string.system_settings_entry)
    val off = stringResource(R.string.dns_off)
    val auto = stringResource(R.string.dns_auto)
    val toggle = stringResource(R.string.dns_toggle)
    return remember(providers, settings, off, auto, toggle) {
        buildMap {
            put(LauncherActions.SETTINGS, settings)
            put(LauncherActions.OFF, off)
            put(LauncherActions.AUTO, auto)
            put(LauncherActions.TOGGLE, toggle)
            providers.forEach {
                put(LauncherActions.provider(it.id), it.label?.takeIf(String::isNotBlank) ?: it.hostname)
            }
        }
    }
}

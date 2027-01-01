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

package digital.boll.privatedns.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.privatedns.shortcut.ShortcutSelection
import digital.boll.privatedns.shortcut.LauncherActions
import digital.boll.privatedns.datastore.PreferenceKeys
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.shortcut.ShortcutManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AppShortcutsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val shortcutManager: ShortcutManager,
) : ViewModel() {
    val launcher = settingsRepository.getLauncherDataFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val pinShortcutSupported
        get() = shortcutManager.pinShortcutSupported

    val graphite = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.SHORTCUT_GRAPHITE)
    val maximum: Int get() = shortcutManager.maximum

    fun setGraphite(graphite: Boolean) {
        viewModelScope.launch { settingsRepository.updateShortcutGraphite(graphite); shortcutManager.updateShortcuts() }
    }

    fun saveSelection(value: ShortcutSelection) {
        viewModelScope.launch {
            settingsRepository.updateLauncherSelection(value.normalized(value.order, maximum))
            shortcutManager.updateShortcuts()
        }
    }

    fun pin(id: String) {
        when (id) {
            LauncherActions.OFF -> pinDnsOffShortcut()
            LauncherActions.AUTO -> pinDnsAutoShortcut()
            LauncherActions.TOGGLE -> pinDnsToggleShortcut()
            else -> launcher.value?.providers?.firstOrNull { LauncherActions.provider(it.id) == id }?.let { provider ->
                viewModelScope.launch { shortcutManager.pinShortcut(provider) }
            }
        }
    }

    fun pinDnsOffShortcut() {
        viewModelScope.launch { shortcutManager.pinDnsOffShortcut() }
    }

    fun pinDnsAutoShortcut() {
        viewModelScope.launch { shortcutManager.pinDnsAutoShortcut() }
    }

    fun pinDnsToggleShortcut() {
        viewModelScope.launch { shortcutManager.pinDnsToggleShortcut() }
    }
}

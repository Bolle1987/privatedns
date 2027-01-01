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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.util.PrivateDns
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@HiltViewModel
class SelectDnsViewModel @Inject constructor(
    private val privateDns: PrivateDns,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    var dnsConfigs by mutableStateOf<List<DnsConfiguration>?>(null)
        private set

    var currentConfig by mutableStateOf<DnsConfiguration?>(null)
        private set

    init {
        privateDns.changes.onEach { currentConfig = it }.launchIn(viewModelScope)
        settingsRepository.getEnabledDnsConfigurationsFlow()
            .onEach {
                dnsConfigs = it
            }
            .launchIn(viewModelScope)
    }

    fun hasPermission(): Boolean {
        return privateDns.hasPermission()
    }

    fun refreshDnsState() {
        currentConfig = privateDns.getCurrentDnsConfig(emptyList())
    }

    fun selectDns(dnsConfig: DnsConfiguration): Boolean {
        if (!hasPermission()) return false
        privateDns.setDnsConfig(dnsConfig)
        return true
    }
}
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

package digital.boll.privatedns.service

import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import digital.boll.privatedns.PrivateDnsApplication
import digital.boll.privatedns.R
import digital.boll.privatedns.activity.MainActivity
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.util.PrivateDns
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PrivateDnsTileService : TileService() {
    private val mainScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    @Inject lateinit var privateDns: PrivateDns
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var tileInfoUpdater: TileInfoUpdater

    private val allDnsConfigsFlow = MutableSharedFlow<List<DnsConfiguration>>(replay = 1)
    private val enabledDnsConfigsFlow = MutableSharedFlow<List<DnsConfiguration>>(replay = 1)
    private var updateTileJob: Job? = null

    override fun onCreate() {
        super.onCreate()

        combine(
            settingsRepository.getDnsOffToggleFlow(),
            settingsRepository.getDnsAutoToggleFlow(),
            settingsRepository.getDnsProvidersFlow(),
        ) { dnsOffToggle, dnsAutoToggle, dnsProviders ->
            val all = mutableListOf<DnsConfiguration>()
            val enabled = mutableListOf<DnsConfiguration>()

            all += DnsConfiguration.Off
            if (dnsOffToggle) {
                enabled += DnsConfiguration.Off
            }

            all += DnsConfiguration.Auto
            if (dnsAutoToggle) {
                enabled += DnsConfiguration.Auto
            }

            dnsProviders.forEach {
                val config = DnsConfiguration.On(it.hostname, it.label, it.symbol)
                all += config
                if (it.enabled) {
                    enabled += config
                }
            }
            all to enabled
        }
        .onEach { (all, enabled) ->
            allDnsConfigsFlow.emit(all)
            enabledDnsConfigsFlow.emit(enabled)
        }
        .launchIn(mainScope)
    }

    override fun onDestroy() {
        mainScope.cancel()
        super.onDestroy()
    }

    override fun onStartListening() {
        super.onStartListening()

        val tile = this.qsTile ?: return

        mainScope.launch {
            val resolvedDnsConfig = privateDns.getCurrentDnsConfig(allDnsConfigsFlow.first())
            updateTile(tile, resolvedDnsConfig)
        }
    }

    override fun onClick() {
        mainScope.launch {
            val requireTileUnlock = settingsRepository.getRequireTileUnlock()
            val configs = enabledDnsConfigsFlow.first()
            if (!requireTileUnlock || !isSecure || !isLocked) {
                toggle(configs)
            } else {
                unlockAndRun {
                    mainScope.launch {
                        toggle(enabledDnsConfigsFlow.first())
                    }
                }
            }
        }
    }

    private fun toggle(configs: List<DnsConfiguration>) {
        if (!privateDns.hasPermission()) {
            openAppWithNoPermissionMessage()
            return
        }

        val nextConfig = privateDns.getNextDnsConfig(configs)
        if (nextConfig == null) {
            (application as? PrivateDnsApplication)?.showToast(getString(R.string.toast_nothing_to_switch))
            return
        }
        privateDns.setDnsConfig(nextConfig)

        val tile = this.qsTile ?: return

        updateTile(tile, nextConfig)
    }

    private fun updateTile(tile: Tile, dnsConfiguration: DnsConfiguration) {
        updateTileJob?.cancel()
        updateTileJob = mainScope.launch {
            tileInfoUpdater.update(tile, dnsConfiguration)
        }
    }

    private fun openAppWithNoPermissionMessage() {
        val intent = MainActivity.getIntent(this, noPermission = true)
        val pendingIntent = PendingIntentActivityWrapper(this, R.id.start_main_activity_request_code,
            intent, FLAG_UPDATE_CURRENT, false)
        TileServiceCompat.startActivityAndCollapse(this, pendingIntent)
    }
}
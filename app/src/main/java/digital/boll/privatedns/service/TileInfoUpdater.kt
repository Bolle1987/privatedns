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

import android.content.Context
import android.os.Build
import android.os.SystemProperties
import android.service.quicksettings.Tile
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.util.TileInfo
import digital.boll.privatedns.util.TileInfoFactory
import kotlinx.coroutines.delay
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

interface TileInfoUpdater {
    suspend fun update(tile: Tile, dnsConfiguration: DnsConfiguration)
}

class DefaultTileInfoUpdater(
    context: Context,
    private val settingsRepository: SettingsRepository,
) : TileInfoUpdater {
    private val tileInfoFactory = TileInfoFactory(context)

    internal suspend fun createTileInfo(dnsConfiguration: DnsConfiguration): TileInfo {
        return tileInfoFactory.create(
            dnsConfiguration = dnsConfiguration,
            showInTileTitle = settingsRepository.getShowInTileTitle(),
            dnsAutoAsInactiveTile = settingsRepository.getDnsAutoAsInactiveTile(),
        )
    }

    override suspend fun update(tile: Tile, dnsConfiguration: DnsConfiguration) {
        val tileInfo = createTileInfo(dnsConfiguration)
        update(tile, tileInfo)
    }

    internal fun update(tile: Tile, tileInfo: TileInfo) {
        Timber.d("Updating tile: %s", tileInfo)

        tile.state = tileInfo.state
        tile.stateDescription = tileInfo.stateDescription
        tile.label = tileInfo.label
        tile.subtitle = tileInfo.subtitle
        tile.icon = tileInfo.icon
        tile.contentDescription = tileInfo.contentDescription
        tile.updateTile()
    }
}

/**
 * Works around the tile icon not updating when switching from auto to on or
 * from one DNS to another. Samsung devices on One UI 8.5 appear to skip the
 * icon update when the tile state does not change.
 */
class SamsungTileInfoUpdater(
    private val defaultTileInfoUpdater: DefaultTileInfoUpdater
) : TileInfoUpdater {
    private var currentDnsConfig: DnsConfiguration? = null

    override suspend fun update(tile: Tile, dnsConfiguration: DnsConfiguration) {
        val tileInfo = defaultTileInfoUpdater.createTileInfo(dnsConfiguration)
        if (currentDnsConfig != null && currentDnsConfig != dnsConfiguration) {
            if (tile.state == tileInfo.state) {
                Timber.d("Inverting tile state")
                tile.state = invertState(tileInfo.state)
                tile.updateTile()
            }

            delay(50.milliseconds)
        }
        currentDnsConfig = dnsConfiguration
        defaultTileInfoUpdater.update(tile, tileInfo)
    }

    private fun invertState(state: Int): Int {
        return when (state) {
            Tile.STATE_INACTIVE -> Tile.STATE_ACTIVE
            Tile.STATE_ACTIVE -> Tile.STATE_INACTIVE
            else -> state
        }
    }

    companion object {
        private const val ONE_UI_8_5 = 80500

        fun isApplicable(): Boolean {
            return Build.MANUFACTURER.equals("samsung", ignoreCase = true) &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA &&
                    getOneUiVersion() == ONE_UI_8_5
        }

        private fun getOneUiVersion(): Int {
            return runCatching { SystemProperties.getInt("ro.build.version.oneui", 0) }
                .onFailure { Timber.e(it) }
                .getOrDefault(0)
        }
    }
}

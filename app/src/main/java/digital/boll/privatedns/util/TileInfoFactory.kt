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

package digital.boll.privatedns.util

import android.content.Context
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import digital.boll.privatedns.R
import digital.boll.privatedns.ui.symbolOf

class TileInfoFactory(
    private val context: Context,
) {
    fun create(
        dnsConfiguration: DnsConfiguration,
        showInTileTitle: Boolean,
        dnsAutoAsInactiveTile: Boolean,
    ): TileInfo {
        val dnsMode = dnsConfiguration.mode
        val displayLabel = when (dnsConfiguration) {
            is DnsConfiguration.On -> {
                dnsConfiguration.label.takeUnless(String?::isNullOrBlank)
                    ?: dnsConfiguration.hostname.takeIf(String::isNotBlank)
            }
            else -> null
        } ?: context.getString(dnsMode.labelResId)

        val label: String
        val subtitle: String?
        if (showInTileTitle) {
            label = displayLabel
            subtitle = if (dnsConfiguration is DnsConfiguration.On && !dnsConfiguration.label.isNullOrBlank()) {
                dnsConfiguration.hostname
            } else {
                null
            }
        } else {
            label = context.getString(R.string.tile_name)
            subtitle = displayLabel
        }

        val state = if (dnsConfiguration is DnsConfiguration.Auto && dnsAutoAsInactiveTile) {
            Tile.STATE_INACTIVE
        } else {
            dnsMode.tileState
        }

        val icon = toIcon(dnsConfiguration)

        return TileInfo(
            label = label,
            subtitle = subtitle,
            state = state,
            stateDescription = displayLabel,
            icon = icon,
            contentDescription = context.getString(R.string.tile_name),
        )
    }

    private fun toIcon(dnsConfiguration: DnsConfiguration): Icon {
        val symbol = (dnsConfiguration as? DnsConfiguration.On)?.let { symbolOf(it.symbol) }
        return Icon.createWithResource(context, symbol?.drawable ?: dnsConfiguration.mode.iconResId)
    }
}

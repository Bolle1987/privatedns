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

package digital.boll.privatedns.activity

import digital.boll.privatedns.R
import digital.boll.privatedns.shortcut.ShortcutBuilder
import digital.boll.privatedns.util.DnsConfiguration
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first

@AndroidEntryPoint
class DnsOnActivity : DnsShortcutActivity() {
    private val specificHostname: String? by lazy {
        runCatching { intent?.getStringExtra(ShortcutBuilder.EXTRA_HOSTNAME) }.getOrNull()
    }

    override suspend fun getDnsConfig(): DnsConfiguration? {
        val hostname = specificHostname
        if (hostname != null) {
            // A shortcut for one provider works even if the provider is not selected for the tile.
            return settingsRepository.getDnsProviders()
                .firstOrNull { it.hostname.equals(hostname.trim(), ignoreCase = true) }
                ?.let { DnsConfiguration.On(it.hostname, it.label, it.symbol) }
        }

        val configs = settingsRepository.getEnabledDnsProvidersFlow().first()
            .map { DnsConfiguration.On(it.hostname, it.label, it.symbol) }
            .toList()
        return privateDns.getNextDnsConfig(configs)
    }

    override fun getNoDnsConfigMessage(): String {
        val hostname = specificHostname ?: return getString(R.string.toast_no_provider_selected)
        return getString(R.string.toast_unknown_provider, hostname)
    }
}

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

package digital.boll.privatedns.backup

import digital.boll.privatedns.util.HostnameValidator
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class DnsProviderSnapshot(
    val hostname: String,
    val label: String? = null,
    val enabled: Boolean,
    val symbol: String? = null,
) {
    companion object {
        fun read(provider: JsonObject): DnsProviderSnapshot? {
            val hostname = provider.text("hostname")?.let(HostnameValidator::normalize) ?: return null
            return DnsProviderSnapshot(hostname, provider.text("label"), provider.bool("enabled") ?: true, provider.text("symbol"))
        }
    }
}

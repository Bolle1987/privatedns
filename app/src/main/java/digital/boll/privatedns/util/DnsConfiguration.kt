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

sealed class DnsConfiguration {
    abstract val mode: DnsMode

    object Off : DnsConfiguration() {
        override val mode = DnsMode.Off
    }

    object Auto : DnsConfiguration() {
        override val mode = DnsMode.Auto
    }

    data class On(val hostname: String, val label: String?, val symbol: String?) : DnsConfiguration() {
        override val mode = DnsMode.On
    }
}

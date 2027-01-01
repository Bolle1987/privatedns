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

package digital.boll.privatedns.util

import java.net.IDN
import java.util.Locale

sealed interface HostnameCheck {
    data class Valid(val hostname: String) : HostnameCheck
    data object Invalid : HostnameCheck
    data object IpAddress : HostnameCheck
}

/** Android refuses IP addresses as Private DNS hostname, so they are reported separately. */
object HostnameValidator {
    private const val MAX_LENGTH = 253
    private val labelRegex = "^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$".toRegex()
    private val tldRegex = "^([a-z]{2,}|xn--[a-z0-9-]+)$".toRegex()
    private val ipv4Regex = "^[0-9]{1,3}(\\.[0-9]{1,3}){3}$".toRegex()

    fun check(input: String): HostnameCheck {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return HostnameCheck.Invalid
        if (trimmed.contains(':') && trimmed.all { it.isHexDigit() || it == ':' || it == '.' }) {
            return HostnameCheck.IpAddress
        }

        val ascii = if (trimmed.all { it.code < 0x80 }) {
            trimmed
        } else {
            runCatching { IDN.toASCII(trimmed, 0) }.getOrNull() ?: return HostnameCheck.Invalid
        }
        val hostname = ascii.lowercase(Locale.ROOT)

        if (ipv4Regex.matches(hostname)) return HostnameCheck.IpAddress
        if (hostname.length > MAX_LENGTH) return HostnameCheck.Invalid
        val labels = hostname.split('.')
        if (!labels.all { labelRegex.matches(it) }) return HostnameCheck.Invalid
        if (labels.size < 2 || !tldRegex.matches(labels.last())) return HostnameCheck.Invalid

        return HostnameCheck.Valid(hostname)
    }

    fun normalize(input: String): String? {
        return (check(input) as? HostnameCheck.Valid)?.hostname
    }

    private fun Char.isHexDigit(): Boolean {
        return this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
    }
}

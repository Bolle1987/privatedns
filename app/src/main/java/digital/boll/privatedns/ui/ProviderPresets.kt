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

package digital.boll.privatedns.ui

class ProviderPreset(val name: String, val hostname: String)

val providerPresets = listOf(
    ProviderPreset("Cloudflare", "one.one.one.one"),
    ProviderPreset("Cloudflare Family", "family.cloudflare-dns.com"),
    ProviderPreset("Cloudflare Security", "security.cloudflare-dns.com"),
    ProviderPreset("Google", "dns.google"),
    ProviderPreset("Quad9", "dns.quad9.net"),
    ProviderPreset("NextDNS", "dns.nextdns.io"),
    ProviderPreset("AdGuard", "dns.adguard-dns.com"),
    ProviderPreset("AdGuard Family", "family.adguard-dns.com"),
    ProviderPreset("OpenDNS", "dns.opendns.com"),
    ProviderPreset("OpenDNS FamilyShield", "familyshield.opendns.com"),
)

fun availablePresets(existingHostnames: Collection<String>): List<ProviderPreset> {
    val existing = existingHostnames.map { it.lowercase() }.toSet()
    return providerPresets.filter { it.hostname !in existing }
}

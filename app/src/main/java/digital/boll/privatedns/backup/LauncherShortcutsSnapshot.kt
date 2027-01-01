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

package digital.boll.privatedns.backup

import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.datastore.PreferenceKeys
import digital.boll.privatedns.shortcut.LauncherActions
import digital.boll.privatedns.util.HostnameValidator
import digital.boll.privatedns.shortcut.ShortcutSelection
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Entries are hostnames, not provider IDs, which differ between installations. */
@Serializable
data class LauncherShortcutsSnapshot(val order: List<String>, val enabled: List<String>) {
    fun restore(providers: List<DnsProvider>): ShortcutSelection {
        val ids = providers.associate { portableProviderId(it.hostname) to LauncherActions.provider(it.id) }
        fun toLocalId(id: String) = if (id in LauncherActions.baseOrder) id else ids[id]
        val available = LauncherActions.baseOrder + providers.map { LauncherActions.provider(it.id) }
        return ShortcutSelection(order.mapNotNull(::toLocalId), enabled.mapNotNull(::toLocalId).toSet()).normalized(available, 4)
    }

    companion object {
        private const val PROVIDER_PREFIX = "provider:"
        private fun portableProviderId(hostname: String) = PROVIDER_PREFIX + hostname.lowercase(java.util.Locale.ROOT)
        private fun isPortableProviderId(id: String) = id.startsWith(PROVIDER_PREFIX) &&
            HostnameValidator.normalize(id.removePrefix(PROVIDER_PREFIX))?.let(::portableProviderId) == id

        val default get() = LauncherShortcutsSnapshot(LauncherActions.baseOrder, PreferenceKeys.ENABLED_SHORTCUTS.defaultValue.split('|'))

        fun read(shortcuts: JsonObject): LauncherShortcutsSnapshot? {
            val order = shortcuts.ids("order") { it in LauncherActions.baseOrder || isPortableProviderId(it) }
            val available = (order.orEmpty() + LauncherActions.baseOrder).distinct()
            val enabled = shortcuts.ids("enabled") { it in available }
            if (order == null && enabled == null) return null
            val clean = ShortcutSelection(available, (enabled ?: default.enabled).toSet()).normalized(available, 4)
            return LauncherShortcutsSnapshot(clean.order, clean.activeIds(4))
        }

        private fun JsonObject.ids(key: String, valid: (String) -> Boolean): List<String>? {
            val array = this[key] as? JsonArray ?: return null
            val known = array.mapNotNull { (it as? JsonPrimitive)?.takeIf { value -> value.isString && valid(value.content) }?.content }
            return known.takeIf { it.isNotEmpty() || array.isEmpty() }
        }

        fun create(selection: ShortcutSelection, providers: List<DnsProvider>): LauncherShortcutsSnapshot {
            val hosts = providers.associate { LauncherActions.provider(it.id) to portableProviderId(it.hostname) }
            val available = LauncherActions.baseOrder + providers.map { LauncherActions.provider(it.id) }
            val clean = selection.normalized(available, 4)
            fun toPortableId(id: String) = hosts[id] ?: id
            return LauncherShortcutsSnapshot(clean.order.map(::toPortableId), clean.activeIds(4).map(::toPortableId))
        }
    }
}

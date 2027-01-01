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

import digital.boll.privatedns.datastore.SwipeAction
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

enum class BackupPart { PROVIDERS, SETTINGS, SHORTCUTS }

@Serializable
data class SettingsSnapshotV1(
    val dnsOffToggle: Boolean? = null,
    val dnsAutoToggle: Boolean? = null,
    val requireTileUnlock: Boolean? = null,
    val showInTileTitle: Boolean? = null,
    val dnsAutoAsInactiveTile: Boolean? = null,
    val swipeRight: String? = null,
    val swipeLeft: String? = null,
    val showShortcutToast: Boolean? = null,
    val allowOtherApps: Boolean? = null,
    val shortcutGraphite: Boolean? = null,
    val launcherShortcuts: LauncherShortcutsSnapshot? = null,
    val dnsProviders: List<DnsProviderSnapshot>? = null,
    @Transient val droppedProviders: Int = 0,
) {
    val parts: Set<BackupPart>
        get() = buildSet {
            if (dnsProviders != null) add(BackupPart.PROVIDERS)
            if (listOf(dnsOffToggle, dnsAutoToggle, requireTileUnlock, showInTileTitle, dnsAutoAsInactiveTile, swipeRight, swipeLeft,
                    showShortcutToast, allowOtherApps).any { it != null }) add(BackupPart.SETTINGS)
            if (launcherShortcuts != null || shortcutGraphite != null) add(BackupPart.SHORTCUTS)
        }

    companion object {
        fun read(settings: JsonObject): SettingsSnapshotV1 {
            val providers = settings["dnsProviders"] as? JsonArray
            val read = providers?.let { array ->
                array.mapNotNull { (it as? JsonObject)?.let(DnsProviderSnapshot::read) }
                    .distinctBy { it.hostname }.takeIf { it.isNotEmpty() || array.isEmpty() }
            }
            val swipeKeys = SwipeAction.entries.map { it.key }
            return SettingsSnapshotV1(
                dnsOffToggle = settings.bool("dnsOffToggle"),
                dnsAutoToggle = settings.bool("dnsAutoToggle"),
                requireTileUnlock = settings.bool("requireTileUnlock"),
                showInTileTitle = settings.bool("showInTileTitle"),
                dnsAutoAsInactiveTile = settings.bool("dnsAutoAsInactiveTile"),
                swipeRight = settings.text("swipeRight")?.takeIf { it in swipeKeys },
                swipeLeft = settings.text("swipeLeft")?.takeIf { it in swipeKeys },
                showShortcutToast = settings.bool("showShortcutToast"),
                allowOtherApps = settings.bool("allowOtherApps"),
                shortcutGraphite = settings.bool("shortcutGraphite"),
                launcherShortcuts = (settings["launcherShortcuts"] as? JsonObject)?.let(LauncherShortcutsSnapshot::read),
                dnsProviders = read,
                droppedProviders = providers.orEmpty().size - read.orEmpty().size,
            )
        }
    }
}

internal fun JsonObject.bool(key: String): Boolean? = (get(key) as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull

internal fun JsonObject.text(key: String): String? = (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content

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

package digital.boll.privatedns.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import digital.boll.privatedns.shortcut.LauncherActions

object PreferenceKeys {
    val DNS_OFF_TOGGLE = PreferenceKey(booleanPreferencesKey("dns_off_toggle"), true)
    val DNS_AUTO_TOGGLE = PreferenceKey(booleanPreferencesKey("dns_auto_toggle"), true)
    val REQUIRE_TILE_UNLOCK = PreferenceKey(booleanPreferencesKey("require_tile_unlock"), true)
    val DNS_PROVIDERS = PreferenceKey(stringPreferencesKey("dns_providers"), "[]")
    val ID_SEQUENCE = PreferenceKey(longPreferencesKey("id_sequence"), 0)
    val SHOW_IN_TILE_TITLE = PreferenceKey(booleanPreferencesKey("show_in_tile_title"), true)
    val DNS_AUTO_AS_INACTIVE_TILE = PreferenceKey(booleanPreferencesKey("dns_auto_as_inactive_tile"), true)
    val SHORTCUT_GRAPHITE = PreferenceKey(booleanPreferencesKey("shortcut_graphite"), true)
    val SHORTCUT_ORDER = PreferenceKey(stringPreferencesKey("shortcut_order"), LauncherActions.baseOrder.joinToString("|"))
    val ENABLED_SHORTCUTS = PreferenceKey(stringPreferencesKey("enabled_shortcuts"), LauncherActions.SETTINGS)
    val SHOW_SHORTCUT_TOAST = PreferenceKey(booleanPreferencesKey("show_shortcut_toast"), true)
    val ALLOW_OTHER_APPS = PreferenceKey(booleanPreferencesKey("allow_other_apps"), true)
    val SWIPE_RIGHT = PreferenceKey(stringPreferencesKey("swipe_right"), "delete")
    val SWIPE_LEFT = PreferenceKey(stringPreferencesKey("swipe_left"), "edit")
    val SHORTCUT_TOKEN = PreferenceKey(stringPreferencesKey("shortcut_token"), "")
}

class PreferenceKey<T>(
    val key: Preferences.Key<T>,
    val defaultValue: T,
)
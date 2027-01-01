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

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.Preferences
import digital.boll.privatedns.util.HostnameValidator
import digital.boll.privatedns.util.PrivateDns
import kotlinx.serialization.json.Json

class FirstStart(
    private val context: Context,
    private val json: Json,
) : DataMigration<Preferences> {
    override suspend fun cleanUp() {
    }

    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        !currentData.contains(PreferenceKeys.DNS_PROVIDERS.key)

    override suspend fun migrate(currentData: Preferences): Preferences {
        val prefs = currentData.toMutablePreferences()
        val providers = PrivateDns.getHostname(context.contentResolver)
            ?.let { HostnameValidator.normalize(it) }
            ?.let { listOf(DnsProvider(id = IdGenerator.getNextId(prefs), hostname = it)) }
            .orEmpty()
        prefs[PreferenceKeys.DNS_PROVIDERS.key] = json.encodeToString(providers)
        return prefs.toPreferences()
    }
}
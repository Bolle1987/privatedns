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

package digital.boll.privatedns.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import digital.boll.privatedns.shortcut.ShortcutSelection
import digital.boll.privatedns.shortcut.LauncherActions
import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.datastore.IdGenerator
import digital.boll.privatedns.datastore.PreferenceKey
import digital.boll.privatedns.datastore.PreferenceKeys
import digital.boll.privatedns.datastore.get
import digital.boll.privatedns.datastore.update
import digital.boll.privatedns.hilt.ComputeDispatcher
import digital.boll.privatedns.shortcut.ShortcutToken
import digital.boll.privatedns.util.DnsConfiguration
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import timber.log.Timber

data class LauncherData(val providers: List<DnsProvider>, val selection: ShortcutSelection)

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
    @ComputeDispatcher private val computeDispatcher: CoroutineDispatcher,
) {
    suspend fun getShortcutGraphite(): Boolean = dataStore.get(PreferenceKeys.SHORTCUT_GRAPHITE)
    suspend fun updateShortcutGraphite(graphite: Boolean) = update(PreferenceKeys.SHORTCUT_GRAPHITE, graphite)

    suspend fun getNextId(): Long {
        return IdGenerator.getNextId(dataStore)
    }

    private fun <T> getFlow(pref: PreferenceKey<T>): Flow<T> {
        return dataStore.data
            .map { it.get(pref) }
            .distinctUntilChanged()
    }

    fun <T> getStateFlow(
        coroutineScope: CoroutineScope,
        pref: PreferenceKey<T>,
    ): StateFlow<T> {
        return getFlow(pref)
            .stateIn(
                scope = coroutineScope,
                started = SharingStarted.Eagerly,
                initialValue = pref.defaultValue,
            )
    }

    private suspend fun <T> update(pref: PreferenceKey<T>, value: T) {
        dataStore.update(pref, value)
    }

    fun getDnsOffToggleFlow(): Flow<Boolean> {
        return getFlow(PreferenceKeys.DNS_OFF_TOGGLE)
    }

    suspend fun getDnsOffToggle(): Boolean {
        return dataStore.get(PreferenceKeys.DNS_OFF_TOGGLE)
    }

    suspend fun updateDnsOffToggle(value: Boolean) {
        return update(PreferenceKeys.DNS_OFF_TOGGLE, value)
    }

    fun getDnsAutoToggleFlow(): Flow<Boolean> {
        return getFlow(PreferenceKeys.DNS_AUTO_TOGGLE)
    }

    suspend fun getDnsAutoToggle(): Boolean {
        return dataStore.get(PreferenceKeys.DNS_AUTO_TOGGLE)
    }

    suspend fun updateDnsAutoToggle(value: Boolean) {
        return update(PreferenceKeys.DNS_AUTO_TOGGLE, value)
    }

    suspend fun getRequireTileUnlock(): Boolean {
        return dataStore.get(PreferenceKeys.REQUIRE_TILE_UNLOCK)
    }

    suspend fun updateRequireTileUnlock(value: Boolean) {
        return update(PreferenceKeys.REQUIRE_TILE_UNLOCK, value)
    }

    suspend fun getSwipeRight(): String {
        return dataStore.get(PreferenceKeys.SWIPE_RIGHT)
    }

    suspend fun updateSwipeRight(value: String) {
        return update(PreferenceKeys.SWIPE_RIGHT, value)
    }

    suspend fun getSwipeLeft(): String {
        return dataStore.get(PreferenceKeys.SWIPE_LEFT)
    }

    suspend fun updateSwipeLeft(value: String) {
        return update(PreferenceKeys.SWIPE_LEFT, value)
    }

    suspend fun getShowInTileTitle(): Boolean {
        return dataStore.get(PreferenceKeys.SHOW_IN_TILE_TITLE)
    }

    suspend fun updateShowInTileTitle(value: Boolean) {
        return update(PreferenceKeys.SHOW_IN_TILE_TITLE, value)
    }

    suspend fun getDnsAutoAsInactiveTile(): Boolean {
        return dataStore.get(PreferenceKeys.DNS_AUTO_AS_INACTIVE_TILE)
    }

    suspend fun updateDnsAutoAsInactiveTile(value: Boolean) {
        return update(PreferenceKeys.DNS_AUTO_AS_INACTIVE_TILE, value)
    }

    suspend fun getShowShortcutToast(): Boolean {
        return dataStore.get(PreferenceKeys.SHOW_SHORTCUT_TOAST)
    }

    suspend fun updateShowShortcutToast(value: Boolean) {
        return update(PreferenceKeys.SHOW_SHORTCUT_TOAST, value)
    }

    suspend fun getAllowOtherApps(): Boolean {
        return dataStore.get(PreferenceKeys.ALLOW_OTHER_APPS)
    }

    suspend fun updateAllowOtherApps(value: Boolean) {
        return update(PreferenceKeys.ALLOW_OTHER_APPS, value)
    }

    suspend fun getShortcutToken(): String {
        val key = PreferenceKeys.SHORTCUT_TOKEN.key
        dataStore.data.first()[key]?.takeIf { it.isNotEmpty() }?.let { return it }
        val prefs = dataStore.edit {
            if (it[key].isNullOrEmpty()) it[key] = ShortcutToken.generate()
        }
        return prefs[key]!!
    }

    fun getLauncherDataFlow(): Flow<LauncherData> = dataStore.data.map { prefs ->
        Triple(
            prefs.get(PreferenceKeys.DNS_PROVIDERS),
            prefs.get(PreferenceKeys.SHORTCUT_ORDER),
            prefs.get(PreferenceKeys.ENABLED_SHORTCUTS),
        )
    }.distinctUntilChanged().map { (raw, savedOrder, savedEnabled) ->
        withContext(computeDispatcher) {
            val providers = decodeProviders(raw)
            val available = LauncherActions.baseOrder + providers.map { LauncherActions.provider(it.id) }
            val known = available.toHashSet()
            val order = (savedOrder.split('|').filter { it in known } + available).distinct()
            val enabled = savedEnabled.split('|').filter { it in known }.toSet()
            LauncherData(providers, ShortcutSelection(order, enabled))
        }
    }

    suspend fun getLauncherSelection(): ShortcutSelection = getLauncherDataFlow().first().selection

    suspend fun updateLauncherSelection(selection: ShortcutSelection) {
        dataStore.edit { prefs ->
            prefs[PreferenceKeys.SHORTCUT_ORDER.key] = selection.order.joinToString("|")
            prefs[PreferenceKeys.ENABLED_SHORTCUTS.key] = selection.order.filter { it in selection.enabled }.joinToString("|")
        }
    }

    private var cachedProviders: Pair<String, List<DnsProvider>>? = null

    @Synchronized
    private fun decodeProviders(raw: String): List<DnsProvider> {
        cachedProviders?.let { if (it.first == raw) return it.second }
        val providers = runCatching { json.decodeFromString<List<DnsProvider>>(raw) }
            .getOrElse { e ->
                Timber.e(e, "Failed to decode json")
                emptyList()
            }
        cachedProviders = raw to providers
        return providers
    }

    fun getDnsProvidersFlow(): Flow<List<DnsProvider>> =
        getFlow(PreferenceKeys.DNS_PROVIDERS).map { raw ->
            withContext(computeDispatcher) { decodeProviders(raw) }
        }

    suspend fun getDnsProviders(): List<DnsProvider> {
        return getDnsProvidersFlow().first()
    }

    fun getEnabledDnsProvidersFlow(): Flow<Sequence<DnsProvider>> {
        return getDnsProvidersFlow().map { list ->
            list.asSequence().filter { it.enabled }
        }
    }

    suspend fun updateDnsProviders(dnsProviders: List<DnsProvider>) {
        val json = withContext(computeDispatcher) {
            json.encodeToString(dnsProviders)
        }
        dataStore.update(PreferenceKeys.DNS_PROVIDERS, json)
    }

    fun getEnabledDnsConfigurationsFlow(): Flow<List<DnsConfiguration>> {
        return combine(
            getDnsOffToggleFlow(),
            getDnsAutoToggleFlow(),
            getEnabledDnsProvidersFlow(),
        ) { dnsOffToggle, dnsAutoToggle, dnsProviders ->
            buildList {
                if (dnsOffToggle) {
                    add(DnsConfiguration.Off)
                }
                if (dnsAutoToggle) {
                    add(DnsConfiguration.Auto)
                }
                dnsProviders.forEach {
                    add(DnsConfiguration.On(it.hostname, it.label, it.symbol))
                }
            }
        }
    }
}

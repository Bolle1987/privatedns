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

package digital.boll.privatedns.shortcut

import android.content.Context
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.content.pm.ShortcutManagerCompat.FLAG_MATCH_PINNED
import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.hilt.IoDispatcher
import digital.boll.privatedns.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber

@Singleton
class ShortcutManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val shortcutBuilder: ShortcutBuilder,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    val maximum: Int
        get() = minOf(MAX_SHORTCUTS, ShortcutManagerCompat.getMaxShortcutCountPerActivity(context))

    val pinShortcutSupported: Boolean
        get() = ShortcutManagerCompat.isRequestPinShortcutSupported(context)

    private val publicationLock = Mutex()

    suspend fun updateShortcuts() = withContext(ioDispatcher) {
        publicationLock.withLock { publishChanges() }
    }

    private suspend fun publishChanges() {
        val token = settingsRepository.getShortcutToken()
        val (dnsProviders, selection) = settingsRepository.getLauncherDataFlow().first()
        val ranks = selection.order.withIndex().associate { it.value to it.index }
        fun rank(id: String) = ranks[id] ?: selection.order.size
        val dynamicShortcuts = mutableListOf<ShortcutInfoCompat>()
        val pinnedShortcuts = mutableListOf<ShortcutInfoCompat>()

        val pinnedBefore = ShortcutManagerCompat.getShortcuts(context, FLAG_MATCH_PINNED).associateBy { it.id }
        val currentPinnedShortcuts = pinnedBefore.keys.toMutableSet()
        Timber.d("Current pinned shortcut ids = %s", currentPinnedShortcuts)

        collectShortcut(
            shouldShowDynamicShortcut = LauncherActions.SETTINGS in selection.enabled,
            shortcutId = LauncherActions.ANDROID_SETTINGS_ID,
            currentPinnedShortcutIds = currentPinnedShortcuts,
            dynamicShortcuts = dynamicShortcuts,
            pinnedShortcuts = pinnedShortcuts,
            buildShortcut = { id -> shortcutBuilder.buildCommonShortcut(id, rank(LauncherActions.SETTINGS)) }
        )
        collectShortcut(
            shouldShowDynamicShortcut = LauncherActions.OFF in selection.enabled,
            shortcutId = LauncherActions.OFF,
            currentPinnedShortcutIds = currentPinnedShortcuts,
            dynamicShortcuts = dynamicShortcuts,
            pinnedShortcuts = pinnedShortcuts,
            buildShortcut = { id -> shortcutBuilder.buildDnsOffShortcut(id, token, rank(LauncherActions.OFF)) }
        )
        collectShortcut(
            shouldShowDynamicShortcut = LauncherActions.AUTO in selection.enabled,
            shortcutId = LauncherActions.AUTO,
            currentPinnedShortcutIds = currentPinnedShortcuts,
            dynamicShortcuts = dynamicShortcuts,
            pinnedShortcuts = pinnedShortcuts,
            buildShortcut = { id -> shortcutBuilder.buildDnsAutoShortcut(id, token, rank(LauncherActions.AUTO)) }
        )
        collectShortcut(
            shouldShowDynamicShortcut = LauncherActions.TOGGLE in selection.enabled,
            shortcutId = LauncherActions.TOGGLE,
            currentPinnedShortcutIds = currentPinnedShortcuts,
            dynamicShortcuts = dynamicShortcuts,
            pinnedShortcuts = pinnedShortcuts,
            buildShortcut = { id -> shortcutBuilder.buildDnsToggleShortcut(id, token, rank(LauncherActions.TOGGLE)) }
        )

        dnsProviders.forEach { provider ->
            collectShortcut(
                shouldShowDynamicShortcut = LauncherActions.provider(provider.id) in selection.enabled,
                shortcutId = LauncherActions.provider(provider.id),
                currentPinnedShortcutIds = currentPinnedShortcuts,
                dynamicShortcuts = dynamicShortcuts,
                pinnedShortcuts = pinnedShortcuts,
                buildShortcut = { id -> shortcutBuilder.buildProviderShortcut(id, provider, token, rank(LauncherActions.provider(provider.id))) }
            )
        }

        val changedPins = pinnedShortcuts.filterNot { pinnedBefore.getValue(it.id).matches(it) }
        if (changedPins.isNotEmpty()) {
            updateLauncher { ShortcutManagerCompat.updateShortcuts(context, changedPins) }
        }
        // Android renumbers the ranks when publishing, so only the resulting order is comparable.
        val dynamicBefore = ShortcutManagerCompat.getDynamicShortcuts(context).sortedBy { it.rank }
        val dynamicAfter = dynamicShortcuts.sortedBy { it.rank }.take(maximum)
        val unchanged = dynamicBefore.map { it.id } == dynamicAfter.map { it.id } &&
            dynamicBefore.zip(dynamicAfter).all { (before, after) -> before.matches(after) }
        if (!unchanged) updateLauncher { ShortcutManagerCompat.setDynamicShortcuts(context, dynamicAfter) }
        val obsoletePins = currentPinnedShortcuts.filter { pinnedBefore.getValue(it).isEnabled }
        if (obsoletePins.isNotEmpty()) {
            updateLauncher { ShortcutManagerCompat.disableShortcuts(context, obsoletePins, "") }
        }
    }

    private fun ShortcutInfoCompat.matches(other: ShortcutInfoCompat): Boolean {
        val published = extras ?: return false
        val wanted = other.extras ?: return false
        return shortLabel.toString() == other.shortLabel.toString() &&
            intent.filterEquals(other.intent) && intent.flags == other.intent.flags &&
            intent.getStringExtra(ShortcutToken.EXTRA_TOKEN) == other.intent.getStringExtra(ShortcutToken.EXTRA_TOKEN) &&
            intent.getStringExtra(ShortcutBuilder.EXTRA_HOSTNAME) == other.intent.getStringExtra(ShortcutBuilder.EXTRA_HOSTNAME) &&
            published.getLong(ShortcutBuilder.APP_UPDATE) == wanted.getLong(ShortcutBuilder.APP_UPDATE) &&
            published.getBoolean(ShortcutBuilder.GRAPHITE) == wanted.getBoolean(ShortcutBuilder.GRAPHITE) &&
            published.getString(ShortcutBuilder.SYMBOL) == wanted.getString(ShortcutBuilder.SYMBOL)
    }

    private inline fun updateLauncher(action: () -> Any) {
        if (runCatching(action).getOrDefault(false) == false) Timber.w("Launcher shortcut operation failed")
    }

    private suspend fun collectShortcut(
        currentPinnedShortcutIds: MutableSet<String>,
        dynamicShortcuts: MutableList<ShortcutInfoCompat>,
        pinnedShortcuts: MutableList<ShortcutInfoCompat>,
        shouldShowDynamicShortcut: Boolean,
        shortcutId: String,
        buildShortcut: suspend (shortcutId: String) -> ShortcutInfoCompat,
    ) {
        val dynamicShortcut = if (shouldShowDynamicShortcut) {
            buildShortcut(shortcutId)
                .also { dynamicShortcuts += it }
        } else {
            null
        }

        if (currentPinnedShortcutIds.remove(shortcutId)) {
            pinnedShortcuts += dynamicShortcut ?: buildShortcut(shortcutId)
        }
    }

    suspend fun pinDnsOffShortcut() {
        requestPinShortcut(
            shortcutBuilder.buildDnsOffShortcut(LauncherActions.OFF,
                settingsRepository.getShortcutToken())
        )
    }

    suspend fun pinDnsAutoShortcut() {
        requestPinShortcut(
            shortcutBuilder.buildDnsAutoShortcut(LauncherActions.AUTO,
                settingsRepository.getShortcutToken())
        )
    }

    suspend fun pinDnsToggleShortcut() {
        requestPinShortcut(
            shortcutBuilder.buildDnsToggleShortcut(LauncherActions.TOGGLE,
                settingsRepository.getShortcutToken())
        )
    }

    suspend fun pinShortcut(dnsProvider: DnsProvider) {
        requestPinShortcut(
            shortcutBuilder.buildProviderShortcut(
                shortcutId = LauncherActions.provider(dnsProvider.id),
                dnsProvider = dnsProvider,
                token = settingsRepository.getShortcutToken(),
            )
        )
    }

    suspend fun updateShortcut(dnsProvider: DnsProvider) = publicationLock.withLock<Unit> {
        val order = settingsRepository.getLauncherSelection().order
        val shortcutId = LauncherActions.provider(dnsProvider.id)
        val rank = order.indexOf(shortcutId).let { if (it < 0) order.size else it }
        val shortcut = shortcutBuilder.buildProviderShortcut(
            shortcutId = shortcutId,
            dnsProvider = dnsProvider,
            token = settingsRepository.getShortcutToken(),
            rank = rank,
        )
        updateLauncher { ShortcutManagerCompat.updateShortcuts(context, listOf(shortcut)) }
    }

    private fun requestPinShortcut(shortcut: ShortcutInfoCompat) {
        updateLauncher { ShortcutManagerCompat.requestPinShortcut(context, shortcut, null) }
    }

    suspend fun disableShortcut(dnsProvider: DnsProvider) {
        disableShortcuts(listOf(dnsProvider))
    }

    suspend fun disableShortcuts(dnsProviders: List<DnsProvider>) = publicationLock.withLock<Unit> {
        val shortcutIds = dnsProviders.map { LauncherActions.provider(it.id) }
        updateLauncher { ShortcutManagerCompat.removeDynamicShortcuts(context, shortcutIds) }
        updateLauncher { ShortcutManagerCompat.disableShortcuts(context, shortcutIds, "") }
    }

    suspend fun enableShortcuts(dnsProviders: List<DnsProvider>) = publicationLock.withLock<Unit> {
        val token = settingsRepository.getShortcutToken()
        val shortcuts = dnsProviders.map { provider ->
            shortcutBuilder.buildProviderShortcut(LauncherActions.provider(provider.id), provider, token)
        }
        updateLauncher { ShortcutManagerCompat.enableShortcuts(context, shortcuts) }
    }

    companion object {
        const val MAX_SHORTCUTS = 4
    }
}

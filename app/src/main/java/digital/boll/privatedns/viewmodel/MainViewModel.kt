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

package digital.boll.privatedns.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.privatedns.R
import digital.boll.privatedns.backup.BackupPart
import digital.boll.privatedns.backup.DnsProviderSnapshot
import digital.boll.privatedns.backup.LauncherShortcutsSnapshot
import digital.boll.privatedns.shortcut.LauncherActions
import digital.boll.privatedns.backup.SettingsSnapshotV1
import digital.boll.privatedns.backup.skipUtf8Bom
import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.datastore.PreferenceKeys
import digital.boll.privatedns.hilt.IoDispatcher
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.shortcut.ShortcutManager
import digital.boll.privatedns.storage.BackupVerificationException
import digital.boll.privatedns.storage.verifyBackup
import digital.boll.privatedns.storage.withFreshDocument
import digital.boll.privatedns.ui.BackupCompleted
import digital.boll.privatedns.ui.BackupFailed
import digital.boll.privatedns.ui.BackupVerificationFailed
import digital.boll.privatedns.ui.DnsProviderDeleted
import digital.boll.privatedns.ui.InvalidBackup
import digital.boll.privatedns.ui.NothingToRestore
import digital.boll.privatedns.ui.RestoreCompleted
import digital.boll.privatedns.ui.RestoreCompletedWithSkipped
import digital.boll.privatedns.ui.RestoreFailed
import digital.boll.privatedns.ui.SnackbarMessage
import digital.boll.privatedns.ui.symbolOf
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.util.HostnameCheck
import digital.boll.privatedns.util.HostnameValidator
import digital.boll.privatedns.util.PrivateDns
import digital.boll.privatedns.util.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.encodeToJsonElement
import timber.log.Timber
import java.io.ByteArrayInputStream
import java.io.IOException

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
    private val privateDns: PrivateDns,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val settingsRepository: SettingsRepository,
    private val shortcutManager: ShortcutManager,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val pendingRestore: StateFlow<PendingRestore?>
        field = MutableStateFlow<PendingRestore?>(null)

    fun dismissRestore() {
        pendingRestore.value = null
    }

    private val contentResolver = context.contentResolver
    private val providerLock = Mutex()
    private val shortcutAccessLock = Mutex()
    @OptIn(ExperimentalSerializationApi::class)
    private val backupJson = Json(json) { prettyPrint = true; prettyPrintIndent = "  "; explicitNulls = false }

    val snackbarMessages: SharedFlow<SnackbarMessage>
        field = MutableSharedFlow(
            replay = 0,
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.SUSPEND,
        )

    val openHelpDialogFlow: StateFlow<Boolean>
        field = savedStateHandle.getMutableStateFlow("open_help_menu", false)

    val dnsOffStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.DNS_OFF_TOGGLE)
    val dnsAutoStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.DNS_AUTO_TOGGLE)
    val dnsProviders: List<DnsProvider>
        field = mutableStateListOf<DnsProvider>()
    val requireTileUnlockStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.REQUIRE_TILE_UNLOCK)
    val swipeRightStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.SWIPE_RIGHT)
    val swipeLeftStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.SWIPE_LEFT)
    val showInTileTitleStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.SHOW_IN_TILE_TITLE)
    val dnsAutoAsInactiveTileStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.DNS_AUTO_AS_INACTIVE_TILE)
    val showShortcutToastStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.SHOW_SHORTCUT_TOAST)
    val allowOtherAppsStateFlow = settingsRepository.getStateFlow(viewModelScope, PreferenceKeys.ALLOW_OTHER_APPS)

    val enabledDnsConfigs = settingsRepository.getEnabledDnsConfigurationsFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private var systemDns: DnsConfiguration? = null
    private var storedProviders by mutableStateOf<List<DnsProvider>?>(null)
    val providersLoaded: Boolean get() = storedProviders != null

    val currentDnsStateFlow: StateFlow<DnsConfiguration?>
        field = MutableStateFlow(null)
    val permissionStateFlow: StateFlow<Boolean>
        field = MutableStateFlow(true)

    private var dragPositions: MutableMap<Long, Int>? = null

    init {
        settingsRepository.getDnsProvidersFlow()
            .onEach { providers ->
                storedProviders = providers
                if (dragPositions == null) {
                    dnsProviders.clear()
                    dnsProviders.addAll(providers)
                }
                updateStatus()
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            shortcutManager.updateShortcuts()
        }

        // The tile changes the setting while the app stays resumed behind the quick settings.
        privateDns.changes
            .onEach { updateSystemDns(it) }
            .launchIn(viewModelScope)
    }

    fun openHelpDialog(open: Boolean) {
        openHelpDialogFlow.value = open
    }

    fun updateDnsOffToggle(checked: Boolean) {
        viewModelScope.launch { settingsRepository.updateDnsOffToggle(checked) }
    }

    fun updateDnsAutoToggle(checked: Boolean) {
        viewModelScope.launch { settingsRepository.updateDnsAutoToggle(checked) }
    }

    fun updateRequireTileUnlock(checked: Boolean) {
        viewModelScope.launch { settingsRepository.updateRequireTileUnlock(checked) }
    }

    fun updateSwipeRight(key: String) {
        viewModelScope.launch { settingsRepository.updateSwipeRight(key) }
    }

    fun updateSwipeLeft(key: String) {
        viewModelScope.launch { settingsRepository.updateSwipeLeft(key) }
    }

    fun updateShowInTileTitle(checked: Boolean) {
        viewModelScope.launch { settingsRepository.updateShowInTileTitle(checked) }
    }

    fun updateDnsAutoAsInactiveTile(checked: Boolean) {
        viewModelScope.launch { settingsRepository.updateDnsAutoAsInactiveTile(checked) }
    }

    fun updateShowShortcutToast(checked: Boolean) {
        viewModelScope.launch { settingsRepository.updateShowShortcutToast(checked) }
    }

    fun updateAllowOtherApps(checked: Boolean) {
        viewModelScope.launch { applyShortcutAccess(checked, refreshShortcuts = !checked) }
    }

    private suspend fun applyShortcutAccess(allowOtherApps: Boolean?, refreshShortcuts: Boolean) {
        shortcutAccessLock.withLock {
            if (refreshShortcuts) {
                suspendRunCatching { shortcutManager.updateShortcuts() }
                    .onFailure { Timber.w(it, "Could not refresh shortcuts") }
            }
            if (allowOtherApps != null) settingsRepository.updateAllowOtherApps(allowOtherApps)
        }
    }

    fun refreshDnsState() {
        updateSystemDns(privateDns.getCurrentDnsConfig(emptyList()))
    }

    private fun updateSystemDns(config: DnsConfiguration) {
        systemDns = config
        updateStatus()
    }

    private fun updateStatus() {
        val current = systemDns
        currentDnsStateFlow.value = if (current is DnsConfiguration.On) {
            storedProviders?.firstOrNull { it.hostname.equals(current.hostname, true) }
                ?.let { DnsConfiguration.On(it.hostname, it.label, it.symbol) } ?: current
        } else current
    }

    fun selectDns(config: DnsConfiguration) {
        if (!refreshPermission()) {
            openHelpDialog(true)
            return
        }
        privateDns.setDnsConfig(config)
        refreshDnsState()
    }

    fun showSnackbarMessage(message: SnackbarMessage) {
        viewModelScope.launch {
            // Wait for a subscriber before emitting the message.
            snackbarMessages.subscriptionCount.first { it > 0 }
            snackbarMessages.emit(message)
        }
    }

    fun refreshPermission(): Boolean {
        val granted = privateDns.hasPermission()
        permissionStateFlow.value = granted
        if (systemDns == null && !granted) openHelpDialog(true)
        return granted
    }

    fun validateDnsProvider(hostname: String, id: Long? = null): Int? {
        if (hostname.isBlank()) return null
        if (id != null && providersLoaded && dnsProviders.none { it.id == id }) return R.string.dns_provider_missing

        val normalized = when (val check = HostnameValidator.check(hostname)) {
            is HostnameCheck.Valid -> check.hostname
            HostnameCheck.Invalid -> return R.string.dns_hostname_invalid
            HostnameCheck.IpAddress -> return R.string.dns_hostname_ip_address
        }
        val exists = dnsProviders.any { provider ->
            provider.id != id && provider.hostname.equals(normalized, true)
        }
        return if (exists) R.string.dns_provider_already_exists else null
    }

    private fun changeProviders(change: suspend (MutableList<DnsProvider>) -> Unit) {
        viewModelScope.launch {
            providerLock.withLock {
                change(settingsRepository.getDnsProviders().toMutableList())
            }
        }
    }

    fun saveDnsProvider(
        id: Long?,
        hostname: String,
        label: String? = null,
        symbol: String? = null,
        onSaved: () -> Unit = {},
    ) {
        if (!providersLoaded) return
        val normalized = HostnameValidator.normalize(hostname) ?: return
        changeProviders { providers ->
            if (providers.any { it.id != id && it.hostname.equals(normalized, true) }) return@changeProviders
            if (id == null) {
                providers.add(createDnsProvider(normalized, label?.trim(), true, symbol))
                settingsRepository.updateDnsProviders(providers)
            } else {
                val position = providers.indexOfFirst { it.id == id }
                if (position < 0) return@changeProviders
                val provider = providers[position]
                val updated = provider.copy(
                    hostname = normalized, label = label?.trim(), symbol = symbolOf(symbol)?.key,
                )
                if (updated != provider) {
                    providers[position] = updated
                    settingsRepository.updateDnsProviders(providers)
                    shortcutManager.updateShortcut(updated)
                }
            }
            onSaved()
        }
    }

    private suspend fun createDnsProvider(
        hostname: String,
        label: String?,
        enabled: Boolean,
        symbol: String?,
        id: Long? = null,
    ): DnsProvider {
        return DnsProvider(
            id = id ?: settingsRepository.getNextId(),
            hostname = hostname,
            label = label,
            enabled = enabled,
            symbol = symbolOf(symbol)?.key,
        )
    }

    fun deleteDnsProvider(index: Int) {
        val id = dnsProviders.getOrNull(index)?.id ?: return
        changeProviders { providers ->
            val position = providers.indexOfFirst { it.id == id }
            if (position < 0) return@changeProviders
            val provider = providers.removeAt(position)
            settingsRepository.updateDnsProviders(providers)
            shortcutManager.disableShortcut(provider)
            snackbarMessages.emit(DnsProviderDeleted(position, provider))
        }
    }

    fun restoreDnsProvider(index: Int, deleted: DnsProvider) {
        if (HostnameValidator.normalize(deleted.hostname) == null) return
        changeProviders { providers ->
            if (providers.any { it.id == deleted.id || it.hostname.equals(deleted.hostname, true) }) return@changeProviders
            providers.add(index.coerceIn(0, providers.size), deleted)
            settingsRepository.updateDnsProviders(providers)
            shortcutManager.enableShortcuts(listOf(deleted))
            shortcutManager.updateShortcuts()
        }
    }

    fun toggleDnsProvider(index: Int, enabled: Boolean) {
        val id = dnsProviders.getOrNull(index)?.id ?: return
        changeProviders { providers ->
            val position = providers.indexOfFirst { it.id == id }
            if (position < 0 || providers[position].enabled == enabled) return@changeProviders
            providers[position] = providers[position].copy(enabled = enabled)
            settingsRepository.updateDnsProviders(providers)
        }
    }

    fun moveDnsProvider(id: Long, direction: Int) {
        if (direction != -1 && direction != 1) return
        changeProviders { providers ->
            val from = providers.indexOfFirst { it.id == id }
            val to = from + direction
            if (from < 0 || to !in providers.indices) return@changeProviders
            providers.add(to, providers.removeAt(from))
            settingsRepository.updateDnsProviders(providers)
        }
    }

    fun reorderDnsProvider(fromId: Long, toId: Long): Boolean {
        val positions = dragPositions ?: dnsProviders.withIndex().associateTo(mutableMapOf()) { it.value.id to it.index }
        val fromIndex = positions[fromId] ?: return false
        val toIndex = positions[toId] ?: return false
        dragPositions = positions
        val fromItem = dnsProviders[fromIndex]
        dnsProviders[fromIndex] = dnsProviders[toIndex]
        dnsProviders[toIndex] = fromItem
        positions[fromId] = toIndex
        positions[toId] = fromIndex
        return true
    }

    fun reorderDnsProviders() {
        if (dragPositions == null) return
        dragPositions = null
        val order = dnsProviders.map { it.id }
        changeProviders { providers ->
            val remaining = providers.associateByTo(linkedMapOf()) { it.id }
            val sorted = order.mapNotNull { remaining.remove(it) } + remaining.values
            if (sorted != providers) {
                settingsRepository.updateDnsProviders(sorted)
            } else if (dragPositions == null && dnsProviders != providers) {
                dnsProviders.clear()
                dnsProviders.addAll(providers)
            }
        }
    }

    fun backup(dest: Uri, parts: Set<BackupPart>) {
        Timber.d("Writing to %s", dest.toString())
        viewModelScope.launch {
            suspendRunCatching {
                withContext(ioDispatcher) {
                    contentResolver.withFreshDocument(dest) { target ->
                        // Read from DataStore: the state flows may still hold their defaults.
                        val launcher = if (BackupPart.SHORTCUTS in parts) settingsRepository.getLauncherDataFlow().first() else null
                        var snapshot = SettingsSnapshotV1()
                        if (BackupPart.SETTINGS in parts) snapshot = snapshot.copy(
                            dnsOffToggle = settingsRepository.getDnsOffToggle(),
                            dnsAutoToggle = settingsRepository.getDnsAutoToggle(),
                            requireTileUnlock = settingsRepository.getRequireTileUnlock(),
                            showInTileTitle = settingsRepository.getShowInTileTitle(),
                            dnsAutoAsInactiveTile = settingsRepository.getDnsAutoAsInactiveTile(),
                            swipeRight = settingsRepository.getSwipeRight(),
                            swipeLeft = settingsRepository.getSwipeLeft(),
                            showShortcutToast = settingsRepository.getShowShortcutToast(),
                            allowOtherApps = settingsRepository.getAllowOtherApps(),
                        )
                        if (launcher != null) snapshot = snapshot.copy(
                            shortcutGraphite = settingsRepository.getShortcutGraphite(),
                            launcherShortcuts = LauncherShortcutsSnapshot.create(launcher.selection, launcher.providers),
                        )
                        if (BackupPart.PROVIDERS in parts) snapshot = snapshot.copy(
                            dnsProviders = (launcher?.providers ?: settingsRepository.getDnsProviders()).map {
                                DnsProviderSnapshot(
                                    hostname = it.hostname,
                                    label = it.label,
                                    enabled = it.enabled,
                                    symbol = it.symbol,
                                )
                            },
                        )
                        val payload = JsonObject(linkedMapOf(
                            "app" to JsonPrimitive(context.packageName),
                            "version" to JsonPrimitive(1),
                            "backuptime" to JsonPrimitive(java.time.OffsetDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ssXXX"))),
                            "settings" to backupJson.encodeToJsonElement(snapshot),
                        ))
                        val bytes = backupJson.encodeToString(JsonObject.serializer(), payload).toByteArray(Charsets.UTF_8)
                        verifyBackup(context) { parseBackup(bytes) }
                        contentResolver.openOutputStream(target, "wt")?.use { it.write(bytes) }
                            ?: throw IOException("Document unavailable")
                    }
                }
            }.onSuccess {
                snackbarMessages.emit(BackupCompleted)
            }.onFailure { t ->
                Timber.e(t, "Backup to '%s' failed", dest.toString())
                snackbarMessages.emit(if (t is BackupVerificationException) BackupVerificationFailed else BackupFailed)
            }
        }
    }

    val backupReader: StateFlow<Job?>
        field = MutableStateFlow<Job?>(null)

    fun readBackup(input: Uri) {
        if (backupReader.value != null || pendingRestore.value != null) return
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            backupReader.value = coroutineContext.job
            try {
                readSelection(input)
            } finally {
                backupReader.value = null
            }
        }
    }

    private suspend fun readSelection(input: Uri) {
        val bytes = suspendRunCatching {
            withContext(ioDispatcher) {
                contentResolver.openInputStream(input)!!.use { stream ->
                    stream.readNBytes(MAX_RESTORE_BYTES + 1)
                }
            }
        }.getOrElse { t ->
            currentCoroutineContext().ensureActive()
            Timber.e(t, "Reading backup '%s' failed", input.toString())
            snackbarMessages.emit(RestoreFailed)
            return
        }
        suspendRunCatching {
            withContext(ioDispatcher) {
                parseBackup(bytes)
            }
        }.onSuccess { read ->
            if (read.snapshot.parts.isEmpty()) {
                snackbarMessages.emit(NothingToRestore)
            } else {
                pendingRestore.value = read
            }
        }.onFailure { t ->
            currentCoroutineContext().ensureActive()
            Timber.e(t, "Invalid backup '%s'", input.toString())
            snackbarMessages.emit(InvalidBackup)
        }
    }

    private fun parseBackup(bytes: ByteArray): PendingRestore {
        require(bytes.size <= MAX_RESTORE_BYTES) { "file too large" }
        val payload = json.parseToJsonElement(ByteArrayInputStream(bytes).skipUtf8Bom().bufferedReader().readText()).jsonObject
        require(payload["version"] == JsonPrimitive(1)) { "Unsupported backup version" }
        val sourceApp = (payload["app"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        require(sourceApp != null && sourceApp.isNotBlank() && sourceApp.length <= 255)
        val settings = payload["settings"]
        require(settings is JsonObject)
        return PendingRestore(SettingsSnapshotV1.read(settings), sourceApp)
    }

    fun restore(parts: Set<BackupPart>) {
        val snapshot = pendingRestore.value?.snapshot ?: return
        pendingRestore.value = null
        val chosen = parts intersect snapshot.parts
        viewModelScope.launch {
            suspendRunCatching {
                providerLock.withLock { applyRestore(snapshot, chosen) }
                val allowOtherApps = if (BackupPart.SETTINGS in chosen) {
                    snapshot.allowOtherApps ?: PreferenceKeys.ALLOW_OTHER_APPS.defaultValue
                } else null
                applyShortcutAccess(allowOtherApps, refreshShortcuts = true)
                if (BackupPart.PROVIDERS in chosen || BackupPart.PROVIDERS !in snapshot.parts) snapshot.droppedProviders else 0
            }.onSuccess { skipped ->
                snackbarMessages.emit(if (skipped == 0) RestoreCompleted else RestoreCompletedWithSkipped(skipped))
            }.onFailure { t ->
                Timber.e(t, "Restore failed")
                snackbarMessages.emit(RestoreFailed)
            }
        }
    }

    /** A setting missing from the backup was at its default when the backup was made. */
    private suspend fun applyRestore(snapshot: SettingsSnapshotV1, parts: Set<BackupPart>) {
        val providers = snapshot.dnsProviders.takeIf { BackupPart.PROVIDERS in parts }
        if (BackupPart.SETTINGS in parts) {
            settingsRepository.updateDnsOffToggle(snapshot.dnsOffToggle ?: PreferenceKeys.DNS_OFF_TOGGLE.defaultValue)
            settingsRepository.updateDnsAutoToggle(snapshot.dnsAutoToggle ?: PreferenceKeys.DNS_AUTO_TOGGLE.defaultValue)
            settingsRepository.updateRequireTileUnlock(snapshot.requireTileUnlock ?: PreferenceKeys.REQUIRE_TILE_UNLOCK.defaultValue)
            settingsRepository.updateShowInTileTitle(snapshot.showInTileTitle ?: PreferenceKeys.SHOW_IN_TILE_TITLE.defaultValue)
            settingsRepository.updateDnsAutoAsInactiveTile(snapshot.dnsAutoAsInactiveTile ?: PreferenceKeys.DNS_AUTO_AS_INACTIVE_TILE.defaultValue)
            settingsRepository.updateSwipeRight(snapshot.swipeRight ?: PreferenceKeys.SWIPE_RIGHT.defaultValue)
            settingsRepository.updateSwipeLeft(snapshot.swipeLeft ?: PreferenceKeys.SWIPE_LEFT.defaultValue)
            settingsRepository.updateShowShortcutToast(snapshot.showShortcutToast ?: PreferenceKeys.SHOW_SHORTCUT_TOAST.defaultValue)
        }
        if (BackupPart.SHORTCUTS in parts) {
            settingsRepository.updateShortcutGraphite(snapshot.shortcutGraphite ?: PreferenceKeys.SHORTCUT_GRAPHITE.defaultValue)
        }
        if (providers == null && BackupPart.SHORTCUTS !in parts) return
        val (existingDnsProviders, currentSelection) = settingsRepository.getLauncherDataFlow().first()
        val current = if (providers == null) existingDnsProviders else {
            // A provider that stays keeps its ID, so its pinned shortcut keeps working.
            val keptIds = existingDnsProviders.associate { it.hostname.lowercase() to it.id }
            providers.map {
                createDnsProvider(
                    hostname = it.hostname,
                    label = it.label?.take(MAX_LABEL_LENGTH),
                    enabled = it.enabled,
                    symbol = it.symbol,
                    id = keptIds[it.hostname.lowercase()],
                )
            }.also { settingsRepository.updateDnsProviders(it) }
        }
        val available = LauncherActions.baseOrder + current.map { LauncherActions.provider(it.id) }
        val selection = if (BackupPart.SHORTCUTS in parts) {
            (snapshot.launcherShortcuts ?: LauncherShortcutsSnapshot.default).restore(current)
        } else currentSelection
        settingsRepository.updateLauncherSelection(selection.normalized(available, shortcutManager.maximum))
        if (providers == null) return
        val existingIds = existingDnsProviders.map { it.id }.toSet()
        shortcutManager.disableShortcuts(existingDnsProviders)
        shortcutManager.enableShortcuts(current.filter { it.id in existingIds })
    }

    companion object {
        const val MAX_LABEL_LENGTH = 40
        internal const val MAX_RESTORE_BYTES = 16 * 1024 * 1024
    }
}

class PendingRestore(val snapshot: SettingsSnapshotV1, val sourceApp: String)
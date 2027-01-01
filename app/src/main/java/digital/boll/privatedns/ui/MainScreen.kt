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

package digital.boll.privatedns.ui

import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.DrawableRes
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ReportDrawn
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.privatedns.R
import digital.boll.privatedns.backup.BackupPart
import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.datastore.SwipeAction
import digital.boll.privatedns.ui.theme.PrivateDnsTheme
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.viewmodel.AppShortcutsViewModel
import digital.boll.privatedns.viewmodel.MainViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import timber.log.Timber

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    shortcutsViewModel: () -> AppShortcutsViewModel,
    requestAddTile: () -> Unit,
    toastActions: ToastActions,
    homeRequest: Int,
) {
    val restoring = viewModel.pendingRestore.collectAsStateWithLifecycle().value
    PrivateDnsTheme {
        if (restoring != null) {
            RestoreDialog(restoring.snapshot.parts, restoring.snapshot.dnsProviders.orEmpty().size, restoring.sourceApp,
                onDismiss = viewModel::dismissRestore, onRestore = viewModel::restore)
        }
    }
    MainScreen(
        openHelpDialogFlow = viewModel.openHelpDialogFlow,
        openHelpDialog = viewModel::openHelpDialog,
        snackbarMessageFlow = viewModel.snackbarMessages,
        currentDnsStateFlow = viewModel.currentDnsStateFlow,
        permissionStateFlow = viewModel.permissionStateFlow,
        enabledDnsConfigs = viewModel.enabledDnsConfigs,
        selectDns = viewModel::selectDns,
        dnsOffStateFlow = viewModel.dnsOffStateFlow,
        onDnsOffClick = viewModel::updateDnsOffToggle,
        dnsAutoStateFlow = viewModel.dnsAutoStateFlow,
        onDnsAutoClick = viewModel::updateDnsAutoToggle,
        dnsProviders = viewModel.dnsProviders,
        providersLoaded = viewModel.providersLoaded,
        validateDnsProvider = viewModel::validateDnsProvider,
        saveDnsProvider = viewModel::saveDnsProvider,
        toggleDnsProvider = viewModel::toggleDnsProvider,
        deleteDnsProvider = viewModel::deleteDnsProvider,
        restoreDnsProvider = viewModel::restoreDnsProvider,
        moveDnsProvider = viewModel::moveDnsProvider,
        reorderDnsProvider = viewModel::reorderDnsProvider,
        reorderDnsProviders = viewModel::reorderDnsProviders,
        requireTileUnlockStateFlow = viewModel.requireTileUnlockStateFlow,
        onRequireTileUnlockClick = viewModel::updateRequireTileUnlock,
        swipeRightStateFlow = viewModel.swipeRightStateFlow,
        onSwipeRightChange = viewModel::updateSwipeRight,
        swipeLeftStateFlow = viewModel.swipeLeftStateFlow,
        onSwipeLeftChange = viewModel::updateSwipeLeft,
        showInTileTitleStateFlow = viewModel.showInTileTitleStateFlow,
        onShowInTileTitleClick = viewModel::updateShowInTileTitle,
        dnsAutoAsInactiveTileStateFlow = viewModel.dnsAutoAsInactiveTileStateFlow,
        onDnsAutoAsInactiveTileClick = viewModel::updateDnsAutoAsInactiveTile,
        showShortcutToastStateFlow = viewModel.showShortcutToastStateFlow,
        onShowShortcutToastClick = viewModel::updateShowShortcutToast,
        allowOtherAppsStateFlow = viewModel.allowOtherAppsStateFlow,
        onAllowOtherAppsClick = viewModel::updateAllowOtherApps,
        requestAddTile = requestAddTile,
        backupConfig = viewModel::backup,
        restoreConfig = viewModel::readBackup,
        backupReader = viewModel.backupReader.collectAsStateWithLifecycle().value,
        shortcutsPage = { onBack -> AppShortcutsScreen(shortcutsViewModel(), onBack) },
        toastActions = toastActions,
        homeRequest = homeRequest,
    )
}

private enum class Page { SHORTCUTS, ADD_PROVIDER }

internal fun providerPaneFits(widthDp: Float, fontScale: Float): Boolean =
    widthDp >= 760f * (fontScale / 1.3f).coerceAtLeast(1f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(
    openHelpDialogFlow: StateFlow<Boolean>,
    openHelpDialog: (Boolean) -> Unit,
    snackbarMessageFlow: Flow<SnackbarMessage>,
    currentDnsStateFlow: StateFlow<DnsConfiguration?>,
    permissionStateFlow: StateFlow<Boolean>,
    enabledDnsConfigs: StateFlow<List<DnsConfiguration>?>,
    selectDns: (config: DnsConfiguration) -> Unit,
    dnsOffStateFlow: StateFlow<Boolean>,
    onDnsOffClick: (checked: Boolean) -> Unit,
    dnsAutoStateFlow: StateFlow<Boolean>,
    onDnsAutoClick: (checked: Boolean) -> Unit,
    dnsProviders: List<DnsProvider>,
    providersLoaded: Boolean,
    validateDnsProvider: (hostname: String, id: Long?) -> Int?,
    saveDnsProvider: (id: Long?, hostname: String, label: String?, symbol: String?, onSaved: () -> Unit) -> Unit,
    toggleDnsProvider: (index: Int, enabled: Boolean) -> Unit,
    deleteDnsProvider: (index: Int) -> Unit,
    restoreDnsProvider: (index: Int, deleted: DnsProvider) -> Unit,
    moveDnsProvider: (id: Long, direction: Int) -> Unit,
    reorderDnsProvider: (fromId: Long, toId: Long) -> Boolean,
    reorderDnsProviders: () -> Unit,
    requireTileUnlockStateFlow: StateFlow<Boolean>,
    onRequireTileUnlockClick: (checked: Boolean) -> Unit,
    swipeRightStateFlow: StateFlow<String>,
    onSwipeRightChange: (key: String) -> Unit,
    swipeLeftStateFlow: StateFlow<String>,
    onSwipeLeftChange: (key: String) -> Unit,
    showInTileTitleStateFlow: StateFlow<Boolean>,
    onShowInTileTitleClick: (checked: Boolean) -> Unit,
    dnsAutoAsInactiveTileStateFlow: StateFlow<Boolean>,
    onDnsAutoAsInactiveTileClick: (checked: Boolean) -> Unit,
    showShortcutToastStateFlow: StateFlow<Boolean>,
    onShowShortcutToastClick: (checked: Boolean) -> Unit,
    allowOtherAppsStateFlow: StateFlow<Boolean>,
    onAllowOtherAppsClick: (checked: Boolean) -> Unit,
    requestAddTile: () -> Unit,
    backupConfig: (uri: Uri, parts: Set<BackupPart>) -> Unit,
    restoreConfig: (uri: Uri) -> Unit,
    shortcutsPage: @Composable (onBack: () -> Unit) -> Unit,
    toastActions: ToastActions,
    homeRequest: Int = 0,
    backupReader: Job? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    var aboutOpen by rememberSaveable { mutableStateOf(false) }
    val diagnosis = rememberDiagnosis()
    val resources = LocalResources.current
    val showAddDnsDialog = rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable(homeRequest) { mutableStateOf<Page?>(null) }
    BackHandler(enabled = page != null) { page = null }
    if (backupReader != null) {
        var visible by remember(backupReader) { mutableStateOf(false) }
        var cancelled by remember(backupReader) { mutableStateOf(backupReader.isCancelled) }
        val cancel = {
            cancelled = true
            backupReader.cancel()
        }
        BackHandler(enabled = !cancelled, onBack = cancel)
        LaunchedEffect(backupReader) {
            delay(300)
            visible = true
        }
        if (visible && !cancelled) {
            PrivateDnsTheme {
                ChoiceFrame(stringResource(R.string.backup_import), onDismiss = cancel) {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }
    val lazyListState = rememberSaveable(homeRequest, saver = LazyListState.Saver) { LazyListState() }
    var editing by rememberSaveable { mutableStateOf<DnsProvider?>(null) }
    fun providerIndex(index: Int, id: Long): Int =
        if (dnsProviders.getOrNull(index)?.id == id) index else dnsProviders.indexOfFirst { it.id == id }

    val showSelectDnsDialog = rememberSaveable { mutableStateOf(false) }
    var backupDialog by rememberSaveable { mutableStateOf(false) }
    var swipeDialog by rememberSaveable { mutableStateOf(false) }
    var backupParts by rememberSaveable { mutableStateOf<String?>(null) }
    var backupMessage by rememberSaveable { mutableStateOf<Pair<Int, Int>?>(null) }
    fun openPicker(title: Int, launch: () -> Unit) {
        try {
            when (startExternal(launch)) {
                ExternalStart.OPENED -> return
                ExternalStart.MISSING -> backupMessage = title to R.string.no_file_picker
                ExternalStart.BLOCKED -> backupMessage = title to R.string.external_open_denied
            }
        } catch (error: RuntimeException) {
            Timber.e(error)
            backupMessage = title to if (title == R.string.backup_export) R.string.backup_failed else R.string.restore_failed
        }
        if (title == R.string.backup_export) backupParts = null
    }

    val backupDestPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val parts = backupParts
        backupParts = null
        if (uri != null && parts != null) backupConfig(uri, parts.split(',').filter { it.isNotEmpty() }.map(BackupPart::valueOf).toSet())
    }
    val restoreFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { restoreConfig(it) }
    }
    val swipeRight = SwipeAction.fromKey(swipeRightStateFlow.collectAsStateWithLifecycle().value, SwipeAction.Delete)
    val swipeLeft = SwipeAction.fromKey(swipeLeftStateFlow.collectAsStateWithLifecycle().value, SwipeAction.Edit)

    LaunchedEffect(Unit) {
        snackbarMessageFlow.collectLatest { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (message) {
                is NoPermissionMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = message.getMessage(resources),
                        actionLabel = resources.getString(R.string.help),
                        duration = SnackbarDuration.Long)
                    if (result == SnackbarResult.ActionPerformed) {
                        openHelpDialog(true)
                    }
                }
                is DnsProviderDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = message.getMessage(resources),
                        actionLabel = resources.getString(R.string.undo),
                        duration = SnackbarDuration.Short)
                    if (result == SnackbarResult.ActionPerformed) {
                        restoreDnsProvider(message.index, message.dnsProvider)
                    }
                }
                is BackupCompleted, is RestoreCompleted -> {
                    toastActions.showToast(message.getMessage(resources), short = true)
                }
                is RestoreCompletedWithSkipped -> {
                    toastActions.showToast(message.getMessage(resources))
                }
                BackupFailed -> backupMessage = R.string.backup_export to R.string.backup_failed
                BackupVerificationFailed -> backupMessage = R.string.backup_export to R.string.backup_verification_failed
                RestoreFailed -> backupMessage = R.string.backup_import to R.string.restore_failed
                InvalidBackup -> backupMessage = R.string.backup_import to R.string.backup_read_error
                NothingToRestore -> backupMessage = R.string.backup_import to R.string.backup_nothing_to_restore
                is TextMessage -> {
                    snackbarHostState.showSnackbar(message.getMessage(resources))
                }
            }
        }
    }

    val windowInsetsPadding = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        .union(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))

    PrivateDnsTheme {
        val browser = remember(context) {
            object : UriHandler {
                override fun openUri(uri: String) {
                    context.openExternal(Intent(Intent.ACTION_VIEW, Uri.parse(uri)), R.string.open_link_failed, R.string.open_link_failed)
                }
            }
        }
        CompositionLocalProvider(LocalRowStyle provides rowStyle(list = false), LocalUriHandler provides browser) {
            val permission = permissionStateFlow.collectAsStateWithLifecycle().value
            AnimatedContent(page, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "page") { current ->
                when (current) {
                    Page.SHORTCUTS -> shortcutsPage { page = null }
                    Page.ADD_PROVIDER -> AddProviderPage(
                        existingHostnames = if (providersLoaded) dnsProviders.map { it.hostname } else null,
                        onPick = {
                            saveDnsProvider(null, it.hostname, it.name, null) {}
                            page = null
                        },
                        onOwn = {
                            page = null
                            showAddDnsDialog.value = true
                        },
                        onBack = { page = null },
                    )
                    null -> Scaffold(
                        contentWindowInsets = WindowInsets.ime,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = pageColor(),
                        modifier = Modifier.windowInsetsPadding(windowInsetsPadding),
                        topBar = {
                            TopBar(openHelpDialog = openHelpDialog)
                        },
                        snackbarHost = {
                            SnackbarHost(snackbarHostState) {
                                SwipeToDismissBox(
                                    state = rememberSwipeToDismissBoxState(),
                                    backgroundContent = {},
                                    onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() }
                                ) {
                                    Snackbar(
                                        it,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        actionColor = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    ) { padding ->
                        BoxWithConstraints(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                            val provider = editing
                            val selectedId = provider?.id
                            val adding = showAddDnsDialog.value
                            var dirty by remember(selectedId, adding) { mutableStateOf(false) }
                            val wide = (selectedId != null || adding) && dnsProviders.isNotEmpty() &&
                                providerPaneFits(maxWidth.value, LocalDensity.current.fontScale)
                            val listState = if (wide) {
                                rememberLazyListState(dnsProviders.indexOfFirst { it.id == selectedId }.coerceAtLeast(0))
                            } else lazyListState
                            val hapticFeedback = LocalHapticFeedback.current
                            val reorderableLazyListState = key(listState) {
                                rememberReorderableLazyListState(listState) { from, to ->
                                    val fromId = from.key as? Long
                                    val toId = to.key as? Long
                                    if (fromId != null && toId != null && reorderDnsProvider(fromId, toId)) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    }
                                }
                            }

                            Row(Modifier.fillMaxSize()) {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.weight(1f).fillMaxSize(),
                                    contentPadding = SettingsPagePadding
                                ) {
                                    if (!wide) {
                                        item(key = "status", contentType = "status") {
                                            StatusCard(
                                                current = currentDnsStateFlow.collectAsStateWithLifecycle().value,
                                                permission = permission,
                                                onClick = { if (permission) showSelectDnsDialog.value = true else openHelpDialog(true) },
                                                modifier = Modifier.animateItem(),
                                            )
                                        }
                                        item(key = "header_modes", contentType = "header_modes") {
                                            Column(Modifier.animateItem()) {
                                                SettingsGroup(
                                                    header = stringResource(R.string.dns_modes_to_toggle),
                                                    hint = stringResource(R.string.dns_modes_hint),
                                                ) {
                                                    FlowToggle(R.drawable.ic_dns_off, stringResource(R.string.dns_off), null, dnsOffStateFlow, onDnsOffClick)
                                                    FlowToggle(R.drawable.ic_dns_auto, stringResource(R.string.dns_auto), null, dnsAutoStateFlow, onDnsAutoClick)
                                                }
                                            }
                                        }
                                    }
                                    if (providersLoaded) item(key = "header_providers", contentType = "header_providers") {
                                        Box(Modifier.animateItem()) { SettingsHeader(stringResource(R.string.dns_providers)) }
                                    }
                                    itemsIndexed(
                                        items = dnsProviders,
                                        key = { _, item -> item.id },
                                        contentType = { _, _ -> "dns_provider" }
                                    ) { index, item ->
                                        ReorderableItem(reorderableLazyListState, key = item.id) { isDragging ->
                                            DnsProviderItem(
                                                dnsProvider = item,
                                                index = index,
                                                scope = this,
                                                first = index == 0,
                                                isDragging = isDragging,
                                                onToggle = { toggleDnsProvider(providerIndex(index, item.id), it) },
                                                last = index == dnsProviders.lastIndex,
                                                endOfCard = wide && index == dnsProviders.lastIndex,
                                                selected = wide && selectedId == item.id,
                                                onMove = { moveDnsProvider(item.id, it) },
                                                onReorder = reorderDnsProviders,
                                                onEdit = {
                                                    if (dirty) toastActions.showToast(resources.getString(R.string.finish_provider_edit))
                                                    else {
                                                        showAddDnsDialog.value = false
                                                        editing = item
                                                    }
                                                },
                                                onDelete = {
                                                    if (selectedId == item.id && dirty) {
                                                        toastActions.showToast(resources.getString(R.string.finish_provider_edit))
                                                    } else {
                                                        if (selectedId == item.id) editing = null
                                                        deleteDnsProvider(providerIndex(it, item.id))
                                                    }
                                                },
                                                swipeRight = swipeRight,
                                                swipeLeft = swipeLeft,
                                                protectDraft = dirty && selectedId == item.id,
                                            )
                                        }
                                    }
                                    if (wide) return@LazyColumn
                                    if (providersLoaded) item(key = "dns_mode_add", contentType = "dns_mode_add") {
                                        Column(Modifier.animateItem()) {
                                            AddProviderRow(first = dnsProviders.isEmpty(), onClick = { page = Page.ADD_PROVIDER })
                                            if (dnsProviders.isNotEmpty()) SettingsHint(stringResource(R.string.dns_providers_hint))
                                        }
                                    }
                                    item(key = "swipe_actions", contentType = "swipe_actions") {
                                        Column(Modifier.animateItem()) {
                                            SettingsGroup {
                                                SwipeActionsRow(swipeRight, swipeLeft) { swipeDialog = true }
                                            }
                                        }
                                    }
                                    item(key = "tile", contentType = "tile") {
                                        Column(Modifier.animateItem()) {
                                            SettingsGroup(header = stringResource(R.string.section_tile)) {
                                                SettingsItem(drawableIcon(R.drawable.ic_add), stringResource(R.string.add_tile), null, onClick = requestAddTile, action = true)
                                                FlowToggle(R.drawable.ic_lock, stringResource(R.string.require_tile_unlock), null,
                                                    requireTileUnlockStateFlow, onRequireTileUnlockClick)
                                                FlowToggle(R.drawable.ic_title, stringResource(R.string.show_in_tile_title),
                                                    stringResource(R.string.show_in_tile_title_summary), showInTileTitleStateFlow, onShowInTileTitleClick)
                                                FlowToggle(R.drawable.ic_toggle_off, stringResource(R.string.dns_auto_as_inactive_tile), null,
                                                    dnsAutoAsInactiveTileStateFlow, onDnsAutoAsInactiveTileClick)
                                            }
                                        }
                                    }
                                    item(key = "shortcuts", contentType = "shortcuts") {
                                        Column(Modifier.animateItem()) {
                                            SettingsGroup(header = stringResource(R.string.section_shortcuts)) {
                                                SettingsItem(
                                                    drawableIcon(R.drawable.ic_shortcuts),
                                                    stringResource(R.string.launcher_shortcuts_title),
                                                    stringResource(R.string.launcher_shortcuts_summary),
                                                    subpage = true,
                                                    onClick = { page = Page.SHORTCUTS },
                                                )
                                                FlowToggle(R.drawable.ic_notifications, stringResource(R.string.show_shortcut_toast),
                                                    stringResource(R.string.show_shortcut_toast_summary), showShortcutToastStateFlow, onShowShortcutToastClick)
                                                FlowToggle(R.drawable.ic_apps, stringResource(R.string.allow_other_apps),
                                                    stringResource(R.string.allow_other_apps_summary), allowOtherAppsStateFlow, onAllowOtherAppsClick)
                                            }
                                        }
                                    }
                                    item(key = "data", contentType = "data") {
                                        Column(Modifier.animateItem()) {
                                            SettingsGroup(header = stringResource(R.string.section_data)) {
                                                SettingsItem(drawableIcon(R.drawable.ic_language), stringResource(R.string.language),
                                                    locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }, kind = Summary.VALUE, systemPage = true, onClick = {
                                                        context.openAppSettings(Settings.ACTION_APP_LOCALE_SETTINGS)
                                                    })
                                            }
                                            SettingsGroup {
                                                SettingsItem(drawableIcon(R.drawable.ic_backup), stringResource(R.string.backup_export), stringResource(R.string.backup_export_text), enabled = backupReader == null, onClick = {
                                                    backupDialog = true
                                                })
                                                SettingsItem(drawableIcon(R.drawable.ic_restore), stringResource(R.string.backup_import), stringResource(R.string.backup_import_text), enabled = backupReader == null, onClick = {
                                                    openPicker(R.string.backup_import) { restoreFilePicker.launch(arrayOf("application/json")) }
                                                })
                                            }
                                            SettingsGroup {
                                                val crashes = crashCountText(diagnosis)
                                                SettingsItem(
                                                    null,
                                                    stringResource(R.string.about_app, stringResource(R.string.app_name)),
                                                    stringResource(R.string.about_summary) + " · " + (if (crashes == null) stringResource(R.string.diagnosis_short) else ""),
                                                    summaryEnd = crashes,
                                                    onClick = { aboutOpen = true },
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(if (wide) Modifier.weight(1f) else Modifier) {
                                    if (adding || provider != null) key(selectedId) {
                                        DnsProviderDialog(
                                            embedded = wide,
                                            onChanged = { dirty = it },
                                            initialHostname = provider?.hostname.orEmpty(),
                                            initialLabel = provider?.label,
                                            initialSymbol = provider?.symbol,
                                            providersLoaded = providersLoaded,
                                            validate = { validateDnsProvider(it, selectedId) },
                                            onDismiss = {
                                                editing = null
                                                showAddDnsDialog.value = false
                                            },
                                            onConfirm = { hostname, label, symbol, onSaved ->
                                                saveDnsProvider(selectedId, hostname, label, symbol, onSaved)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (aboutOpen) AboutDialog(diagnosis, onDismiss = { aboutOpen = false })
            diagnosis.messages()
            backupMessage?.let { (title, text) ->
                MessageDialog(stringResource(title), stringResource(text)) { backupMessage = null }
            }
            if (swipeDialog) {
                SwipeActionsDialog(swipeRight, swipeLeft, onDismiss = { swipeDialog = false }, onConfirm = { right, left ->
                    onSwipeRightChange(right.key)
                    onSwipeLeftChange(left.key)
                })
            }
            if (backupDialog && providersLoaded) {
                val parts = if (dnsProviders.isEmpty()) BackupPart.entries.toSet() - BackupPart.PROVIDERS else BackupPart.entries.toSet()
                BackupDialog(parts, dnsProviders.size, onDismiss = { backupDialog = false }) { chosen, file ->
                    backupDialog = false
                    backupParts = chosen.joinToString(",") { it.name }
                    openPicker(R.string.backup_export) { backupDestPicker.launch(file) }
                }
            }
            if (showSelectDnsDialog.value) {
                SelectDnsDialog(
                    configs = enabledDnsConfigs.collectAsStateWithLifecycle().value,
                    currentConfig = currentDnsStateFlow.collectAsStateWithLifecycle().value,
                    onSelect = {
                        selectDns(it)
                        showSelectDnsDialog.value = false
                    },
                    openApp = null,
                    onDismiss = { showSelectDnsDialog.value = false },
                )
            }

            if (!aboutOpen) HelpDialog(
                openHelpDialogFlow = openHelpDialogFlow,
                permissionGranted = permission,
                openHelpDialog = openHelpDialog,
            )
        }
    }
    ReportDrawn()
}

@Composable
private fun StatusCard(
    current: DnsConfiguration?,
    permission: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val label = when (current) {
        null -> ""
        DnsConfiguration.Off -> stringResource(R.string.dns_off)
        DnsConfiguration.Auto -> stringResource(R.string.dns_auto)
        is DnsConfiguration.On -> current.label?.takeIf { it.isNotBlank() } ?: current.hostname
    }
    Row(
        modifier
            .padding(start = SettingsMargin, end = SettingsMargin, top = SettingsGap)
            .fillMaxWidth()
            .clip(SettingsCardShape)
            .background(colors.primary.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val symbol = (current as? DnsConfiguration.On)?.let { symbolOf(it.symbol) }
        Icon(painterResource(symbol?.drawable ?: current?.mode?.iconResId ?: R.drawable.ic_dns_auto), null, Modifier.size(28.dp), tint = colors.primary)
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.current_dns), style = MaterialTheme.typography.bodyMedium, color = secondaryText())
            Text(label, style = MaterialTheme.typography.titleMedium)
            SyllableText(
                stringResource(if (permission) R.string.tap_to_change else R.string.permission_missing_tap),
                MaterialTheme.typography.bodyMedium,
                color = if (permission) secondaryText() else colors.error,
            )
        }
    }
}

@Composable
private fun AddProviderRow(first: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.padding(horizontal = 12.dp).clip(cardShape(first, last = true)).background(cardColor())
            .cardSegmentLine(first, last = true),
    ) {
        SettingsItem(
            drawableIcon(R.drawable.ic_add), stringResource(R.string.add_dns_provider), null,
            onClick = onClick, modifier = Modifier.lineAbove(!first), subpage = true, action = true,
        )
    }
}

@Composable
private fun FlowToggle(icon: Int, title: String, summary: String?, state: StateFlow<Boolean>, onChange: (Boolean) -> Unit) {
    SettingsToggle(drawableIcon(icon), title, summary, state.collectAsStateWithLifecycle().value, onChange = onChange)
}

@Preview
@Composable
private fun MainScreenPreview() {
    val openHelpDialogFlow = remember { MutableStateFlow(false) }
    val snackbarMessageFlow = remember { MutableStateFlow(null).filterNotNull() }
    val dnsProviders = remember { mutableStateListOf(
        DnsProvider(id = 1, hostname = "one.one.one.one", label = null),
        DnsProvider(id = 2, hostname = "dns.google", label = "Google"),
    ) }
    val currentDns = remember { MutableStateFlow<DnsConfiguration?>(DnsConfiguration.Auto) }
    val permission = remember { MutableStateFlow(true) }
    val enabledDnsConfigs = remember { MutableStateFlow(listOf(DnsConfiguration.Off, DnsConfiguration.Auto)) }
    val dnsOff = remember { MutableStateFlow(true) }
    val dnsAuto = remember { MutableStateFlow(true) }
    val requireTileUnlock = remember { MutableStateFlow(false) }
    val showInTileTitleStateFlow = remember { MutableStateFlow(false) }
    val dnsAutoAsInactiveTile = remember { MutableStateFlow(false) }
    val showShortcutToast = remember { MutableStateFlow(true) }
    val allowOtherApps = remember { MutableStateFlow(true) }

    MainScreen(
        openHelpDialogFlow = openHelpDialogFlow,
        openHelpDialog = { openHelpDialogFlow.value = it },
        snackbarMessageFlow = snackbarMessageFlow,
        currentDnsStateFlow = currentDns,
        permissionStateFlow = permission,
        enabledDnsConfigs = enabledDnsConfigs,
        selectDns = { currentDns.value = it },
        dnsOffStateFlow = dnsOff,
        onDnsOffClick = { dnsOff.value = it },
        dnsAutoStateFlow = dnsAuto,
        onDnsAutoClick = { dnsAuto.value = it },
        dnsProviders = dnsProviders,
        providersLoaded = true,
        validateDnsProvider = { _, _ -> null },
        saveDnsProvider = { _, _, _, _, onSaved -> onSaved() },
        toggleDnsProvider = { _, _ -> },
        deleteDnsProvider = { _ -> },
        restoreDnsProvider = { _, _ -> },
        moveDnsProvider = { _, _ -> },
        reorderDnsProvider = { _, _ -> false },
        reorderDnsProviders = {},
        requireTileUnlockStateFlow = requireTileUnlock,
        onRequireTileUnlockClick = { requireTileUnlock.value = it },
        swipeRightStateFlow = remember { MutableStateFlow("delete") },
        onSwipeRightChange = {},
        swipeLeftStateFlow = remember { MutableStateFlow("edit") },
        onSwipeLeftChange = {},
        showInTileTitleStateFlow = showInTileTitleStateFlow,
        onShowInTileTitleClick = { showInTileTitleStateFlow.value = it },
        dnsAutoAsInactiveTileStateFlow = dnsAutoAsInactiveTile,
        onDnsAutoAsInactiveTileClick = { dnsAutoAsInactiveTile.value = it },
        showShortcutToastStateFlow = showShortcutToast,
        onShowShortcutToastClick = { showShortcutToast.value = it },
        allowOtherAppsStateFlow = allowOtherApps,
        onAllowOtherAppsClick = { allowOtherApps.value = it },
        requestAddTile = {},
        backupConfig = { _, _ -> },
        restoreConfig = { _ -> },
        shortcutsPage = {},
        toastActions = NoOpToastActions,
    )
}

@Composable
fun drawableIcon(@DrawableRes id: Int): ImageVector = ImageVector.vectorResource(id)

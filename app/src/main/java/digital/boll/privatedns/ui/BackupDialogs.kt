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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import digital.boll.privatedns.R
import digital.boll.privatedns.backup.BackupPart
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val PartsSaver = Saver<Set<BackupPart>, ArrayList<String>>(
    { parts -> ArrayList(parts.map { it.name }) },
    { names -> BackupPart.entries.filter { it.name in names }.toSet() },
)

@Composable
internal fun BackupDialog(
    parts: Set<BackupPart>,
    providerCount: Int,
    onDismiss: () -> Unit,
    onContinue: (Set<BackupPart>, file: String) -> Unit,
) {
    var chosen by rememberSaveable(parts, stateSaver = PartsSaver) { mutableStateOf(parts) }
    val suggested = rememberSaveable { "Export_PrivateDNS_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd-HH.mm.ss")) }
    var name by rememberSaveable { mutableStateOf(suggested) }
    BackupFrame(
        stringResource(R.string.backup_export),
        stringResource(R.string.backup_continue),
        enabled = chosen.isNotEmpty(),
        onConfirm = { onContinue(chosen, backupFileName(name, suggested, "json")) },
        onDismiss = onDismiss,
        note = "",
        footer = { FileNameField(name, { name = it }, suggested, Modifier.fillMaxWidth().padding(top = 12.dp)) },
    ) {
        BackupPartChoices(parts, chosen, { chosen = it }, providerCount)
    }
}

@Composable
internal fun RestoreDialog(
    parts: Set<BackupPart>,
    providerCount: Int,
    sourceApp: String,
    onDismiss: () -> Unit,
    onRestore: (Set<BackupPart>) -> Unit,
) {
    var chosen by rememberSaveable(parts, stateSaver = PartsSaver) { mutableStateOf(parts) }
    val otherApp = sourceApp != LocalContext.current.packageName
    BackupFrame(
        stringResource(if (otherApp) R.string.backup_wrong_app else R.string.backup_import),
        stringResource(if (otherApp) R.string.backup_wrong_app_import else R.string.restore_confirm),
        enabled = chosen.isNotEmpty(),
        onConfirm = { onRestore(chosen) },
        onDismiss = onDismiss,
        note = stringResource(R.string.restore_text),
        sourceApp = sourceApp,
    ) {
        BackupPartChoices(parts, chosen, { chosen = it }, providerCount, showMissing = true)
    }
}

@Composable
private fun BackupPartChoices(
    parts: Set<BackupPart>,
    chosen: Set<BackupPart>,
    onChosen: (Set<BackupPart>) -> Unit,
    providerCount: Int,
    showMissing: Boolean = false,
) {
    BackupPart.entries.filter { showMissing || it in parts }.forEach { part ->
        val available = part in parts
        ChoiceOption(part in chosen, { onChosen(if (part in chosen) chosen - part else chosen + part) }, multiple = true, enabled = available) {
            when (part) {
                BackupPart.PROVIDERS -> {
                    val name = stringResource(R.string.dns_providers)
                    if (available) CountedOption(name, providerCount) else Text(name)
                }
                BackupPart.SETTINGS -> Text(stringResource(R.string.backup_part_settings))
                BackupPart.SHORTCUTS -> Text(stringResource(R.string.launcher_shortcuts_title))
            }
        }
    }
}

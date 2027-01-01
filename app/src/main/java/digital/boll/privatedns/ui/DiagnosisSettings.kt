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

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import digital.boll.privatedns.Diagnosis
import digital.boll.privatedns.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiagnosisState(val unsaved: Int, val save: () -> Unit, val messages: @Composable () -> Unit)

@Composable
fun crashCountText(state: DiagnosisState): String? =
    if (state.unsaved > 0) pluralStringResource(R.plurals.diagnosis_crashes, state.unsaved, state.unsaved).replace(' ', '\u00A0') else null

@Composable
fun rememberDiagnosis(): DiagnosisState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val version = versionText()
    var errorMessage by rememberSaveable { mutableStateOf<Int?>(null) }
    var unsaved by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        val count = withContext(Dispatchers.IO) { Diagnosis.unsaved(context) }
        if (unsaved == null) unsaved = count
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    Diagnosis.save(context, uri) {
                        Diagnosis.header(context, "Private DNS diagnosis", version) + state(context)
                    }
                }.isSuccess
            }
            if (saved) {
                unsaved = 0
                Toast.makeText(context, R.string.diagnosis_saved, Toast.LENGTH_SHORT).show()
            } else {
                errorMessage = R.string.diagnosis_error
            }
        }
    }
    return DiagnosisState(
        unsaved ?: 0,
        save = {
            val name = "Diagnose_PrivateDNS_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd-HH.mm.ss")) + ".txt"
            when (startExternal { launcher.launch(name) }) {
                ExternalStart.OPENED -> Unit
                ExternalStart.MISSING -> errorMessage = R.string.no_file_picker
                ExternalStart.BLOCKED -> errorMessage = R.string.external_open_denied
            }
        },
        messages = {
            errorMessage?.let { MessageDialog(stringResource(R.string.diagnosis_save), stringResource(it)) { errorMessage = null } }
        },
    )
}

private fun state(context: Context): String = buildString {
    val granted = context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
    appendLine("Write secure settings: " + if (granted) "granted" else "denied")
    appendLine("Private DNS mode: " + (Settings.Global.getString(context.contentResolver, "private_dns_mode") ?: "unset"))
}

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

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import digital.boll.privatedns.R

internal fun Context.openAppSettings(action: String) {
    val intent = Intent(action, Uri.fromParts("package", packageName, null))
    openExternal(intent, R.string.app_settings_unavailable)
}

internal fun Context.openExternal(intent: Intent, missing: Int, denied: Int = R.string.external_open_denied) {
    val message = when (startExternal { startActivity(intent) }) {
        ExternalStart.OPENED -> return
        ExternalStart.MISSING -> missing
        ExternalStart.BLOCKED -> denied
    }
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

interface ToastActions {
    fun showToast(message: String, short: Boolean = false)
}

object NoOpToastActions : ToastActions {
    override fun showToast(message: String, short: Boolean) = Unit
}

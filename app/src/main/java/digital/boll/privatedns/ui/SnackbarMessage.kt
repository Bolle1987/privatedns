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

import android.content.res.Resources
import digital.boll.privatedns.R
import digital.boll.privatedns.datastore.DnsProvider

sealed interface SnackbarMessage

sealed interface TextMessage : SnackbarMessage {
    fun getMessage(resources: Resources): String
}

object NoPermissionMessage : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.toast_no_permission)
    }
}

object TileAddedMessage : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.tile_added)
    }
}

object TileAlreadyAddedMessage : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.tile_already_added)
    }
}

class TileNotAddedMessage(private val resultCode: Int) : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.tile_not_added, resultCode)
    }
}

object ShizukuPermissionDenied : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.shizuku_permission_denied)
    }
}

object WriteSecureSettingPermissionGrantedUsingShizuku : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.permission_granted_using_shizuku)
    }
}

data class DnsProviderDeleted(
    val index: Int,
    val dnsProvider: DnsProvider,
) : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.dns_provider_deleted, dnsProvider.label?.takeIf { it.isNotBlank() } ?: dnsProvider.hostname)
    }
}

object BackupCompleted : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.saved)
    }
}

object BackupFailed : SnackbarMessage

object BackupVerificationFailed : SnackbarMessage

object RestoreCompleted : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getString(R.string.restore_done)
    }
}

data class RestoreCompletedWithSkipped(val skipped: Int) : TextMessage {
    override fun getMessage(resources: Resources): String {
        return resources.getQuantityString(R.plurals.restore_completed_skipped, skipped, skipped)
    }
}

object RestoreFailed : SnackbarMessage

object InvalidBackup : SnackbarMessage

object NothingToRestore : SnackbarMessage

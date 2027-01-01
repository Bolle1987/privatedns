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

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import digital.boll.privatedns.R

fun sendFeedback(context: Context) {
    val build = context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
    val subject = "${context.getString(R.string.system_app_name)} · Build $build · Android ${Build.VERSION.RELEASE}"
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(context.getString(R.string.feedback_address)))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
    context.openExternal(intent, R.string.feedback_no_mail_app)
}

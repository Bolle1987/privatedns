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

package digital.boll.privatedns.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.annotation.CallSuper
import androidx.core.content.pm.ShortcutManagerCompat
import digital.boll.privatedns.PrivateDnsApplication
import digital.boll.privatedns.R
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.shortcut.ShortcutToken
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.util.PrivateDns
import jakarta.inject.Inject
import kotlinx.coroutines.runBlocking

abstract class DnsShortcutActivity : ComponentActivity() {
    @Inject lateinit var privateDns: PrivateDns
    @Inject lateinit var settingsRepository: SettingsRepository

    abstract suspend fun getDnsConfig(): DnsConfiguration?

    protected open fun getNoDnsConfigMessage(): String = getString(R.string.toast_nothing_to_switch)

    @CallSuper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Theme.NoDisplay requires finish() before onResume() returns, hence the blocking read.
        runBlocking { switchDnsFromShortcut() }
        finish()
    }

    private suspend fun switchDnsFromShortcut() {
        val requestToken = runCatching { intent?.getStringExtra(ShortcutToken.EXTRA_TOKEN) }.getOrNull()
        if (!ShortcutToken.isAllowed(settingsRepository.getAllowOtherApps(),
                settingsRepository.getShortcutToken(), requestToken)) {
            showToast(getString(R.string.toast_other_apps_blocked))
            return
        }

        reportShortcutUsed()
        if (!privateDns.hasPermission()) {
            MainActivity.startActivity(this, noPermission = true)
            return
        }

        val dnsConfig = getDnsConfig()
        if (dnsConfig == null) {
            showToast(getNoDnsConfigMessage())
            return
        }
        privateDns.setDnsConfig(dnsConfig)
        if (settingsRepository.getShowShortcutToast()) showToast(dnsConfig)
    }

    private fun showToast(dnsConfig: DnsConfiguration) {
        val message = if (dnsConfig is DnsConfiguration.On) {
            dnsConfig.label.takeUnless { it.isNullOrBlank() } ?: dnsConfig.hostname
        } else {
            getString(dnsConfig.mode.labelResId)
        }
        showToast(message)
    }

    private fun showToast(message: String) {
        val application = this.application
        if (application !is PrivateDnsApplication) return
        application.showToast(message)
    }

    private fun reportShortcutUsed() {
        val shortcutId = runCatching { intent?.getStringExtra(ShortcutToken.EXTRA_SHORTCUT_ID) }.getOrNull()
        if (shortcutId?.startsWith("privatedns.shortcut.") == true) {
            ShortcutManagerCompat.reportShortcutUsed(this, shortcutId)
        }
    }
}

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
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import digital.boll.privatedns.ui.SelectDnsDialog
import digital.boll.privatedns.util.DnsConfiguration
import digital.boll.privatedns.viewmodel.SelectDnsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class SelectDnsActivity : ComponentActivity() {
    private val viewModel: SelectDnsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableTransparentBars()
        super.onCreate(savedInstanceState)

        if (!viewModel.hasPermission()) {
            openApp(noPermission = true)
            return
        }

        setContent {
            SelectDnsDialog(
                configs = viewModel.dnsConfigs,
                currentConfig = viewModel.currentConfig,
                onSelect = this::selectDns,
                openApp = { openApp() },
                onDismiss = this::finish,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDnsState()
    }

    private fun selectDns(dnsConfig: DnsConfiguration) {
        if (!viewModel.selectDns(dnsConfig)) {
            openApp(noPermission = true)
            return
        }
        lifecycleScope.launch {
            delay(100.milliseconds)
            finish()
        }
    }

    private fun openApp(noPermission: Boolean = false) {
        MainActivity.startActivity(this, noPermission)
        finish()
    }
}
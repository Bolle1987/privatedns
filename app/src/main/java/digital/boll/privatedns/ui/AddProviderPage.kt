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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import digital.boll.privatedns.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProviderPage(
    existingHostnames: Collection<String>?,
    onPick: (ProviderPreset) -> Unit,
    onOwn: () -> Unit,
    onBack: () -> Unit,
) {
    val presets = existingHostnames?.let(::availablePresets).orEmpty()
    Scaffold(
        containerColor = pageColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            TopAppBar(
                modifier = Modifier.systemGestureExclusion(),
                navigationIcon = {
                    LabelledIconButton(stringResource(R.string.back), onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
                    }
                },
                title = { HeaderTitle(stringResource(R.string.add_dns_provider)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = pageColor(),
                    scrolledContainerColor = pageColor(),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { padding ->
        androidx.compose.foundation.layout.Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(PaddingValues(bottom = 24.dp)),
        ) {
            SettingsGroup(header = stringResource(R.string.own_provider)) {
                SettingsItem(
                    drawableIcon(R.drawable.ic_add), stringResource(R.string.enter_own_provider), null,
                    onClick = onOwn, action = true,
                )
            }
            if (presets.isNotEmpty()) {
                SettingsGroup(header = stringResource(R.string.popular_providers)) {
                    presets.forEach { preset ->
                        SettingsItem(drawableIcon(R.drawable.ic_dns_on), preset.name, preset.hostname, onClick = { onPick(preset) })
                    }
                }
            }
        }
    }
}

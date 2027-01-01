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

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import digital.boll.privatedns.R
import digital.boll.privatedns.ui.theme.PrivateDnsTheme
import digital.boll.privatedns.ui.theme.AppTypography
import digital.boll.privatedns.ui.theme.dialogBorderStroke
import digital.boll.privatedns.util.DnsConfiguration
import kotlinx.coroutines.delay


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectDnsDialog(
    configs: List<DnsConfiguration>?,
    currentConfig: DnsConfiguration?,
    onSelect: (config: DnsConfiguration) -> Unit,
    openApp: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    if (configs == null) {
        val showProgress by produceState(false) {
            delay(300)
            value = true
        }
        if (!showProgress) {
            BackHandler(onBack = onDismiss)
            return
        }
    }
    PrivateDnsTheme {
        BasicAlertDialog(
            onDismissRequest = onDismiss,
            content = {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    border = dialogBorderStroke(),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 0.dp,
                ) {
                    SelectDnsDialogContent(
                        configs = configs,
                        currentConfig = currentConfig,
                        onSelect = onSelect,
                        openApp = openApp,
                        onDismiss = onDismiss,
                    )
                }
            },
        )
    }
}
@Composable
private fun SelectDnsDialogContent(
    configs: List<DnsConfiguration>?,
    currentConfig: DnsConfiguration?,
    onSelect: (config: DnsConfiguration) -> Unit,
    openApp: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val selectedIndex = configs?.indexOfFirst { config ->
        if (config is DnsConfiguration.On && currentConfig is DnsConfiguration.On) {
            config.hostname.equals(currentConfig.hostname, true)
        } else config == currentConfig
    } ?: -1
    val backgroundColor = if (isSystemInDarkTheme()) {
        MaterialTheme.colorScheme.surfaceBright
    } else {
        MaterialTheme.colorScheme.surfaceDim
    }
    Column(modifier = Modifier
        .heightIn(max = 380.dp)
        .padding(top = 24.dp, bottom = 8.dp)
        .padding(horizontal = 20.dp)
    ) {
        Box(Modifier.weight(weight = 1F, fill = false)) {
            if (configs == null) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (configs?.isEmpty() == true) {
                    item { SecondaryText(stringResource(R.string.no_enabled_dns_modes)) }
                }
                itemsIndexed(
                    items = configs.orEmpty(),
                    key = { index, _ -> index },
                ) { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(if (selectedIndex == index) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                backgroundColor
                            })
                            .clickable(
                                onClick = { onSelect(item) }
                            )
                            .padding(horizontal = 16.dp)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val textColor = if (selectedIndex == index) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        }
                        if (item is DnsConfiguration.On) {
                            val symbol = symbolOf(item.symbol)
                            if (symbol != null) {
                                Icon(
                                    modifier = Modifier.size(24.dp),
                                    painter = painterResource(symbol.drawable),
                                    contentDescription = stringResource(R.string.icon),
                                    tint = textColor,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                        } else {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(id = item.mode.iconResId),
                                contentDescription = stringResource(R.string.icon),
                                tint = textColor,
                            )
                            Spacer(Modifier.width(8.dp))
                        }

                        when (item) {
                            is DnsConfiguration.On -> {
                                Column(Modifier.weight(1F)) {
                                    var hostnameStyle = AppTypography.bodyLarge
                                    if (!item.label.isNullOrBlank()) {
                                        hostnameStyle = AppTypography.bodyMedium

                                        Text(
                                            text = item.label,
                                            color = textColor,
                                            style = AppTypography.bodyLarge
                                        )
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    Text(
                                        text = item.hostname,
                                        color = textColor,
                                        style = hostnameStyle
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    modifier = Modifier.weight(1F),
                                    color = textColor,
                                    text = stringResource(item.mode.labelResId),
                                    style = AppTypography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (openApp != null) TextButton(onClick = openApp) { Text(stringResource(R.string.manage_dns)) }
            Spacer(Modifier.weight(1F))
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (configs?.isEmpty() == true) R.string.close else R.string.cancel))
            }
        }
    }
}

@Preview
@Composable
private fun SelectDnsDialogPreview() {
    val configs = remember {
        mutableStateListOf(
            DnsConfiguration.Off,
            DnsConfiguration.Auto,
            DnsConfiguration.On("one", null, null),
            DnsConfiguration.On("two two two two two two two two two two two two " +
                    "two two two two two two two two two two two two two two two", null, null),
            DnsConfiguration.On("three", "Label for DNS three", null),
            DnsConfiguration.On("four", null, null),
        )
    }
    Surface(Modifier.fillMaxSize()) {
        SelectDnsDialog(
            configs = configs,
            currentConfig = DnsConfiguration.On("one", null, null),
            onSelect = {},
            openApp = {},
            onDismiss = {},
        )
    }
}

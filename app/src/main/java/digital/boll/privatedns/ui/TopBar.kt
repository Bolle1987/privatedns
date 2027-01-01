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

import android.provider.Settings
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import digital.boll.privatedns.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    openHelpDialog: (Boolean) -> Unit,
) {
    val barColors = TopAppBarDefaults.topAppBarColors(
        containerColor = pageColor(),
        scrolledContainerColor = pageColor(),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
    )
    val context = LocalContext.current
    val actions: @Composable RowScope.() -> Unit = {
        LabelledIconButton(stringResource(R.string.help), onClick = { openHelpDialog(true) }) {
            Icon(painterResource(R.drawable.ic_help), stringResource(R.string.help))
        }
        LabelledIconButton(stringResource(R.string.app_info), onClick = {
            context.openAppSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        }) {
            Icon(painterResource(R.drawable.ic_info), stringResource(R.string.app_info))
        }
    }
    TopAppBar(
        title = { HeaderTitle(stringResource(R.string.app_name)) },
        modifier = Modifier.systemGestureExclusion(),
        actions = actions,
        colors = barColors,
    )

}
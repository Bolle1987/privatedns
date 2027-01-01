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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.privatedns.R
import digital.boll.privatedns.ui.theme.Monospace
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HelpDialog(
    openHelpDialogFlow: StateFlow<Boolean>,
    permissionGranted: Boolean,
    openHelpDialog: (Boolean) -> Unit,
) {
    if (openHelpDialogFlow.collectAsStateWithLifecycle().value) {
        HelpSheet(setupFirst = !permissionGranted, onDismiss = { openHelpDialog(false) })
    }
}

@Composable
private fun HelpSheet(setupFirst: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val setup: @Composable () -> Unit = {
        HelpRow(ImageVector.vectorResource(R.drawable.ic_lock), stringResource(R.string.help_permission_title), stringResource(R.string.help_permission))
        HelpRow(ImageVector.vectorResource(R.drawable.ic_apps), stringResource(R.string.help_shizuku_title)) {
            val shizukuName = stringResource(R.string.shizuku)
            val shizukuText = stringResource(R.string.help_shizuku, shizukuName)
            val shizukuUrl = stringResource(R.string.shizuku_url)
            val linkColor = MaterialTheme.colorScheme.primary
            Text(
                buildAnnotatedString {
                    append(shizukuText)
                    val start = shizukuText.indexOf(shizukuName)
                    if (start != -1) {
                        addLink(
                            LinkAnnotation.Url(shizukuUrl, TextLinkStyles(SpanStyle(color = linkColor))),
                            start, start + shizukuName.length,
                        )
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryText(),
            )
        }
        HelpRow(ImageVector.vectorResource(R.drawable.ic_server), stringResource(R.string.help_adb_title)) {
            SecondaryText(stringResource(R.string.help_adb_steps))
            SelectionContainer(Modifier.horizontalScroll(rememberScrollState())) {
                Text(
                    stringResource(R.string.help_adb_command, context.packageName),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = Monospace,
                    softWrap = false,
                )
            }
            SecondaryText(stringResource(R.string.help_adb_after))
        }
    }
    CompositionLocalProvider(LocalChoiceSheet provides true) {
        ChoiceFrame(stringResource(R.string.help), onDismiss) {
            if (setupFirst) setup()
            HelpRow(ImageVector.vectorResource(R.drawable.ic_dns_on), stringResource(R.string.help_usage_title)) {
                SecondaryText(stringResource(R.string.help_usage))
                SecondaryText(stringResource(R.string.help_tile))
                SecondaryText(stringResource(R.string.help_other_apps))
            }
            if (!setupFirst) setup()
            HelpRow(ImageVector.vectorResource(R.drawable.ic_mail), stringResource(R.string.help_feedback_title)) {
                SecondaryText(stringResource(R.string.help_feedback))
                Text(
                    stringResource(R.string.about_feedback),
                    Modifier.clip(RoundedCornerShape(12.dp)).clickable { sendFeedback(context) }.padding(vertical = 4.dp),
                    MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
internal fun HelpRow(icon: ImageVector?, title: String, text: String, accent: Boolean = false, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon == null) AppIconAvatar(24.dp) else Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (accent) Text(text, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
            else SecondaryText(text)
        }
        if (onClick != null) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun HelpRow(icon: ImageVector, title: String, content: @Composable ColumnScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }
    }
}

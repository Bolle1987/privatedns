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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.privatedns.R
import digital.boll.privatedns.viewmodel.MainViewModel
import kotlinx.coroutines.isActive

internal fun canSaveProvider(loaded: Boolean, hostname: CharSequence) = loaded && hostname.isNotBlank()

@Composable
internal fun DnsProviderDialog(
    providersLoaded: Boolean,
    initialHostname: String,
    initialLabel: String?,
    initialSymbol: String?,
    validate: (hostname: String) -> Int?,
    onDismiss: () -> Unit,
    onConfirm: (hostname: String, label: String?, symbol: String?, onSaved: () -> Unit) -> Unit,
    embedded: Boolean = false,
    onChanged: (Boolean) -> Unit = {},
) {

    val textFieldState = rememberTextFieldState(initialText = initialHostname)
    val labelFieldState = rememberTextFieldState(initialText = initialLabel ?: "")

    var rejected by rememberSaveable { mutableStateOf<String?>(null) }
    val current = textFieldState.text.toString()
    val errorMessage = hostnameError(current, rejected, validate)
    LaunchedEffect(current) {
        if (current != rejected) rejected = null
    }

    var selectedSymbol by rememberSaveable { mutableStateOf(symbolOf(initialSymbol)?.key) }
    var showSymbolPage by rememberSaveable { mutableStateOf(false) }
    val changed = current != initialHostname || labelFieldState.text.toString() != initialLabel.orEmpty() ||
        selectedSymbol != symbolOf(initialSymbol)?.key
    SideEffect { onChanged(changed) }
    val scope = rememberCoroutineScope()
    val onSubmit = submit@{
        val hostname = textFieldState.text.toString()
        if (!canSaveProvider(providersLoaded, hostname)) return@submit
        rejected = hostname
        if (validate(hostname) != null) return@submit
        val label = labelFieldState.text.toString()
        val symbol = selectedSymbol
        onConfirm(hostname, label.takeIf { it.isNotBlank() }, symbol) {
            if (scope.isActive && textFieldState.text.toString() == hostname &&
                labelFieldState.text.toString() == label && selectedSymbol == symbol
            ) onDismiss()
        }
    }

    val body: @Composable (Boolean) -> Unit = { scroll ->
        Column(Modifier.dialogContentScroll(scroll, keyboard = !embedded), horizontalAlignment = Alignment.CenterHorizontally) {
            DnsHostnameTextField(
                textFieldState = textFieldState,
                errorMessage = errorMessage,
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                state = labelFieldState,
                inputTransformation = InputTransformation.maxLengthReject(MainViewModel.MAX_LABEL_LENGTH),
                label = { Text(stringResource(R.string.dns_label_hint)) },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    autoCorrectEnabled = true,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { onSubmit() },
                modifier = Modifier.fillMaxWidth().showWholeWhenFocused(),
            )

            Spacer(Modifier.height(4.dp))

            IconChoiceRow(symbol = symbolOf(selectedSymbol), onClick = { showSymbolPage = true })
        }
    }
    val buttons: @Composable () -> Unit = {
        DialogButtons(Modifier, null, listOf(
            { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
            {
                TextButton(enabled = canSaveProvider(providersLoaded, textFieldState.text), onClick = onSubmit) {
                    Text(stringResource(R.string.save))
                }
            },
        ))
    }
    if (embedded) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Column(Modifier.dialogContentScroll(true).padding(20.dp)) {
                body(false)
                Spacer(Modifier.height(16.dp))
                buttons()
            }
        }
    } else {
        KeyboardDialog(onDismiss, title = null, body = body, buttons = buttons, dismissOnClickOutside = false)
    }
    SymbolPickerPage(
        visible = showSymbolPage,
        selectedKey = selectedSymbol,
        onSelect = { selectedSymbol = it; showSymbolPage = false },
        onBack = { showSymbolPage = false },
    )
}

@Composable
private fun IconChoiceRow(symbol: Symbol?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(symbol?.drawable ?: R.drawable.ic_dns_on),
            contentDescription = stringResource(R.string.icon),
            tint = MaterialTheme.colorScheme.onBackground,
        )
        Text(stringResource(R.string.icon), style = MaterialTheme.typography.bodyLarge)
    }
}

internal fun hostnameError(hostname: String, rejected: String?, validate: (String) -> Int?): Int? =
    if (hostname == rejected) validate(hostname) else null

@Composable
private fun DnsHostnameTextField(
    textFieldState: TextFieldState,
    errorMessage: Int?,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    OutlinedTextField(
        state = textFieldState,
        label = { Text(stringResource(R.string.dns_hostname_hint)) },
        isError = errorMessage != null,
        supportingText = errorMessage?.let {
            { Text(text = stringResource(it), color = MaterialTheme.colorScheme.error) }
        },
        inputTransformation = {
            val newText = asCharSequence()
            if (!originalText.contentEquals(newText) && newText.contains(spaceRegex)) {
                val sanitized = newText.replace(spaceRegex, "")
                var cursorIndex = originalSelection.start + sanitized.length - originalText.length
                if (cursorIndex < 0 || cursorIndex > sanitized.length) cursorIndex = sanitized.length
                replace(0, length, sanitized)
                placeCursorBeforeCharAt(cursorIndex)
            }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Next,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .showWholeWhenFocused()
            .focusRequester(focusRequester),
    )
}

private val spaceRegex = "\\s".toRegex()

@Preview
@Composable
private fun DnsProviderDialogPreview() {
    Surface(Modifier.fillMaxSize()) {
        DnsProviderDialog(
            providersLoaded = true,
            initialHostname = "",
            initialLabel = null,
            initialSymbol = null,
            validate = { if (it.isBlank() || it == "test") null else R.string.dns_provider_already_exists },
            onDismiss = {},
            onConfirm = { _, _, _, onSaved -> onSaved() },
        )
    }
}

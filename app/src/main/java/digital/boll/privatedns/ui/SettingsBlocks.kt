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
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.focus.getFocusedRect
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import digital.boll.privatedns.R
import digital.boll.privatedns.ui.theme.dialogBorder
import digital.boll.privatedns.ui.theme.dialogBorderStroke
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.coroutines.flow.first

data class RowStyle(val cards: Boolean, val icons: Boolean, val main: Boolean = false)

val LocalRowStyle = staticCompositionLocalOf { RowStyle(cards = true, icons = false) }

fun rowStyle(list: Boolean) = RowStyle(cards = !list, icons = list)

val LocalRowMark = staticCompositionLocalOf<@Composable (String) -> Modifier> { { Modifier } }

enum class Summary { TEXT, VALUE, WARN }

@Composable
fun secondaryText(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFFA1A1A1) else Color(0xFF6A6A6F)

@Composable
fun pageColor(): Color {
    val colors = MaterialTheme.colorScheme
    val light = colors.background.luminance() > 0.5f
    return if (LocalRowStyle.current.cards && light) colors.surfaceContainer else colors.background
}

@Composable
fun cardColor(): Color {
    val colors = MaterialTheme.colorScheme
    return when {
        !LocalRowStyle.current.cards -> colors.background
        colors.background.luminance() <= 0.5f -> colors.surfaceContainerHigh
        pageColor() == colors.background -> colors.surfaceContainerLowest
        else -> colors.background
    }
}

@Composable
fun cardLine(): Color? {
    val colors = MaterialTheme.colorScheme
    val light = colors.background.luminance() > 0.5f
    return if (LocalRowStyle.current.cards && light && pageColor() == colors.background) colors.outlineVariant else null
}

fun cardShape(first: Boolean, last: Boolean): Shape = RoundedCornerShape(
    topStart = if (first) 24.dp else 0.dp, topEnd = if (first) 24.dp else 0.dp,
    bottomStart = if (last) 24.dp else 0.dp, bottomEnd = if (last) 24.dp else 0.dp,
)

@Composable
fun Modifier.lineAbove(show: Boolean): Modifier {
    if (!show || !LocalRowStyle.current.cards) return this
    val color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    return drawBehind {
        drawLine(color, Offset(16.dp.toPx(), 0f), Offset(size.width - 16.dp.toPx(), 0f), 1.dp.toPx())
    }
}

@Composable
fun SettingsHeader(text: String, modifier: Modifier = Modifier) {
    val style = LocalRowStyle.current
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = if (style.cards) secondaryText() else MaterialTheme.colorScheme.primary,
        modifier = if (style.cards) {
            modifier.padding(start = 28.dp, end = 28.dp, top = 14.dp, bottom = 6.dp)
        } else {
            modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 4.dp)
        },
    )
}

@Composable
fun SettingsHint(text: String, modifier: Modifier = Modifier) {
    val style = LocalRowStyle.current
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = secondaryText(),
        modifier = modifier.padding(horizontal = if (style.cards) 28.dp else 20.dp, vertical = 4.dp),
    )
}

internal val SettingsCardShape = RoundedCornerShape(12.dp)
internal val SettingsMargin = 12.dp
internal val SettingsGap = 8.dp
internal val SettingsPagePadding = PaddingValues(top = SettingsMargin - SettingsGap, bottom = SettingsMargin)

@Composable
fun SettingsGroup(header: String? = null, hint: String? = null, content: @Composable () -> Unit) {
    val style = LocalRowStyle.current
    if (header != null) SettingsHeader(header)
    if (hint != null) SettingsHint(hint)
    if (style.cards) {
        val top = if (header != null || hint != null) 0.dp else SettingsGap
        Box(
            Modifier.padding(start = SettingsMargin, end = SettingsMargin, top = top)
                .fillMaxWidth()
                .clip(SettingsCardShape)
                .background(cardColor())
                .then(cardLine()?.let { Modifier.border(1.dp, it, SettingsCardShape) } ?: Modifier),
        ) {
            DividedColumn(
                inset = if (style.icons) 66.dp else 16.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                content = content,
            )
        }
    } else {
        if (header == null) Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun DividedColumn(inset: Dp, color: Color, content: @Composable () -> Unit) {
    // Written while placing and read while drawing, which always follows; no state needed.
    val lines = remember { mutableListOf<Int>() }
    Layout(
        content = content,
        modifier = Modifier.drawBehind {
            val stroke = 1.dp.toPx()
            lines.forEach { y ->
                val end = Offset(size.width - 16.dp.toPx(), y.toFloat())
                drawLine(color, Offset(inset.toPx(), y.toFloat()), end, stroke)
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        fun switchInset(index: Int): Int {
            if (measurables.getOrNull(index)?.layoutId != "settingsSwitch") return 0
            val free = (placeables[index].height - 32.dp.roundToPx()) / 2
            return (20.dp.roundToPx() - free).coerceAtLeast(0)
        }
        val top = switchInset(0)
        val bottom = switchInset(placeables.lastIndex)
        layout(constraints.maxWidth, top + placeables.sumOf { it.height } + bottom) {
            lines.clear()
            var y = top
            placeables.forEachIndexed { index, placeable ->
                if (index > 0) lines += y
                placeable.placeRelative(0, y)
                y += placeable.height
            }
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector?,
    title: String,
    summary: String?,
    modifier: Modifier = Modifier,
    kind: Summary = Summary.TEXT,
    summaryEnd: String? = null,
    enabled: Boolean = true,
    systemPage: Boolean = false,
    subpage: Boolean = false,
    action: Boolean = false,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val style = LocalRowStyle.current
    val colors = MaterialTheme.colorScheme
    val dim = Modifier.alpha(if (enabled) 1f else 0.38f)
    Row(
        modifier.fillMaxWidth()
            .then(LocalRowMark.current(title))
            .combinedClickable(enabled = enabled && onClick != null, onClick = onClick ?: {}, onLongClick = onLongClick)
            .heightIn(min = if (style.cards && !style.main) 0.dp else 56.dp)
            .padding(
                horizontal = if (style.cards) 16.dp else 20.dp,
                vertical = when {
                    !style.cards -> 12.dp
                    style.main -> 14.dp
                    else -> 11.dp
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (style.cards) 14.dp else 16.dp),
    ) {
        when {
            leading != null -> leading()
            !style.icons -> Unit
            icon == null -> Box(dim) { AppIconAvatar(if (style.cards) 36.dp else 24.dp) }
            style.cards -> Box(
                dim.size(36.dp).background(colors.primary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, Modifier.size(20.dp), tint = colors.primary)
            }
            else -> Icon(icon, null, dim.size(24.dp), tint = colors.primary)
        }
        Column(dim.weight(1f)) {
            SyllableText(
                title,
                MaterialTheme.typography.bodyLarge,
                color = if (action) colors.primary else Color.Unspecified,
            )
            if (!summary.isNullOrEmpty()) {
                val summaryColor = when (kind) {
                    Summary.TEXT -> secondaryText()
                    Summary.VALUE -> colors.primary
                    Summary.WARN -> colors.error
                }
                if (summaryEnd != null) {
                    SyllableText(
                        buildAnnotatedString {
                            append(summary)
                            withStyle(SpanStyle(color = colors.primary)) { append(summaryEnd) }
                        },
                        MaterialTheme.typography.bodyMedium,
                        color = summaryColor,
                    )
                } else if (hasSymbols(summary)) {
                    SymbolText(summary, style = MaterialTheme.typography.bodyMedium, color = summaryColor)
                } else {
                    SyllableText(summary, MaterialTheme.typography.bodyMedium, color = summaryColor)
                }
            }
        }
        if (systemPage) Icon(OpenInNewIcon, null, dim.size(20.dp), tint = secondaryText())
        if (subpage) Icon(ChevronRightIcon, null, dim)
        trailing?.invoke(this)
    }
}

@Composable
fun SettingsChoice(
    icon: ImageVector?,
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) = SettingsItem(
    icon, title, value, kind = if (enabled) Summary.VALUE else Summary.TEXT,
    enabled = enabled, onClick = onClick, modifier = modifier,
)

@Composable
fun SettingsToggle(
    icon: ImageVector?,
    title: String,
    summary: String?,
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    extra: (@Composable RowScope.() -> Unit)? = null,
    onChange: (Boolean) -> Unit,
) {
    var on by remember(checked) { mutableStateOf(checked) }
    val set = { value: Boolean -> on = value; onChange(value) }
    val asSwitch = modifier.semantics(mergeDescendants = true) {
        role = Role.Switch
        toggleableState = ToggleableState(on)
    }
    SettingsItem(
        icon, title, summary, enabled = enabled, onClick = { set(!on) }, onLongClick = onLongClick,
        modifier = asSwitch.layoutId("settingsSwitch"), leading = leading,
    ) {
        extra?.invoke(this)
        SettingsSwitch(checked = on, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
internal fun SettingsSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = SwitchDefaults.colors()
    Switch(
        checked = checked, onCheckedChange = onCheckedChange, enabled = enabled,
        modifier = if (enabled) modifier else modifier.alpha(0.38f),
        colors = colors.copy(
            disabledCheckedThumbColor = colors.checkedThumbColor,
            disabledCheckedTrackColor = colors.checkedTrackColor,
            disabledCheckedBorderColor = colors.checkedBorderColor,
            disabledCheckedIconColor = colors.checkedIconColor,
            disabledUncheckedThumbColor = colors.uncheckedThumbColor,
            disabledUncheckedTrackColor = colors.uncheckedTrackColor,
            disabledUncheckedBorderColor = colors.uncheckedBorderColor,
            disabledUncheckedIconColor = colors.uncheckedIconColor,
        ),
    )
}

@Composable
fun SettingsSplitToggle(
    icon: ImageVector?,
    title: String,
    value: String,
    checked: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    var on by remember(checked) { mutableStateOf(checked) }
    val set = { value: Boolean -> on = value; onChange(value) }
    SettingsItem(
        icon, title, value, kind = if (on && enabled) Summary.VALUE else Summary.TEXT, enabled = enabled, onClick = onOpen, modifier = modifier,
    ) {
        VerticalDivider(Modifier.height(32.dp).padding(end = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitch(checked = on, onCheckedChange = set, enabled = enabled, modifier = Modifier.semantics { contentDescription = title })
    }
}

class Segment<T>(val value: T, val label: String, val icon: ImageVector? = null, val enabled: Boolean = true)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SettingsSegments(
    icon: ImageVector,
    title: String,
    options: List<Segment<T>>,
    selected: T,
    modifier: Modifier = Modifier,
    mark: Boolean = true,
    titleStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    onSelect: (T) -> Unit,
) {
    val style = LocalRowStyle.current
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().then(if (mark) LocalRowMark.current(title) else Modifier).padding(
            horizontal = if (style.cards) 16.dp else 20.dp,
            vertical = if (style.cards && !style.main) 11.dp else 12.dp,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (style.cards) 14.dp else 16.dp),
        ) {
            RowIcon(icon)
            Text(title, style = titleStyle)
        }
        SegmentRow(
            labels = options.map { it.label },
            selected = options.indexOfFirst { it.value == selected },
            onSelect = { onSelect(options[it].value) },
            modifier = Modifier.padding(top = 8.dp),
            icons = options.map { it.icon },
            enabled = options.map { it.enabled },
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = colors.primaryContainer,
                activeContentColor = colors.onPrimaryContainer,
                disabledActiveContainerColor = colors.primaryContainer,
            ),
        )
    }
}

@Composable
private fun RowIcon(icon: ImageVector) {
    val style = LocalRowStyle.current
    val colors = MaterialTheme.colorScheme
    if (!style.icons) return
    if (style.cards) {
        Box(
            Modifier.size(36.dp).background(colors.primary.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(20.dp), tint = colors.primary)
        }
    } else {
        Icon(icon, null, Modifier.size(24.dp), tint = colors.primary)
    }
}

@Composable
fun SliderItem(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(indent: Dp) -> Unit,
) {
    val style = LocalRowStyle.current
    val indent = when {
        !style.icons -> 0.dp
        style.cards -> 50.dp
        else -> 40.dp
    }
    Column(
        modifier.fillMaxWidth().then(LocalRowMark.current(title)).padding(
            horizontal = if (style.cards) 16.dp else 20.dp,
            vertical = if (style.cards && !style.main) 11.dp else 12.dp,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (style.cards) 14.dp else 16.dp),
        ) {
            RowIcon(icon)
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        }
        content(indent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    marks: List<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val card = cardColor()
    val rest = colors.primary.copy(alpha = 0.3f).compositeOver(card)
    val sliderState = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
    sliderState.value = value
    Slider(
        state = sliderState,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        thumb = { Box(Modifier.size(24.dp).background(card, CircleShape).border(3.dp, colors.primary, CircleShape)) },
        track = { state ->
            Canvas(Modifier.fillMaxWidth().height(24.dp)) {
                val y = size.height / 2
                val x = state.coercedValueAsFraction * size.width
                drawLine(rest, Offset(0f, y), Offset(size.width, y), 4.dp.toPx(), StrokeCap.Round)
                drawLine(colors.primary, Offset(0f, y), Offset(x, y), 4.dp.toPx(), StrokeCap.Round)
                marks.forEach { fraction ->
                    val center = Offset(fraction * size.width, y)
                    drawCircle(card, 6.dp.toPx(), center)
                    drawCircle(if (center.x <= x) colors.primary else rest, 4.dp.toPx(), center)
                }
            }
        },
    )
}

@Composable
fun AppIconAvatar(size: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val icon = remember(px) { launcherIcon(context).toBitmap(px, px).asImageBitmap() }
    Image(icon, null, modifier.size(size).clip(RoundedCornerShape(size * 0.24f)))
}

fun launcherIcon(context: Context): Drawable {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.packageName)
    return pm.queryIntentActivities(launcher, 0).firstOrNull()?.loadIcon(pm)
        ?: pm.getApplicationIcon(context.packageName)
}

@Composable
fun EmptyIcon(modifier: Modifier = Modifier) = AppIconAvatar(56.dp, modifier.alpha(0.4f))

val LocalChoiceSheet = staticCompositionLocalOf { false }
val LocalOverHome = staticCompositionLocalOf { false }

@Composable
fun PlainSheetNavigationBar() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    SideEffect { window?.isNavigationBarContrastEnforced = false }
}

@Composable
fun choiceDetailText(): Color = LocalContentColor.current.copy(alpha = 0.75f)

@OptIn(ExperimentalMaterial3Api::class)
private val LocalChoiceSheetState = staticCompositionLocalOf<SheetState?> { null }

private val ChoiceTextStyle = androidx.compose.material3.Typography().bodyLarge

private const val ChoiceTitleShrinkMin = 0.85f

@Composable
private fun ChoiceTitle(title: String, style: TextStyle, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val fitted = remember(title, style, width) {
            generateSequence(style.fontSize.value) { it - 0.5f }.takeWhile { it >= style.fontSize.value * ChoiceTitleShrinkMin }
                .map { style.copy(fontSize = it.sp) }
                .firstOrNull { measurer.measure(title, it, maxLines = 1, softWrap = false).size.width <= width }
        }
        if (fitted != null) Text(title, style = fitted, maxLines = 1) else SyllableText(title, style.copy(lineBreak = LineBreak.Heading))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChoiceFrame(
    title: String,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    confirm: (@Composable () -> Unit)? = null,
    dismissText: String = stringResource(R.string.cancel),
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    keyboard: Boolean = footer != null,
    neutral: (@Composable () -> Unit)? = null,
    titleAction: (@Composable () -> Unit)? = null,
    wide: Boolean = false,
    header: (@Composable () -> Unit)? = null,
    scrollContent: Boolean = true,
    fixedTitle: Boolean = false,
    dismissEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalChoiceSheet.current) {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            modifier = if (LocalOverHome.current) Modifier.statusBarsPadding() else Modifier,
            sheetState = sheetState,
            dragHandle = { if (!keyboard || !WindowInsets.isImeVisible) BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 0.dp,
            properties = if (LocalOverHome.current) {
                ModalBottomSheetProperties(
                    isAppearanceLightStatusBars = false,
                    isAppearanceLightNavigationBars = MaterialTheme.colorScheme.onSurface.luminance() < 0.5f,
                )
            } else {
                ModalBottomSheetProperties()
            },
        ) {
            PlainSheetNavigationBar()
            val keyboardOpen = WindowInsets.isImeVisible
            BoxWithConstraints {
                val compact = keyboard && keyboardDialogCompact(maxHeight)
                val scrollAround = compact && scrollContent
                val scrollActions = keyboardOpen && scrollAround && maxHeight < KeyboardDialogShortForm
                val scroll = rememberScrollState()
                val focused = remember { FocusedField() }
                ShowFocusedField(keyboardOpen && scrollAround, scroll, focused)
                val space = if (compact) KeyboardDialogCompactPadding else 8.dp
                val heading: @Composable () -> Unit = {
                    if (titleAction != null) {
                        Row(Modifier.padding(start = 24.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            ChoiceTitle(title, MaterialTheme.typography.titleLarge, Modifier.weight(1f))
                            titleAction()
                        }
                    } else if (title.isNotBlank()) {
                        ChoiceTitle(title, MaterialTheme.typography.titleLarge, Modifier.padding(horizontal = 24.dp))
                    }
                    if (subtitle != null) SecondaryText(subtitle, Modifier.padding(horizontal = 24.dp))
                    if (title.isNotBlank() || subtitle != null) {
                        HorizontalDivider(Modifier.padding(start = 24.dp, end = 24.dp, top = if (compact) space else 12.dp))
                    }
                }
                val actions: @Composable () -> Unit = {
                    if (confirm != null || neutral != null) {
                        DialogButtons(Modifier.padding(horizontal = 16.dp), neutral, listOfNotNull<@Composable () -> Unit>({ TextButton(onClick = onDismiss, enabled = dismissEnabled) { Text(dismissText) } }, confirm))
                    }
                }
                Column {
                    if (fixedTitle) heading()
                    val form = Modifier.weight(1f, fill = false)
                    KeyboardScrollColumn(scrollAround, scroll, form.trackFocus(focused)) {
                        if (!fixedTitle) heading()
                        if (header != null) Box(Modifier.padding(start = 12.dp, end = 12.dp, top = space)) { header() }
                        CompositionLocalProvider(LocalChoiceSheetState provides sheetState) {
                            val options = (if (scrollAround) Modifier else Modifier.weight(1f, fill = false))
                                .dialogContentScroll(!scrollAround && scrollContent, keyboard && scrollContent)
                            Column(options.padding(horizontal = 12.dp, vertical = space), content = content)
                        }
                        if (footer != null) {
                            Column(Modifier.padding(horizontal = 28.dp), content = footer)
                            if (scrollAround) Spacer(Modifier.height(space))
                        }
                        if (scrollActions) actions()
                    }
                    if (!scrollActions) actions()
                    Spacer(Modifier.height(if (compact) space else 16.dp))
                }
            }
        }
    } else {
        val line: @Composable () -> Unit = if (titleAction == null) ({ ChoiceTitle(title, LocalTextStyle.current) }) else ({
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChoiceTitle(title, LocalTextStyle.current, Modifier.weight(1f))
                titleAction()
            }
        })
        val heading: (@Composable () -> Unit)? = if (title.isBlank() && subtitle == null) null else ({
            if (subtitle == null) {
                line()
            } else {
                Column {
                    line()
                    SecondaryText(subtitle)
                }
            }
        })
        val body: @Composable (scroll: Boolean) -> Unit = { scroll ->
            ProvideTextStyle(ChoiceTextStyle.copy(fontFamily = MaterialTheme.typography.bodyLarge.fontFamily)) {
                val options = Modifier.dialogContentScroll(scroll && scrollContent, keyboard && scrollContent)
                if (footer == null && header == null) {
                    Column(options, content = content)
                } else {
                    Column {
                        header?.invoke()
                        Column(if (scroll) Modifier.weight(1f, fill = false).then(options) else options, content = content)
                        footer?.invoke(this)
                    }
                }
            }
        }
        val plainConfirm = confirm ?: { TextButton(onClick = onDismiss, enabled = dismissEnabled) { Text(dismissText) } }
        val plainDismiss: (@Composable () -> Unit)? = if (confirm != null) ({ TextButton(onClick = onDismiss, enabled = dismissEnabled) { Text(dismissText) } }) else null
        val confirmButton: @Composable () -> Unit = { DialogButtons(Modifier, neutral, listOfNotNull(plainDismiss, plainConfirm)) }
        if (keyboard) {
            KeyboardDialog(onDismiss, heading, body, confirmButton, scrollContent, fixedTitle = fixedTitle, wide = wide)
        } else {
            AlertDialog(
                modifier = (if (wide) Modifier.padding(horizontal = 24.dp) else Modifier).dialogBorder(),
                properties = DialogProperties(usePlatformDefaultWidth = !wide),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                textContentColor = MaterialTheme.colorScheme.onSurface,
                onDismissRequest = onDismiss,
                title = heading,
                text = { body(true) },
                confirmButton = confirmButton,
            )
        }
    }
}

private val DialogButtonFontSizeMin = 12.sp

private val DialogButtonDividerWidth = 1.dp

private val DialogButtonDividerHeight = 20.dp

// Each button must emit one layout node: it is composed once per font size, and only the largest set that fits in one row is placed.
@Composable
internal fun DialogButtons(modifier: Modifier, neutral: (@Composable () -> Unit)?, buttons: List<@Composable () -> Unit>) {
    val typography = MaterialTheme.typography
    val label = typography.labelLarge
    val sizes = remember(label.fontSize) {
        generateSequence(label.fontSize.value) { it - 0.5f }.takeWhile { it >= DialogButtonFontSizeMin.value }.toList().ifEmpty { listOf(label.fontSize.value) }
    }
    val all = listOfNotNull(neutral) + buttons
    // Written while placing, read while drawing; drawing always follows the placement of the same frame.
    val dividers = remember { mutableListOf<Int>() }
    val line = MaterialTheme.colorScheme.outlineVariant
    val drawn = modifier.fillMaxWidth().drawBehind {
        val w = DialogButtonDividerWidth.toPx()
        val h = DialogButtonDividerHeight.toPx()
        dividers.forEach { x -> drawRect(line, Offset(x - w / 2, (size.height - h) / 2), Size(w, h)) }
    }
    Layout({
        sizes.forEach { size ->
            MaterialTheme(typography = typography.copy(labelLarge = label.copy(fontSize = size.sp))) { all.forEach { it() } }
        }
    }, drawn) { measurables, constraints ->
        val width = constraints.maxWidth
        val sets = measurables.chunked(all.size)
        val fitting = sets.firstOrNull { set -> set.sumOf { it.maxIntrinsicWidth(constraints.maxHeight) } <= width }
        val oneRow = fitting != null
        val shown = (fitting ?: sets.first()).map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val height = if (oneRow) shown.maxOf { it.height } else shown.sumOf { it.height }
        dividers.clear()
        layout(width, height) {
            if (oneRow) {
                var x = width - shown.drop(if (neutral != null) 1 else 0).sumOf { it.width }
                val lefts = shown.mapIndexed { i, button -> if (i == 0 && neutral != null) 0 else x.also { x += button.width } }
                shown.forEachIndexed { i, button -> button.placeRelative(lefts[i], (height - button.height) / 2) }
                if (shown.size > 2) for (i in 1 until shown.size) {
                    val between = (lefts[i - 1] + shown[i - 1].width + lefts[i]) / 2
                    dividers += if (layoutDirection == LayoutDirection.Rtl) width - between else between
                }
            } else {
                var y = 0
                shown.asReversed().forEach { button ->
                    button.placeRelative(width - button.width, y)
                    y += button.height
                }
            }
        }
    }
}

private val KeyboardGap = 16.dp

private val KeyboardDialogCompact = 240.dp

private val KeyboardDialogCompactPadding = 4.dp

private val KeyboardDialogShortForm = 128.dp

internal fun keyboardDialogCompact(height: Dp, gap: Dp = 0.dp): Boolean = height - gap < KeyboardDialogCompact

private val FocusedFieldMargin = 24.dp

private val FocusedFieldLabel = 8.sp

internal class FocusedField {
    internal var target: FocusTargetModifierNode? = null
    internal var whole: DelegatableNode? = null
    var moves by mutableIntStateOf(0)

    suspend fun showIn(scroll: ScrollState) {
        val node = target?.takeIf { it.node.isAttached } ?: return
        val rect = whole?.takeIf { it.node.isAttached }
            ?.let { node.requireLayoutCoordinates().localBoundingBoxOf(it.requireLayoutCoordinates(), clipBounds = false) }
            ?: node.getFocusedRect() ?: return
        val viewport = scroll.viewportSize
        if (viewport == 0) return
        val margin = with(node.requireDensity()) { FocusedFieldMargin.roundToPx() + FocusedFieldLabel.roundToPx() }
        val bottomGap = with(node.requireDensity()) { KeyboardDialogCompactPadding.roundToPx() }
        val fieldTop = floor(rect.top).toInt()
        val fieldBottom = ceil(rect.bottom).toInt()
        val viewportTop = scroll.value
        val viewportBottom = viewportTop + viewport
        if (fieldTop >= viewportTop && fieldBottom + bottomGap <= viewportBottom) return
        val top = minOf(maxOf(fieldTop - margin, fieldBottom + bottomGap - viewport), fieldTop)
            .coerceIn(0, scroll.maxValue)
        if (top == viewportTop) return
        // A text field's own bring-into-view scroll would cancel a plain scrollTo and end the collecting effect.
        scroll.scroll(MutatePriority.PreventUserInput) { scrollBy((top - scroll.value).toFloat()) }
    }
}

@Composable
private fun ShowFocusedField(enabled: Boolean, scroll: ScrollState, focused: FocusedField) {
    LaunchedEffect(enabled, scroll, focused) {
        if (enabled) {
            snapshotFlow { Triple(scroll.maxValue, scroll.viewportSize, focused.moves) }.collect { focused.showIn(scroll) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Modifier.dialogContentScroll(scroll: Boolean, keyboard: Boolean = true): Modifier {
    if (!keyboard) return if (scroll) verticalScroll(rememberScrollState()) else this
    val state = rememberScrollState()
    val focused = remember { FocusedField() }
    ShowFocusedField(scroll && WindowInsets.isImeVisible, state, focused)
    val content = if (scroll) verticalScroll(state) else this
    return content.trackFocus(focused)
}

private object FocusedFieldKey

private class FocusedFieldNode(var field: FocusedField) : DelegatingNode(), TraversableNode {
    val target = delegate(FocusTargetModifierNode(Focusability.Never))
    override val traverseKey = FocusedFieldKey

    override fun onAttach() {
        field.target = target
    }
}

private class FocusedFieldElement(val field: FocusedField) : ModifierNodeElement<FocusedFieldNode>() {
    override fun create() = FocusedFieldNode(field)

    override fun update(node: FocusedFieldNode) {
        node.field = field
        field.target = node.target
    }

    override fun equals(other: Any?) = other is FocusedFieldElement && other.field === field

    override fun hashCode() = field.hashCode()
}

internal fun Modifier.trackFocus(field: FocusedField): Modifier =
    this then FocusedFieldElement(field) then Modifier.onFocusEvent { field.moves++ }

private class WholeFieldNode : Modifier.Node(), FocusEventModifierNode {
    override fun onFocusEvent(focusState: FocusState) {
        var ancestor = findNearestAncestor(FocusedFieldKey) as? FocusedFieldNode
        while (ancestor != null) {
            val field = ancestor.field
            if (focusState.isFocused && field.whole !== this) {
                field.whole = this
                field.moves++
            } else if (!focusState.isFocused && field.whole === this) {
                field.whole = null
                field.moves++
            }
            ancestor = ancestor.findNearestAncestor(FocusedFieldKey) as? FocusedFieldNode
        }
    }
}

private object WholeFieldElement : ModifierNodeElement<WholeFieldNode>() {
    override fun create() = WholeFieldNode()

    override fun update(node: WholeFieldNode) = Unit

    override fun equals(other: Any?) = other === this

    override fun hashCode() = 0
}

// A text field built on TextFieldState reports only its cursor as the focused rect.
internal fun Modifier.showWholeWhenFocused(): Modifier = this then WholeFieldElement

@Composable
internal fun KeyboardScrollColumn(
    compact: Boolean,
    scroll: ScrollState,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        (if (compact) Modifier.verticalScroll(scroll) else Modifier).then(modifier),
        content = content,
    )
}

// Fills its window, so the window and its insets keep still while the keyboard comes and goes.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun KeyboardDialog(
    onDismiss: () -> Unit,
    title: (@Composable () -> Unit)?,
    body: @Composable (scroll: Boolean) -> Unit,
    buttons: @Composable () -> Unit,
    scrollContent: Boolean = true,
    horizontalPadding: Dp = 24.dp,
    fixedTitle: Boolean = false,
    dismissOnClickOutside: Boolean = true,
    wide: Boolean = false,
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        properties = DialogProperties(
            dismissOnClickOutside = dismissOnClickOutside, usePlatformDefaultWidth = !wide, decorFitsSystemWindows = false,
        ),
    ) {
        val keyboardOpen = WindowInsets.isImeVisible
        val outside = if (dismissOnClickOutside) Modifier.pointerInput(onDismiss) { detectTapGestures { onDismiss() } } else Modifier
        BoxWithConstraints(outside, contentAlignment = Alignment.Center) {
            val gap = if (keyboardOpen) KeyboardGap else 0.dp
            val compact = keyboardDialogCompact(maxHeight, gap)
            val scrollAround = compact && scrollContent
            val shortForm = keyboardOpen && scrollAround && maxHeight < KeyboardDialogShortForm
            val pinTitle = fixedTitle && !shortForm
            val scrollActions = shortForm || keyboardOpen && scrollAround && fixedTitle
            val scroll = rememberScrollState()
            val focused = remember { FocusedField() }
            ShowFocusedField(keyboardOpen && scrollAround, scroll, focused)
            Surface(
                Modifier.padding(bottom = if (compact) 0.dp else gap).widthIn(min = 280.dp, max = 560.dp)
                    .pointerInput(Unit) { detectTapGestures {} },
                shape = AlertDialogDefaults.shape,
                border = dialogBorderStroke(),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                val space = if (compact) KeyboardDialogCompactPadding else 24.dp
                val heading: @Composable () -> Unit = {
                    if (title != null) {
                        ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                            Box(Modifier.padding(bottom = if (compact) space else 16.dp)) { title() }
                        }
                    }
                }
                val actions: @Composable ColumnScope.() -> Unit = {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) {
                        ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                            FlowRow(
                                Modifier.align(Alignment.End),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) { buttons() }
                        }
                    }
                }
                Column(Modifier.padding(horizontal = horizontalPadding, vertical = space)) {
                    if (pinTitle) heading()
                    val form = Modifier.weight(1f, fill = false)
                    KeyboardScrollColumn(scrollAround, scroll, form.trackFocus(focused)) {
                        if (!pinTitle) heading()
                        Box(
                            if (scrollAround) Modifier.padding(bottom = space)
                            else Modifier.weight(1f, fill = false).padding(bottom = space),
                        ) {
                            body(!scrollAround)
                        }
                        if (scrollActions) actions()
                    }
                    if (!scrollActions) actions()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceOption(
    selected: Boolean,
    onClick: () -> Unit,
    multiple: Boolean = false,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    centerContent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val chosen = remember { BringIntoViewRequester() }
    val sheet = LocalChoiceSheetState.current
    if (selected && !multiple) LaunchedEffect(Unit) {
        if (sheet != null) snapshotFlow { sheet.currentValue }.first { it == SheetValue.Expanded }
        withFrameNanos { }
        chosen.bringIntoView()
    }
    val pick = if (multiple) {
        Modifier.toggleable(selected, enabled = enabled, role = Role.Checkbox) { onClick() }
    } else {
        Modifier.selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
    }.alpha(if (enabled) 1f else 0.38f).bringIntoViewRequester(chosen)
    val firstLine = with(LocalDensity.current) {
        LocalTextStyle.current.lineHeight.takeIf { it.isSp }?.toDp() ?: 24.dp
    }
    Row(
        Modifier.fillMaxWidth().then(pick).heightIn(min = 38.dp)
            .padding(horizontal = if (LocalChoiceSheet.current) 16.dp else 0.dp, vertical = 4.dp),
        verticalAlignment = if (centerContent) Alignment.CenterVertically else Alignment.Top,
    ) {
        Box(Modifier.heightIn(min = firstLine), contentAlignment = Alignment.Center) {
            if (multiple) {
                Checkbox(checked = selected, onCheckedChange = null)
            } else {
                RadioButton(selected = selected, onClick = null)
            }
        }
        if (leading != null) {
            Spacer(Modifier.width(12.dp))
            leading()
        }
        Column(Modifier.padding(start = 12.dp), content = content)
    }
}

@Composable
fun TriStateOption(
    state: ToggleableState,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val firstLine = with(LocalDensity.current) {
        LocalTextStyle.current.lineHeight.takeIf { it.isSp }?.toDp() ?: 24.dp
    }
    val side = if (LocalChoiceSheet.current) 16.dp else 0.dp
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).triStateToggleable(state, role = Role.Checkbox, onClick = onClick)
                .heightIn(min = if (trailing == null) 38.dp else 48.dp).wrapContentHeight()
                .padding(start = side, end = if (trailing == null) side else 0.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(Modifier.heightIn(min = firstLine), contentAlignment = Alignment.Center) {
                TriStateCheckbox(state, onClick = null)
            }
            Column(Modifier.padding(start = 12.dp), content = content)
        }
        trailing?.invoke()
    }
}

@Composable
fun ChoiceToggle(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val sheet = LocalChoiceSheet.current
    if (sheet) HorizontalDivider(Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    val firstLine = with(LocalDensity.current) {
        LocalTextStyle.current.lineHeight.takeIf { it.isSp }?.toDp() ?: 24.dp
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onChange)
            .alpha(if (enabled) 1f else 0.38f)
            .heightIn(min = 38.dp)
            .padding(horizontal = if (sheet) 16.dp else 0.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.heightIn(min = firstLine), contentAlignment = Alignment.Center) {
            Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        Column(Modifier.padding(start = 12.dp), content = content)
    }
}

@Composable
fun ChoiceNote(text: String, top: Dp = 8.dp, bottom: Dp = 0.dp) {
    val side = if (LocalChoiceSheet.current) 16.dp else 0.dp
    SecondaryText(text, Modifier.padding(start = side, end = side, top = top, bottom = bottom))
}

@Composable
fun <T> ChoiceDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    describe: (T) -> String? = { null },
    leading: (@Composable (T) -> Unit)? = null,
    footer: String? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
) {
    ChoiceFrame(title, onDismiss) {
        options.forEach { (value, label) ->
            val front: (@Composable () -> Unit)? = leading?.let { { it(value) } }
            ChoiceOption(value == selected, { onSelect(value); onDismiss() }, leading = front) {
                SyllableText(label, LocalTextStyle.current)
                describe(value)?.let {
                    val color = choiceDetailText()
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = color)
                }
            }
        }
        if (footer != null) ChoiceNote(footer)
        action?.invoke(this)
    }
}

@Composable
fun <T> MultiChoiceDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: Set<T>,
    onConfirm: (Set<T>) -> Unit,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    minSelected: Int = 0,
) {
    var places by rememberSaveable(stateSaver = Saver<Set<Int>, IntArray>({ it.toIntArray() }, { it.toSet() })) {
        mutableStateOf(options.indices.filter { options[it].first in selected }.toSet())
    }
    ChoiceFrame(
        title, onDismiss, subtitle,
        confirm = {
            TextButton(
                onClick = { onConfirm(places.mapNotNull { options.getOrNull(it)?.first }.toSet()); onDismiss() },
                enabled = places.size >= minSelected,
            ) {
                Text(stringResource(R.string.ok))
            }
        },
    ) {
        options.forEachIndexed { place, (_, label) ->
            val checked = place in places
            ChoiceOption(checked, { places = if (checked) places - place else places + place }, multiple = true) {
                SyllableText(label, LocalTextStyle.current)
            }
        }
    }
}

@Composable
internal fun selectionLineHeight(style: TextStyle): Dp {
    val height = rememberTextMeasurer().measure(" ", style, maxLines = 1).size.height
    return with(LocalDensity.current) { height.toDp() }
}

val ToggleOrderPageRow = 48.dp

@Composable
fun <T : Any> ToggleOrderList(
    items: List<T>,
    onMove: (item: T, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    label: (T) -> String = { it.toString() },
    checked: (T) -> Boolean = { false },
    onCheckedChange: (T, Boolean) -> Unit = { _, _ -> },
    selectable: (T) -> Boolean = { true },
    onMoveEnd: () -> Unit = {},
    minHeight: Dp = 48.dp,
    start: Dp = if (LocalChoiceSheet.current) 16.dp else 0.dp,
    row: @Composable (index: Int) -> Modifier = { Modifier },
    showCheckbox: Boolean = true,
    onClick: ((T) -> Unit)? = null,
    delete: Pair<String, (T) -> Unit>? = null,
    extra: (@Composable (T) -> Unit)? = null,
    rowContent: (@Composable (
        item: T,
        dragHandle: @Composable (Modifier) -> Unit,
        deleteButton: (@Composable (Modifier) -> Unit)?,
    ) -> Unit)? = null,
) {
    val moveLabel = stringResource(R.string.reorder_handle)
    val upLabel = stringResource(R.string.reorder_up)
    val downLabel = stringResource(R.string.reorder_down)
    val current by rememberUpdatedState(items)
    val move by rememberUpdatedState(onMove)
    val moved by rememberUpdatedState(onMoveEnd)
    var dragged by remember { mutableStateOf<T?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    Column(modifier) {
        items.forEachIndexed { index, item ->
            key(item) {
                var height by remember { mutableIntStateOf(1) }
                val isDragged = dragged == item
                val dragHandle: @Composable (Modifier) -> Unit = { handleModifier ->
                    Box(
                        handleModifier
                            .pointerInput(item) {
                                detectVerticalDragGestures(
                                    onDragStart = { dragged = item; offset = 0f },
                                    onDragEnd = { dragged = null; offset = 0f; moved() },
                                    onDragCancel = { dragged = null; offset = 0f; moved() },
                                ) { change, amount ->
                                    change.consume()
                                    offset += amount
                                    val at = current.indexOf(item)
                                    if (offset > height / 2f && at < current.lastIndex) {
                                        move(item, at + 1)
                                        offset -= height
                                    } else if (offset < -height / 2f && at > 0) {
                                        move(item, at - 1)
                                        offset += height
                                    }
                                }
                            }
                            .semantics {
                                contentDescription = moveLabel
                                customActions = buildList {
                                    if (index > 0) {
                                        add(CustomAccessibilityAction(upLabel) { move(item, index - 1); moved(); true })
                                    }
                                    if (index < items.lastIndex) {
                                        add(CustomAccessibilityAction(downLabel) { move(item, index + 1); moved(); true })
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) { Icon(DragHandleIcon, null) }
                }
                ToggleOrderRow(
                    item = item,
                    label = label,
                    checked = showCheckbox && checked(item),
                    enabled = selectable(item),
                    onCheckedChange = onCheckedChange,
                    modifier = row(index)
                        .zIndex(if (isDragged) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragged) offset else 0f
                            shadowElevation = if (isDragged) 8.dp.toPx() else 0f
                            shape = RoundedCornerShape(8.dp)
                            clip = isDragged
                        }
                        .background(
                            if (isDragged) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
                        )
                        .onSizeChanged { height = it.height },
                    showCheckbox = showCheckbox,
                    onClick = onClick,
                    delete = delete,
                    minHeight = minHeight,
                    start = start,
                    dragHandle = dragHandle,
                    extra = extra,
                    rowContent = rowContent,
                )
            }
        }
    }
}

@Composable
private fun <T : Any> ToggleOrderRow(
    item: T,
    label: (T) -> String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (T, Boolean) -> Unit,
    showCheckbox: Boolean,
    onClick: ((T) -> Unit)?,
    delete: Pair<String, (T) -> Unit>?,
    minHeight: Dp,
    start: Dp,
    dragHandle: @Composable (Modifier) -> Unit,
    extra: (@Composable (T) -> Unit)?,
    rowContent: (@Composable (
        item: T,
        dragHandle: @Composable (Modifier) -> Unit,
        deleteButton: (@Composable (Modifier) -> Unit)?,
    ) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val toggle = Modifier.toggleable(checked, enabled = enabled, role = Role.Checkbox) { onCheckedChange(item, it) }
    val action = when {
        onClick != null -> Modifier.clickable(enabled = enabled) { onClick(item) }
        showCheckbox -> toggle
        else -> Modifier
    }
    val deleteButton: (@Composable (Modifier) -> Unit)? = if (delete == null) null else { buttonModifier ->
        val (description, remove) = delete
        LabelledIconButton(description, { remove(item) }, modifier = buttonModifier) {
            Icon(Icons.Outlined.Delete, description)
        }
    }
    Row(
        modifier.fillMaxWidth().then(if (rowContent != null) action else Modifier).heightIn(min = maxOf(48.dp, minHeight)).height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (rowContent != null) {
            rowContent(item, dragHandle, deleteButton)
        } else {
            deleteButton?.invoke(Modifier)
            val firstLine = selectionLineHeight(LocalTextStyle.current)
            Row(
                Modifier.weight(1f).fillMaxHeight().then(action).padding(start = start)
                    .wrapContentHeight().padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (showCheckbox) {
                    Box(
                        Modifier.heightIn(min = firstLine).then(if (onClick == null) Modifier else toggle),
                        contentAlignment = Alignment.Center,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
                    }
                }
                val alpha = when {
                    !enabled -> 0.38f
                    showCheckbox && !checked -> 0.6f
                    else -> 1f
                }
                SyllableText(
                    label(item),
                    LocalTextStyle.current,
                    Modifier.padding(start = if (showCheckbox) 12.dp else 0.dp, end = 8.dp),
                    color = LocalContentColor.current.copy(alpha = alpha),
                )
            }
            extra?.invoke(item)
            dragHandle(Modifier.width(48.dp).fillMaxHeight())
        }
    }
}

@Composable
fun BackupProgressDialog(
    title: String,
    message: String,
    count: String,
    percent: String,
    progress: Float,
    cancelLabel: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    cancelEnabled: Boolean = true,
) {
    CompositionLocalProvider(LocalChoiceSheet provides false) {
        ChoiceFrame(
            title = title,
            onDismiss = { if (cancelEnabled) onCancel() },
            dismissText = cancelLabel,
            dismissEnabled = cancelEnabled,
        ) {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(message, style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), drawStopIndicator = {})
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SyllableText(
                        count, MaterialTheme.typography.bodyMedium, Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        percent, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun MessageDialog(title: String, text: String, onDismiss: () -> Unit) {
    CompositionLocalProvider(LocalChoiceSheet provides false) {
        ChoiceFrame(title, onDismiss, dismissText = stringResource(R.string.close)) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    permanent: Boolean = false,
    dismissText: String = stringResource(R.string.cancel),
    onDismiss: () -> Unit,
) {
    CompositionLocalProvider(LocalChoiceSheet provides false) {
        ChoiceFrame(
            title, onDismiss, dismissText = dismissText,
            confirm = {
                TextButton(onClick = { onDismiss(); onConfirm() }) {
                    Text(confirm, color = if (permanent) MaterialTheme.colorScheme.error else Color.Unspecified)
                }
            },
        ) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun MenuHeader(text: String) {
    Text(
        text,
        Modifier.widthIn(max = 280.dp).padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelLarge,
    )
}

private const val FILE_NAME_MAX_LENGTH = 100
private const val FILE_NAME_FORBIDDEN = "\\/:*?\"<>|"

private val FileNameTextStyle = androidx.compose.material3.Typography().bodyMedium
private val FileNameLabelStyle = androidx.compose.material3.Typography().bodySmall
private val FileNamePlaceholderSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = FileNameTextStyle.fontSize, stepSize = 0.5.sp)

private fun fileNameChar(c: Char) = c !in FILE_NAME_FORBIDDEN && !c.isISOControl()

private object FileNameInput : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        for (i in length - 1 downTo 0) if (!fileNameChar(charAt(i))) delete(i, i + 1)
        if (length > FILE_NAME_MAX_LENGTH) revertAllChanges()
    }
}

@Composable
fun BackupFrame(
    title: String,
    confirm: String,
    enabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    note: String,
    noteTop: Dp = 8.dp,
    sourceApp: String? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
    scrollFooter: Boolean = false,
    parts: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalContext.current
    ChoiceFrame(
        title,
        onDismiss,
        confirm = { TextButton(onClick = onConfirm, enabled = enabled) { Text(confirm) } },
        footer = footer.takeUnless { scrollFooter },
        keyboard = footer != null,
    ) {
        if (sourceApp != null && sourceApp != context.packageName) {
            val side = if (LocalChoiceSheet.current) 16.dp else 0.dp
            Text(stringResource(R.string.backup_wrong_app_message, sourceApp, context.packageName), Modifier.padding(start = side, end = side, bottom = 8.dp))
        }
        parts()
        if (note.isNotEmpty()) ChoiceNote(note, top = noteTop)
        extra?.invoke(this)
        if (scrollFooter) footer?.invoke(this)
    }
}

@Composable
fun CountedOption(name: String, count: Int) {
    val grey = secondaryText()
    Text(buildAnnotatedString {
        append(name)
        withStyle(SpanStyle(color = grey)) { append(" ($count)") }
    })
}

@Composable
fun FileNameField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val focus = LocalFocusManager.current
    val state = rememberTextFieldState(value)
    val change by rememberUpdatedState(onValueChange)
    LaunchedEffect(value) { if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value) }
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.collect { change(it) } }
    OutlinedTextField(
        state = state,
        modifier = modifier.showWholeWhenFocused(),
        textStyle = FileNameTextStyle.copy(fontFamily = MaterialTheme.typography.bodyMedium.fontFamily),
        labelPosition = TextFieldLabelPosition.Cutout(isAlwaysMinimized = true),
        label = { Text(stringResource(R.string.file_name), style = FileNameLabelStyle.copy(fontFamily = MaterialTheme.typography.bodySmall.fontFamily)) },
        placeholder = {
            Text(placeholder, style = FileNameTextStyle.copy(fontFamily = MaterialTheme.typography.bodyMedium.fontFamily), color = secondaryText(), maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = FileNamePlaceholderSize)
        },
        inputTransformation = FileNameInput,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Done),
        onKeyboardAction = { focus.clearFocus() },
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}

fun backupFileName(typed: String, fallback: String, extension: String): String {
    val name = typed.trim()
    val suffix = ".$extension"
    return when {
        !name.endsWith(suffix, ignoreCase = true) -> name.ifEmpty { fallback } + suffix
        name.length > suffix.length -> name
        else -> fallback + suffix
    }
}

@Composable
fun SecondaryText(text: String, modifier: Modifier = Modifier) {
    SymbolText(text, modifier, MaterialTheme.typography.bodyMedium, secondaryText())
}

val LocalTextSymbols = staticCompositionLocalOf<Map<String, InlineTextContent>> { emptyMap() }

@Composable
fun hasSymbols(text: String): Boolean = LocalTextSymbols.current.keys.any { it in text }

@Composable
fun SymbolText(text: String, modifier: Modifier = Modifier, style: TextStyle = LocalTextStyle.current, color: Color = Color.Unspecified) {
    val symbols = LocalTextSymbols.current
    if (!hasSymbols(text)) {
        SyllableText(text, style, modifier, color)
        return
    }
    val shown = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
    val marked = buildAnnotatedString {
        text.forEach { char ->
            val key = char.toString()
            if (key in symbols) appendInlineContent(key, key) else append(char)
        }
    }
    CompositionLocalProvider(LocalContentColor provides shown) {
        Text(marked, modifier, style = style, color = shown, inlineContent = symbols)
    }
}

// Google Material Icons (Apache-2.0)
// https://github.com/google/material-design-icons/tree/master/src/editor/drag_handle
// https://github.com/google/material-design-icons/blob/master/src/action/open_in_new/materialicons/24px.svg
// https://github.com/google/material-design-icons/tree/master/src/hardware/keyboard_arrow_right
private val DragHandleIcon = materialIcon("DragHandle", "M20,9H4v2h16V9zM4,15h16v-2H4V15z")
private val OpenInNewIcon = materialIcon(
    "OpenInNew",
    "M19,19H5V5h7V3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2v-7h-2v7z" +
        "M14,3v2h3.59l-9.83,9.83 1.41,1.41L19,6.41V10h2V3h-7z",
    mirror = true,
)

private val ChevronRightIcon = materialIcon(
    "KeyboardArrowRight",
    "M9.29,15.88L13.17,12 9.29,8.12c-0.39,-0.39 -0.39,-1.02 0,-1.41 0.39,-0.39 1.02,-0.39 1.41,0l4.59,4.59" +
        "c0.39,0.39 0.39,1.02 0,1.41L10.7,17.3c-0.39,0.39 -1.02,0.39 -1.41,0 -0.38,-0.39 -0.39,-1.03 0,-1.42z",
    mirror = true,
)

private const val ICON_SIZE = 24f

private fun materialIcon(name: String, path: String, mirror: Boolean = false): ImageVector =
    ImageVector.Builder(name, ICON_SIZE.dp, ICON_SIZE.dp, ICON_SIZE, ICON_SIZE, autoMirror = mirror)
        .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
        .build()

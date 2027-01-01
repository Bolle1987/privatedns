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

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.AdaptiveIconDrawable
import android.view.Gravity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import digital.boll.privatedns.BuildConfig
import digital.boll.privatedns.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private const val AUTHOR = "Bolle"
private const val AUTHOR_URL = "https://chris-boll.de/#projekte"
private const val SOURCE_URL = "https://github.com/Bolle1987/privatedns"

@Suppress("MagicNumber")
private object AboutSizes {
    val text: TextStyle
        @Composable get() = TextStyle(fontSize = 16.sp, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily)

    val button: TextStyle
        @Composable get() = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp, fontWeight = FontWeight.Medium, fontFamily = MaterialTheme.typography.labelLarge.fontFamily)
    val buttonHeight = 48.dp
}

private class License(val name: String, val author: String, val license: String, val url: String)

private val upstream = License(
    "Private DNS Quick Setting", "flashsphere", "GPLv3", "https://github.com/flashsphere/private-dns-qs",
)

private val libraries = listOf(
    License("AndroidX, Jetpack Compose", "Google", "Apache 2.0", "https://developer.android.com/jetpack/androidx"),
    License("Dagger Hilt", "Google", "Apache 2.0", "https://github.com/google/dagger"),
    License(
        "Kotlin, kotlinx.coroutines, kotlinx.serialization", "JetBrains", "Apache 2.0",
        "https://github.com/JetBrains/kotlin",
    ),
    License("Okio", "Square", "Apache 2.0", "https://github.com/square/okio"),
    License("Reorderable", "Calvin Liang", "Apache 2.0", "https://github.com/Calvin-LL/Reorderable"),
    License("Timber", "Jake Wharton", "Apache 2.0", "https://github.com/JakeWharton/timber"),
    License("Shizuku API", "RikkaApps", "MIT", "https://github.com/RikkaApps/Shizuku-API"),
    License("Jakarta Dependency Injection", "Eclipse Foundation", "Apache 2.0", "https://github.com/jakartaee/inject"),
    License("Protocol Buffers", "Google", "BSD-3-Clause", "https://github.com/protocolbuffers/protobuf"),
    License("Material Icons", "Google", "Apache 2.0", "https://github.com/google/material-design-icons"),
    License("HiddenApiBypass", "LSPosed", "Apache 2.0", "https://github.com/LSPosed/AndroidHiddenApiBypass"),
)

@Composable
private fun buildNumberText(): String {
    val context = LocalContext.current
    val info = remember { context.packageManager.getPackageInfo(context.packageName, 0) }
    return stringResource(R.string.about_version, info.longVersionCode)
}

fun buildTimeText(): String {
    val pattern = when (Locale.getDefault().language) {
        "de", "pl" -> "dd.MM.yyyy · HH:mm"
        "nl" -> "dd-MM-yyyy · HH:mm"
        "fr", "it", "es", "pt" -> "dd/MM/yyyy · HH:mm"
        else -> "MM/dd/yyyy · h:mm a"
    }
    val format = SimpleDateFormat(pattern, Locale.US)
    format.timeZone = TimeZone.getTimeZone("Europe/Berlin")
    return format.format(Date(BuildConfig.BUILD_TIME))
}

@Composable
fun versionText(): String = buildNumberText() + " · " + buildTimeText()

@Composable
fun AboutDialog(diagnosis: DiagnosisState, onDismiss: () -> Unit) {
    var showLicenses by rememberSaveable { mutableStateOf(false) }
    BottomCardDialog(
        onDismiss = onDismiss,
        start = if (showLicenses) {
            stringResource(R.string.back) to { showLicenses = false }
        } else {
            stringResource(R.string.licenses) to { showLicenses = true }
        },
        end = stringResource(R.string.close) to onDismiss,
        showLicenses = showLicenses,
    ) {
        BackHandler(enabled = showLicenses) { showLicenses = false }
        if (showLicenses) LicensesContent() else AboutContent(diagnosis)
    }
}

@Composable
private fun ColumnScope.AboutContent(diagnosis: DiagnosisState) {
    val context = LocalContext.current
    val light = MaterialTheme.colorScheme.surface.luminance() > MaterialTheme.colorScheme.onSurface.luminance()
    val ink = if (light) Color(0xFF494950) else MaterialTheme.colorScheme.onSurface
    val cutout: Int? = null
    val resources = LocalResources.current
    val icon = remember(resources, ink, cutout) {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.packageName)
        val iconId = context.packageManager.queryIntentActivities(launcher, 0).firstOrNull()?.activityInfo?.iconResource
            ?: context.applicationInfo.icon
        val drawable = resources.getDrawable(iconId, context.theme) as AdaptiveIconDrawable
        aboutIconBitmap(drawable, ink.toArgb(), cutout)
    }
    val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary))
    val label = stringResource(R.string.about_author)
    val author = buildAnnotatedString {
        append(label)
        append(" ")
        withLink(LinkAnnotation.Url(AUTHOR_URL, linkStyle)) { append(AUTHOR) }
    }
    val donateUrl = stringResource(R.string.about_donate_url)
    val donateLabel = stringResource(R.string.about_donate)
    val feedbackLabel = stringResource(R.string.about_feedback)
    val uriHandler = LocalUriHandler.current
    val crashes = crashCountText(diagnosis)
    val diagnosisLabel = stringResource(R.string.diagnosis_save) + if (crashes == null) "" else " · $crashes"
    val privacyLabel = stringResource(R.string.about_privacy)
    val installedVersion = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AboutIcon(icon)
            Column {
                Text(
                    stringResource(R.string.app_name),
                    style = AboutSizes.text.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    author,
                    style = AboutSizes.text.copy(fontSize = 13.sp),
                    autoSize = TextAutoSize.StepBased(9.75.sp, 13.sp, 0.25.sp),
                    maxLines = 1,
                    color = secondaryText(),
                )
            }
        }
        AboutCard(12.dp) {
            val version = stringResource(R.string.about_release, installedVersion)
            val build = buildNumberText()
            Text(
                buildAnnotatedString {
                    append(version)
                    withStyle(SpanStyle(fontSize = 0.85.em, fontWeight = FontWeight.Normal)) {
                        append(" ($build)")
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                style = AboutSizes.text.copy(fontWeight = FontWeight.SemiBold),
                autoSize = TextAutoSize.StepBased(8.sp, 16.sp, 0.25.sp),
                maxLines = 1,
            )
        }
        AboutCard(18.dp) {
            AboutLink(
                donateLabel,
                "M3 5h14v8a6 6 0 0 1-6 6H9a6 6 0 0 1-6-6z M17 6h2a3 3 0 0 1 0 6h-2 M3 22h15",
                first = true,
            ) { uriHandler.openUri(donateUrl) }
            AboutLink(
                feedbackLabel.substringAfter(' '),
                "M3 5h18v14H3z M3 6l9 7 9-7",
            ) { sendFeedback(context) }
            AboutLink(
                diagnosisLabel,
                "M6 8h12v7a6 6 0 0 1-12 0z M9 8V7a3 3 0 0 1 6 0v1 M9 5L7 3M15 5l2-2 " +
                    "M3 9h3 M3 14h3 M3 19l3-1 M18 9h3 M18 14h3 M18 18l3 1 M10 12h4 M10 16h4",
            ) { diagnosis.save() }
            AboutLink(
                privacyLabel,
                "M5 10h14v11H5z M8 10V7a4 4 0 0 1 8 0v3 M12 14v3",
            ) { uriHandler.openUri("https://boll.digital/privatedns/privacy/") }
        }
    }
}

@Composable
private fun AboutCard(radius: Dp, content: @Composable ColumnScope.() -> Unit) {
    val light = MaterialTheme.colorScheme.surface.luminance() > MaterialTheme.colorScheme.onSurface.luminance()
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(radius))
            .background(aboutTileColor(light)),
        content = content,
    )
}

@Composable
private fun AboutLink(label: String, pathData: String, first: Boolean = false, onClick: () -> Unit) {
    Column {
        if (!first) {
            HorizontalDivider(
                Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 54.dp)
                .padding(horizontal = 15.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val path = remember(pathData) { PathParser().parsePathString(pathData).toPath() }
            val accent = MaterialTheme.colorScheme.primary
            Canvas(Modifier.size(22.dp)) {
                scale(size.width / 24f, pivot = Offset.Zero) {
                    drawPath(path, accent, style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            SyllableText(label, AboutSizes.text.copy(fontSize = 14.sp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomCardDialog(
    onDismiss: () -> Unit,
    start: Pair<String, () -> Unit>,
    end: Pair<String, () -> Unit>,
    showLicenses: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setGravity(Gravity.BOTTOM) }
        val colors = MaterialTheme.colorScheme
        Surface(
            shape = AlertDialogDefaults.shape,
            border = BorderStroke(1.dp, lerp(colors.surfaceContainerHigh, colors.outline, 0.5f)),
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            tonalElevation = 0.dp,
        ) {
            val aboutScroll = rememberScrollState()
            Column(Modifier.padding(top = if (showLicenses) 24.dp else 20.dp)) {
                Column(
                    Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(if (showLicenses) rememberScrollState() else aboutScroll)
                        .padding(horizontal = if (showLicenses) 24.dp else 14.dp),
                    content = content,
                )
                val buttons = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val half = Modifier.weight(1f).heightIn(min = AboutSizes.buttonHeight)
                    TextButton(onClick = start.second, modifier = half, colors = buttons) {
                        Text(start.first, style = AboutSizes.button)
                    }
                    VerticalDivider(Modifier.height(20.dp), color = colors.outlineVariant)
                    TextButton(onClick = end.second, modifier = half, colors = buttons) {
                        Text(end.first, style = AboutSizes.button)
                    }
                }
            }
        }
    }
}

private fun aboutTileColor(light: Boolean) = if (light) Color(0xFFFBFBFB) else Color(0xFF191A20)

private fun aboutIconBitmap(icon: AdaptiveIconDrawable, ink: Int, cutout: Int?): ImageBitmap {
    val size = 336
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val layer = icon.foreground
    val bounds = layer.copyBounds()
    val inset = size / 4
    layer.setBounds(-inset, -inset, size + inset, size + inset)
    layer.draw(android.graphics.Canvas(bitmap))
    layer.bounds = bounds
    val pixels = IntArray(size * size)
    bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
    for (i in pixels.indices) {
        val pixel = pixels[i]
        val rgb = pixel or 0xFF000000.toInt()
        pixels[i] = when (rgb) {
            android.graphics.Color.WHITE -> pixel and ink
            0xFF2E2D36.toInt(), cutout -> 0
            else -> pixel
        }
    }
    bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
    return bitmap.asImageBitmap()
}

@Composable
private fun AboutIcon(icon: ImageBitmap) {
    val light = MaterialTheme.colorScheme.surface.luminance() > MaterialTheme.colorScheme.onSurface.luminance()
    Image(
        icon, contentDescription = null,
        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(aboutTileColor(light)),
    )
}

@Composable
private fun ColumnScope.LicensesContent() {
    Text(
        stringResource(R.string.licenses),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = 12.dp, bottom = 4.dp),
    )
    Column {
        LicenseHeader(stringResource(R.string.licenses_based_on))
        LicenseGroup {
            LicenseItem(upstream, first = true)
            LicenseRow(first = false, onClick = null) { GplNotice() }
        }
        LicenseHeader(stringResource(R.string.licenses_texts))
        LicenseGroup {
            LicenseText("GNU GPLv3", R.raw.gpl_3_0)
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f))
            LicenseText("Apache License 2.0", R.raw.apache_2_0)
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f))
            LicenseText("MIT · Shizuku", R.raw.shizuku_mit)
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f))
            LicenseText("BSD-3-Clause · Protocol Buffers", R.raw.protobuf_bsd)
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f))
            LicenseText("Jakarta Dependency Injection", R.raw.jakarta_notice)
        }
        LicenseHeader(stringResource(R.string.licenses_libraries))
        LicenseGroup {
            libraries.forEachIndexed { index, license -> LicenseItem(license, first = index == 0) }
        }
    }
}

@Composable
private fun GplNotice() {
    val linkColor = MaterialTheme.colorScheme.primary
    val text = stringResource(R.string.licenses_gpl_notice)
    val source = stringResource(R.string.licenses_source)
    val notice = remember(text, source, linkColor) {
        buildAnnotatedString {
            append(text)
            append(" ")
            withLink(LinkAnnotation.Url(SOURCE_URL, TextLinkStyles(SpanStyle(color = linkColor)))) { append(source) }
        }
    }
    Text(notice, style = MaterialTheme.typography.bodyMedium)
}

private const val MIN_WRAPPED_LINE_LENGTH = 48

private fun licenseDisplayText(source: String): String {
    val item = Regex("""^(?:[*•-] |(?:[a-z]|[ivx]+|[0-9]+)[.)] |Copyright |https?://|Version |[~*=-]{2})""")
    val spaces = Regex("""[ \t]+""")
    return buildString {
        var wrap = false
        for (raw in source.trim().lineSequence()) {
            val line = raw.trim().replace(spaces, " ")
            if (isNotEmpty()) {
                append(if (wrap && line.isNotEmpty() && !item.containsMatchIn(line)) ' ' else '\n')
            }
            append(line)
            wrap = line.length >= MIN_WRAPPED_LINE_LENGTH && !line.startsWith("Copyright ") &&
                line.any { it.isLetter() }
        }
    }
}

@Composable
private fun LicenseText(name: String, resource: Int) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.primary
    Row(
        Modifier.fillMaxWidth().clickable { expanded = !expanded }
            .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = accent)
        val arrow = remember {
            PathParser().parsePathString("M10 6 8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z").toPath()
        }
        Canvas(Modifier.size(24.dp)) {
            val unit = size.width / 24f
            scale(if (expanded) -1f else 1f, 1f) {
                scale(unit, pivot = Offset.Zero) { drawPath(arrow, accent) }
            }
        }
    }
    if (expanded) {
        val resources = LocalResources.current
        val text = remember(resource) {
            resources.openRawResource(resource).bufferedReader().use { licenseDisplayText(it.readText()) }
        }
        Text(
            text,
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun LicenseHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
    )
}

@Composable
private fun LicenseGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(licenseGroupColor()),
        content = content,
    )
}

@Composable
private fun licenseGroupColor(): Color {
    val colors = MaterialTheme.colorScheme
    return if (colors.surface.luminance() > colors.onSurface.luminance()) colors.surfaceContainerLowest else colors.surfaceContainerHighest
}

@Composable
private fun LicenseRow(first: Boolean, onClick: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    val line = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f)
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .drawWithContent {
                drawContent()
                if (!first) drawLine(line, Offset(16.dp.toPx(), 0f), Offset(size.width - 16.dp.toPx(), 0f), 1.dp.toPx())
            }
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
        content = content,
    )
}

@Composable
private fun LicenseItem(license: License, first: Boolean) {
    val uriHandler = LocalUriHandler.current
    LicenseRow(first = first, onClick = { uriHandler.openUri(license.url) }) {
        Text("${license.name} (${license.license})", style = MaterialTheme.typography.bodyLarge)
        Text(
            license.author,
            style = MaterialTheme.typography.bodyMedium,
            color = secondaryText(),
        )
    }
}

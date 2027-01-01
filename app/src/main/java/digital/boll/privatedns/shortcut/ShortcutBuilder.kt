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

package digital.boll.privatedns.shortcut

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.os.PersistableBundle
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.IconCompat
import digital.boll.privatedns.R
import digital.boll.privatedns.activity.MainActivity
import digital.boll.privatedns.activity.DnsAutoActivity
import digital.boll.privatedns.activity.DnsOffActivity
import digital.boll.privatedns.activity.DnsOnActivity
import digital.boll.privatedns.activity.DnsToggleActivity
import digital.boll.privatedns.datastore.DnsProvider
import digital.boll.privatedns.ui.symbolOf
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class ShortcutBuilder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: digital.boll.privatedns.repository.SettingsRepository,
) {
    private val updatedAt by lazy { context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime }

    suspend fun buildCommonShortcut(shortcutId: String, rank: Int): ShortcutInfoCompat {
        val graphite = settingsRepository.getShortcutGraphite()
        return ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(context.getString(R.string.system_settings_entry))
            .setRank(rank)
            .setIcon(IconCompat.createWithResource(context, ShortcutIconStyle.resource(R.mipmap.ic_shortcut_settings, graphite)))
            .setExtras(buildExtras(graphite))
            .setIntent(Intent(context, MainActivity::class.java)
                .setAction(Intent.ACTION_APPLICATION_PREFERENCES)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
            .build()
    }

    suspend fun buildDnsOffShortcut(shortcutId: String, token: String, rank: Int = 1): ShortcutInfoCompat {
        val graphite = settingsRepository.getShortcutGraphite()
        return ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(context.getString(R.string.dns_off))
            .setLongLabel(context.getString(R.string.dns_off))
            .setRank(rank)
            .setIcon(IconCompat.createWithResource(context, ShortcutIconStyle.resource(R.mipmap.ic_shortcut_off, graphite)))
            .setExtras(buildExtras(graphite))
            .setIntent(buildIntent(DnsOffActivity::class.java, "privatedns.shortcut.off", shortcutId, token))
            .build()
    }

    suspend fun buildDnsAutoShortcut(shortcutId: String, token: String, rank: Int = 2): ShortcutInfoCompat {
        val graphite = settingsRepository.getShortcutGraphite()
        return ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(context.getString(R.string.dns_auto))
            .setLongLabel(context.getString(R.string.dns_auto))
            .setRank(rank)
            .setIcon(IconCompat.createWithResource(context, ShortcutIconStyle.resource(R.mipmap.ic_shortcut_auto, graphite)))
            .setExtras(buildExtras(graphite))
            .setIntent(buildIntent(DnsAutoActivity::class.java, "privatedns.shortcut.auto", shortcutId, token))
            .build()
    }

    suspend fun buildDnsToggleShortcut(shortcutId: String, token: String, rank: Int = 3): ShortcutInfoCompat {
        val graphite = settingsRepository.getShortcutGraphite()
        return ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(context.getString(R.string.dns_toggle))
            .setLongLabel(context.getString(R.string.dns_toggle))
            .setRank(rank)
            .setIcon(IconCompat.createWithResource(context, ShortcutIconStyle.resource(R.mipmap.ic_shortcut_toggle, graphite)))
            .setExtras(buildExtras(graphite))
            .setIntent(buildIntent(DnsToggleActivity::class.java, "privatedns.shortcut.toggle", shortcutId, token))
            .build()
    }

    suspend fun buildProviderShortcut(shortcutId: String, dnsProvider: DnsProvider, token: String, rank: Int = 4): ShortcutInfoCompat {
        val label = dnsProvider.label.takeUnless { it.isNullOrBlank() } ?: dnsProvider.hostname
        val intent = buildIntent(DnsOnActivity::class.java, "privatedns.shortcut.on.${dnsProvider.id}", shortcutId, token)
            .putExtra(EXTRA_HOSTNAME, dnsProvider.hostname)

        val builder = ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(label)
            .setLongLabel(label)
            .setRank(rank)
            .setIntent(intent)

        val graphite = settingsRepository.getShortcutGraphite()
        val icon = symbolOf(dnsProvider.symbol)?.let { symbolIcon(it.drawable, graphite) }
            ?: IconCompat.createWithResource(context, ShortcutIconStyle.resource(R.mipmap.ic_shortcut_on, graphite))

        builder.setIcon(icon).setExtras(buildExtras(graphite, dnsProvider.symbol))

        return builder.build()
    }

    private fun buildExtras(graphite: Boolean, symbol: String? = null) = PersistableBundle().apply {
        putLong(APP_UPDATE, updatedAt)
        putBoolean(GRAPHITE, graphite)
        putString(SYMBOL, symbol)
    }

    private fun symbolIcon(drawableRes: Int, graphite: Boolean): IconCompat? {
        val drawable = context.getDrawable(drawableRes)?.mutate() ?: return null
        val bitmap = createBitmap(SYMBOL_SIZE_PX, SYMBOL_SIZE_PX)
        val canvas = Canvas(bitmap)
        if (graphite) {
            canvas.drawColor(context.getColor(R.color.ic_launcher_background))
            drawable.setTint(Color.WHITE)
            drawable.setBounds(ADAPTIVE_INSET_PX, ADAPTIVE_INSET_PX, SYMBOL_SIZE_PX - ADAPTIVE_INSET_PX, SYMBOL_SIZE_PX - ADAPTIVE_INSET_PX)
            drawable.draw(canvas)
            return IconCompat.createWithAdaptiveBitmap(bitmap)
        }
        drawable.setTint(TRANSPARENT_SYMBOL_COLOR)
        drawable.setBounds(0, 0, SYMBOL_SIZE_PX, SYMBOL_SIZE_PX)
        drawable.draw(canvas)
        return IconCompat.createWithBitmap(bitmap)
    }

    private fun buildIntent(activity: Class<*>, action: String, shortcutId: String, token: String): Intent {
        return Intent(context, activity)
            .setAction(action)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .putExtra(ShortcutToken.EXTRA_SHORTCUT_ID, shortcutId)
            .putExtra(ShortcutToken.EXTRA_TOKEN, token)
    }

    companion object {
        const val EXTRA_HOSTNAME = "hostname"
        const val APP_UPDATE = "appUpdate"
        const val GRAPHITE = "graphite"
        const val SYMBOL = "symbol"
        private const val SYMBOL_SIZE_PX = 108
        private const val ADAPTIVE_INSET_PX = 30
        private const val TRANSPARENT_SYMBOL_COLOR = 0xFF2E2D36.toInt()
    }
}

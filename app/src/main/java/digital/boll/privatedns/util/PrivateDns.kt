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

package digital.boll.privatedns.util

import android.Manifest.permission.WRITE_SECURE_SETTINGS
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import digital.boll.privatedns.GlobalDnsSettingKeys.PRIVATE_DNS_MODE
import digital.boll.privatedns.GlobalDnsSettingKeys.PRIVATE_DNS_SPECIFIER
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

@Singleton
class PrivateDns @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val contentResolver = context.contentResolver

    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
    }

    fun getCurrentDnsConfig(configs: List<DnsConfiguration>): DnsConfiguration {
        return when (getMode(contentResolver)) {
            DnsMode.On.value -> {
                val hostname = getHostname(contentResolver).orEmpty()
                configs.asSequence()
                    .filterIsInstance<DnsConfiguration.On>()
                    .firstOrNull {
                        it.hostname.equals(hostname, ignoreCase = true)
                    } ?: DnsConfiguration.On(hostname = hostname, label = null, symbol = null)
            }
            DnsMode.Auto.value -> DnsConfiguration.Auto
            DnsMode.Off.value -> DnsConfiguration.Off
            else -> DnsConfiguration.Auto
        }
    }

    fun getNextDnsConfig(configs: List<DnsConfiguration>): DnsConfiguration? {
        if (configs.isEmpty()) return null

        val index = when (getMode(contentResolver)) {
            DnsMode.On.value -> {
                val hostname = getHostname(contentResolver).orEmpty()
                configs.indexOfFirst {
                    it is DnsConfiguration.On && it.hostname.equals(hostname, ignoreCase = true)
                }
            }
            DnsMode.Auto.value -> configs.indexOf(DnsConfiguration.Auto)
            DnsMode.Off.value -> configs.indexOf(DnsConfiguration.Off)
            else -> configs.indexOf(DnsConfiguration.Auto)
        }

        val nextIndex = if (index == -1) 0 else (index + 1) % configs.size
        return configs[nextIndex]
    }

    fun setDnsConfig(dnsConfig: DnsConfiguration) {
        if (dnsConfig is DnsConfiguration.On) {
            Settings.Global.putString(contentResolver, PRIVATE_DNS_SPECIFIER,
                dnsConfig.hostname)
        }
        Settings.Global.putString(contentResolver, PRIVATE_DNS_MODE, dnsConfig.mode.value)
    }

    val changes: Flow<DnsConfiguration> by lazy {
        observeSettings().conflate()
            .map { getCurrentDnsConfig(emptyList()) }
            .shareIn(CoroutineScope(Dispatchers.Main.immediate), SharingStarted.WhileSubscribed())
    }

    private fun observeSettings(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        listOf(PRIVATE_DNS_MODE, PRIVATE_DNS_SPECIFIER).forEach {
            contentResolver.registerContentObserver(Settings.Global.getUriFor(it), false, observer)
        }
        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }

    companion object {
        fun getMode(contentResolver: ContentResolver): String? {
            return Settings.Global.getString(contentResolver, PRIVATE_DNS_MODE)?.lowercase()
        }
        fun getHostname(contentResolver: ContentResolver): String? {
            return Settings.Global.getString(contentResolver, PRIVATE_DNS_SPECIFIER)
        }
    }
}

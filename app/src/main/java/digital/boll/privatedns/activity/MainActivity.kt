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

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.Icon
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.os.ExecutorCompat
import androidx.lifecycle.Lifecycle
import digital.boll.privatedns.R
import digital.boll.privatedns.service.PrivateDnsTileService
import digital.boll.privatedns.shizuku.ShizukuPermission.grantWriteSecureSettingsPermission
import digital.boll.privatedns.shizuku.ShizukuPermission.isShizukuAvailable
import digital.boll.privatedns.ui.MainScreen
import digital.boll.privatedns.ui.NoPermissionMessage
import digital.boll.privatedns.ui.ShizukuPermissionDenied
import digital.boll.privatedns.ui.TileAddedMessage
import digital.boll.privatedns.ui.TileAlreadyAddedMessage
import digital.boll.privatedns.ui.TileNotAddedMessage
import digital.boll.privatedns.ui.ToastActions
import digital.boll.privatedns.ui.WriteSecureSettingPermissionGrantedUsingShizuku
import digital.boll.privatedns.viewmodel.AppShortcutsViewModel
import digital.boll.privatedns.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.OnBinderReceivedListener
import rikka.shizuku.Shizuku.OnRequestPermissionResultListener
import timber.log.Timber

internal fun ComponentActivity.enableTransparentBars() {
    val transparent = Color.TRANSPARENT
    val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    val style = if (dark) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, transparent)
    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity(), OnRequestPermissionResultListener, ToastActions {
    private val viewModel: MainViewModel by viewModels()
    private val shortcutsViewModel: AppShortcutsViewModel by viewModels()
    private var homeRequest by mutableIntStateOf(0)

    private var toast: Toast? = null
    private var permissionCheckedOnStart = false

    // The Shizuku binder can arrive after onStart(), so the permission check also runs then.
    private val binderReceivedListener = OnBinderReceivedListener {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) grantPermissionWithShizuku()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableTransparentBars()
        super.onCreate(savedInstanceState)
        homeRequest = savedInstanceState?.getInt("home_request") ?: 0
        Shizuku.addRequestPermissionResultListener(this)
        Shizuku.addBinderReceivedListener(binderReceivedListener)

        setContent {
            MainScreen(
                viewModel = viewModel,
                shortcutsViewModel = { shortcutsViewModel },
                requestAddTile = this::requestAddTile,
                toastActions = this,
                homeRequest = homeRequest,
            )
        }

        showMessageFromIntent(savedInstanceState, intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) homeRequest++
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("home_request", homeRequest)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(this)
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        grantPermissionWithShizuku()
        permissionCheckedOnStart = true
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDnsState()
        if (!permissionCheckedOnStart) viewModel.refreshPermission()
        permissionCheckedOnStart = false
    }

    private fun grantPermissionWithShizuku() {
        if (!viewModel.refreshPermission() && isShizukuAvailable() && checkShizukuPermission(R.id.shizuku_request_code)) {
            grantWriteSecureSettingsPermission()
        }
    }

    // The activity is exported, so intents may only carry a flag, never a message text.
    private fun showMessageFromIntent(savedInstanceState: Bundle?, intent: Intent?) {
        if (savedInstanceState != null) return
        if (intent == null) return
        if (runCatching { intent.getBooleanExtra(PARAM_NO_PERMISSION, false) }.getOrDefault(false)) {
            viewModel.showSnackbarMessage(NoPermissionMessage)
        }
    }

    override fun showToast(message: String, short: Boolean) {
        cancelToast()
        Toast.makeText(this, message, if (short) Toast.LENGTH_SHORT else Toast.LENGTH_LONG)?.apply {
            toast = this
            show()
        }
    }

    private fun cancelToast() {
        toast?.cancel()
        toast = null
    }

    private fun requestAddTile() {
        val statusBarManager = getSystemService(StatusBarManager::class.java)
        statusBarManager.requestAddTileService(
            ComponentName(this, PrivateDnsTileService::class.java),
            getString(R.string.tile_name),
            Icon.createWithResource(this, R.drawable.ic_dns_auto),
            ExecutorCompat.create(Handler(Looper.getMainLooper())),
        ) { resultCode ->
            val message = when (resultCode) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> {
                    TileAddedMessage
                }
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> {
                    TileAlreadyAddedMessage
                }
                else -> {
                    TileNotAddedMessage(resultCode)
                }
            }
            runOnUiThread {
                viewModel.showSnackbarMessage(message)
            }
        }
    }

    override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
        if (requestCode != R.id.shizuku_request_code) return
        if (grantResult != PackageManager.PERMISSION_GRANTED) {
            viewModel.showSnackbarMessage(ShizukuPermissionDenied)
            return
        }

        grantWriteSecureSettingsPermission()
    }

    private fun grantWriteSecureSettingsPermission() {
        if (grantWriteSecureSettingsPermission(this)) {
            viewModel.refreshPermission()
            viewModel.openHelpDialog(false)
            viewModel.showSnackbarMessage(WriteSecureSettingPermissionGrantedUsingShizuku)
        }
    }

    private fun checkShizukuPermission(code: Int): Boolean {
        runCatching {
            if (Shizuku.isPreV11()) {
                return false
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                return true
            }
            if (Shizuku.shouldShowRequestPermissionRationale()) {
                // Shizuku returns true after "Deny and don't ask again"; only Shizuku can grant it then.
                viewModel.showSnackbarMessage(ShizukuPermissionDenied)
                return false
            }
            Shizuku.requestPermission(code)
        }.onFailure {
            Timber.w(it)
        }
        return false
    }

    companion object {
        fun getIntent(context: Context, noPermission: Boolean = false): Intent =
            Intent(context, MainActivity::class.java)
                .addFlags(FLAG_ACTIVITY_CLEAR_TOP or FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK)
                .apply {
                    if (noPermission) putExtra(PARAM_NO_PERMISSION, true)
                }

        fun startActivity(context: Context, noPermission: Boolean = false) {
            context.startActivity(getIntent(context, noPermission))
        }

        private const val PARAM_NO_PERMISSION = "no_permission"
    }
}
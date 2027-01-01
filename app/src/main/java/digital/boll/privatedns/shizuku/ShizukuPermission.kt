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

package digital.boll.privatedns.shizuku

import android.Manifest
import android.content.Context
import android.os.Build
import android.permission.IPermissionManager
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper
import timber.log.Timber

object ShizukuPermission {
    fun isShizukuAvailable(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Exception) {
            false
        }
    }

    fun grantWriteSecureSettingsPermission(context: Context): Boolean {
        return grantPermission(context, Manifest.permission.WRITE_SECURE_SETTINGS)
    }

    private fun grantPermission(context: Context, permissionName: String): Boolean {
        val packageName = context.packageName

        val userId = UserHandleCompat.myUserId()

        HiddenApiBypass.addHiddenApiExemptions("Landroid/permission")
        val permissionManager = getPermissionManager()

        runCatching {
            permissionManager.grantRuntimePermission(packageName, permissionName, userId)
            return true
        }.onFailure {
            Timber.w(it, "Grant permission using Android 11 API failed")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            runCatching {
                // Android 14 r29
                permissionManager.grantRuntimePermission(
                    packageName,
                    permissionName,
                    context.deviceId,
                    userId
                )
                return true
            }.onFailure {
                Timber.w(it, "Grant permission using Android 14 r29 API failed")
            }.recoverCatching {
                // Android 14 r50
                permissionManager.grantRuntimePermission(
                    packageName,
                    permissionName,
                    "default:" + Context.DEVICE_ID_DEFAULT,
                    userId
                )
                return true
            }.onFailure {
                Timber.w(it, "Grant permission using Android 14 r50 API failed")
            }
        }
        return false
    }

    private fun getPermissionManager(): IPermissionManager {
        return IPermissionManager.Stub.asInterface(ShizukuBinderWrapper(
            SystemServiceHelper.getSystemService("permissionmgr")))
    }
}
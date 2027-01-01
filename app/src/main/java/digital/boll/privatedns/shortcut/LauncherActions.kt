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

package digital.boll.privatedns.shortcut

object LauncherActions {
    const val SETTINGS = "launcher_settings"
    const val ANDROID_SETTINGS_ID = "privatedns.shortcut.settings"
    const val OFF = "privatedns.shortcut.off"
    const val AUTO = "privatedns.shortcut.auto"
    const val TOGGLE = "privatedns.shortcut.toggle"
    val baseOrder = listOf(SETTINGS, OFF, AUTO, TOGGLE)
    fun provider(id: Long) = "privatedns.shortcut.on.$id"
}

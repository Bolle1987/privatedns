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

import digital.boll.privatedns.R

object ShortcutIconStyle {
    fun resource(icon: Int, graphite: Boolean): Int = if (graphite) icon else when (icon) {
        R.mipmap.ic_shortcut_settings -> R.drawable.ic_shortcut_settings_transparent
        R.mipmap.ic_shortcut_off -> R.drawable.ic_shortcut_off_transparent
        R.mipmap.ic_shortcut_auto -> R.drawable.ic_shortcut_auto_transparent
        R.mipmap.ic_shortcut_toggle -> R.drawable.ic_shortcut_toggle_transparent
        R.mipmap.ic_shortcut_on -> R.drawable.ic_shortcut_on_transparent
        else -> icon
    }
}

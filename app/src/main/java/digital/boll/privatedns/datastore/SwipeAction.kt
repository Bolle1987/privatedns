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

package digital.boll.privatedns.datastore

/** The order of the entries is the order in the choice sheet. */
enum class SwipeAction(val key: String) {
    Toggle("toggle"),
    Edit("edit"),
    Delete("delete"),
    None("none");

    companion object {
        fun fromKey(key: String?, default: SwipeAction): SwipeAction = entries.firstOrNull { it.key == key } ?: default
    }
}

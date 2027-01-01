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

package digital.boll.privatedns.backup

import java.io.InputStream
import java.io.PushbackInputStream

private val UTF8_BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())

fun InputStream.skipUtf8Bom(): InputStream {
    val stream = PushbackInputStream(this, UTF8_BOM.size)
    val head = ByteArray(UTF8_BOM.size)
    val read = stream.readNBytes(head, 0, head.size)
    if (read != UTF8_BOM.size || !head.contentEquals(UTF8_BOM)) stream.unread(head, 0, read)
    return stream
}

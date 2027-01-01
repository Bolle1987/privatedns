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

package digital.boll.privatedns.hilt

import android.app.Service
import digital.boll.privatedns.repository.SettingsRepository
import digital.boll.privatedns.service.DefaultTileInfoUpdater
import digital.boll.privatedns.service.SamsungTileInfoUpdater
import digital.boll.privatedns.service.TileInfoUpdater
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ServiceComponent
import dagger.hilt.android.scopes.ServiceScoped

@Module
@InstallIn(ServiceComponent::class)
internal object ServiceModule {
    @Provides
    @ServiceScoped
    fun provideTileInfoUpdater(
        context: Service,
        settingsRepository: SettingsRepository,
    ): TileInfoUpdater {
        val defaultTileInfoUpdater = DefaultTileInfoUpdater(context, settingsRepository)
        return when {
            SamsungTileInfoUpdater.isApplicable() -> SamsungTileInfoUpdater(defaultTileInfoUpdater)
            else -> defaultTileInfoUpdater
        }
    }
}

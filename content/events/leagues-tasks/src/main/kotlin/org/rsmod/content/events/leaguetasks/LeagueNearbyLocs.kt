package org.rsmod.content.events.leaguetasks

import dev.openrune.ServerCacheManager
import dev.openrune.types.ObjectServerType
import jakarta.inject.Inject
import org.rsmod.api.repo.loc.LocRepository
import org.rsmod.game.entity.Player
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.map.zone.ZoneKey

class LeagueNearbyLocs @Inject constructor(private val locRepo: LocRepository) {
    /** [distance] can be at most 8 tiles, the reach of the neighbouring zones. */
    fun find(player: Player, distance: Int): Sequence<ObjectServerType> = sequence {
        val zone = ZoneKey.from(player.coords)
        for (dx in -1..1) {
            for (dz in -1..1) {
                val near = ZoneKey(x = zone.x + dx, z = zone.z + dz, level = zone.level)
                for (loc in locRepo.findAll(near)) {
                    val type = ServerCacheManager.getObject(loc.id) ?: continue
                    if (player.isWithinDistance(BoundLocInfo(loc, type), distance)) {
                        yield(type)
                    }
                }
            }
        }
    }
}

package org.rsmod.content.events.leaguetasks.regions

import jakarta.inject.Inject
import org.rsmod.api.death.PlayerRespawnHook
import org.rsmod.api.death.PlayerRespawnPoint
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

/** Sends a dead player to the league's home when the usual respawn is in a locked region. */
internal class LeagueRespawnHook
@Inject
constructor(private val regions: LeagueRegions, private val tasks: LeagueTasks) :
    PlayerRespawnHook {
    override val isFallback: Boolean = true

    override fun respawnCoords(player: Player): CoordGrid? {
        if (!player.worldType.isLeague) {
            return null
        }
        regions.lockedRegion(player, PlayerRespawnPoint.DEFAULT) ?: return null
        return tasks.leagueOf(player)?.home
    }
}

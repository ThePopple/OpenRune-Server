package org.rsmod.api.death

import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

public interface PlayerRespawnHook {
    /** A fallback is only asked once every other hook has passed. */
    public val isFallback: Boolean
        get() = false

    public fun respawnCoords(player: Player): CoordGrid?
}

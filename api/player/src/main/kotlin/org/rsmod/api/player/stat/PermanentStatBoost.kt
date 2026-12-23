package org.rsmod.api.player.stat

import org.rsmod.game.entity.Player

/**
 * Levels a stat holds above its base without decaying, such as a league relic's. Natural decay
 * stops at the base level plus every bound boost, and natural regeneration climbs back up to it.
 * Bind implementations with `addSetBinding<PermanentStatBoost>`.
 */
public fun interface PermanentStatBoost {
    public fun levels(player: Player, stat: String): Int
}

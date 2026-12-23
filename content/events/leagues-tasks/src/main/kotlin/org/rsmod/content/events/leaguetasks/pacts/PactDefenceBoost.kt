package org.rsmod.content.events.leaguetasks.pacts

import jakarta.inject.Singleton
import org.rsmod.api.player.stat.PermanentStatBoost
import org.rsmod.api.player.stat.stat
import org.rsmod.api.player.stat.statAdd
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.player.stat.statSub
import org.rsmod.game.entity.Player

/** The pacts' permanent Defence levels; [PermanentStatBoost] keeps them from decaying. */
@Singleton
class PactDefenceBoost : PermanentStatBoost {
    override fun levels(player: Player, stat: String): Int =
        if (stat == DEFENCE) levels(player) else 0

    fun levels(player: Player): Int = player.vars["varbit.talent_defence_boost"]

    fun topUp(player: Player) {
        val boost = levels(player)
        val missing = player.statBase(DEFENCE) + boost - player.stat(DEFENCE)
        if (boost > 0 && missing > 0) {
            player.statAdd(DEFENCE, missing, percent = 0)
        }
    }

    fun remove(player: Player, levels: Int) {
        val above = minOf(levels, player.stat(DEFENCE) - player.statBase(DEFENCE))
        if (above > 0) {
            player.statSub(DEFENCE, above, percent = 0)
        }
    }

    private companion object {
        const val DEFENCE = "stat.defence"
    }
}

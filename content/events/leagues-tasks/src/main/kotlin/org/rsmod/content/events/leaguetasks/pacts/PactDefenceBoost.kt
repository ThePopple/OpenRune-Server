package org.rsmod.content.events.leaguetasks.pacts

import jakarta.inject.Singleton
import org.rsmod.api.player.stat.PermanentStatBoost
import org.rsmod.api.player.stat.stat
import org.rsmod.api.player.stat.statAdd
import org.rsmod.api.player.stat.statBase
import org.rsmod.game.entity.Player

/** The pacts' permanent Defence levels; [PermanentStatBoost] keeps them from decaying. */
@Singleton
class PactDefenceBoost : PermanentStatBoost {
    override fun levels(player: Player, stat: String): Int =
        if (stat == DEFENCE) player.vars["varbit.talent_defence_boost"] else 0

    fun topUp(player: Player) {
        val boost = levels(player, DEFENCE)
        val missing = player.statBase(DEFENCE) + boost - player.stat(DEFENCE)
        if (boost > 0 && missing > 0) {
            player.statAdd(DEFENCE, missing, percent = 0)
        }
    }

    private companion object {
        const val DEFENCE = "stat.defence"
    }
}

package org.rsmod.content.events.leaguetasks.pacts.effects

import kotlin.math.min
import org.rsmod.api.player.stat.baseHitpointsLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.player.stat.statAdd
import org.rsmod.api.player.stat.statHeal
import org.rsmod.game.entity.Player

/** Heals from a pact, which can go over the Hitpoints level with the overheal pacts. */
internal fun Player.pactHeal(amount: Int) {
    val base = baseHitpointsLvl
    val cap = base + base * vars["varbit.talent_overhealing_via_talents"] / 100
    val healed = min(amount, cap - hitpoints)
    if (healed > 0 && hitpoints > 0) {
        statAdd("stat.hitpoints", healed, percent = 0)
    }
}

internal fun Player.pactRestorePrayer(amount: Int) {
    if (amount > 0) {
        statHeal("stat.prayer", amount, percent = 0)
    }
}

package org.rsmod.content.drops

import dtx.core.RollResult
import dtx.core.singleRollable
import kotlin.math.min
import kotlin.random.Random
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.config.SlayerTaskCredit
import org.rsmod.api.droptable.DropChanceTableScope
import org.rsmod.api.droptable.DropRollItem
import org.rsmod.api.droptable.KillRollContext
import org.rsmod.content.slayer.core.SlayerTaskManager
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player

public fun DropChanceTableScope.wildernessSlayerRolls() {
    wildernessSlayerRoll("obj.slayer_wilderness_key") { larransKeyDenominator(it.type.combatLevel) }
    wildernessSlayerRoll("obj.slayer_enchantment") { slayerEnchantmentDenominator(it.type.hitpoints) }
}

private fun DropChanceTableScope.wildernessSlayerRoll(obj: String, denominator: (Npc) -> Int) {
    1 outOf 1 rolls
        singleRollable {
            shouldInclude { player, args ->
                val npc = args[KillRollContext.npc] ?: return@shouldInclude false
                val areaChecker = args[KillRollContext.areaChecker] ?: return@shouldInclude false
                player.isOnWildernessSlayerTaskFor(npc, areaChecker)
            }
            selectResult { _, args ->
                val npc = args[KillRollContext.npc] ?: return@selectResult RollResult.Nothing()
                if (Random.nextInt(denominator(npc)) != 0) {
                    return@selectResult RollResult.Nothing()
                }
                RollResult.Single(DropRollItem(obj, 1))
            }
        }
}

private fun Player.isOnWildernessSlayerTaskFor(npc: Npc, areaChecker: AreaChecker): Boolean =
    vars["varp.slayer_count"] > 0 &&
        SlayerTaskManager.isOnWildernessSlayerTask(this) &&
        SlayerTaskManager.countsAsTaskKill(npc, SlayerTaskCredit.taskKey(this)) &&
        SlayerTaskManager.countsKillTowardTask(this, npc, areaChecker)

internal fun larransKeyDenominator(combatLevel: Int): Int =
    when {
        combatLevel <= 80 -> 100 + 3 * (80 - combatLevel) * (80 - combatLevel) / 10
        combatLevel <= 350 -> 99 - ceilDiv((combatLevel - 81) * 49, 269)
        else -> 50
    }

internal fun slayerEnchantmentDenominator(hitpoints: Int): Int = 320 - min(hitpoints, 300) * 8 / 10

private fun ceilDiv(value: Int, divisor: Int): Int = (value + divisor - 1) / divisor

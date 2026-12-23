package org.rsmod.content.skills.smithing

import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.skilling.SkillingInput
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.player.stat.skillCycles
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onOpLocCategoryU
import org.rsmod.api.script.onPlayerQueue
import org.rsmod.content.skills.smithing.util.SmithingData
import org.rsmod.content.skills.smithing.util.SmithingUtils.hasHammer
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val DEPOSIT = "obj.calcified_deposit"
private const val CRUSH_QUEUE = "queue.smithing_calcified_deposit"
private const val CRUSH_TICKS = 3
private const val CRUSH_XP = 1.0
private const val MOTH_ODDS = 4

class CalcifiedDepositScript @Inject constructor(private val random: GameRandom) : PluginScript() {
    override fun ScriptContext.startup() {
        onOpLocCategoryU(SmithingData.ANVIL_CATEGORY, DEPOSIT) { startCrushing() }
        onPlayerQueue(CRUSH_QUEUE) {
            if (hasHammer() && crushDeposit() && DEPOSIT in inv) {
                // Continuations also count down on the tick they are queued.
                swing(player.skillCycles("stat.smithing", CRUSH_TICKS) + 1)
            }
        }
    }

    fun ProtectedAccess.startCrushing() {
        if (!hasHammer()) {
            mes("You need a hammer to break down the deposit.")
            return
        }
        swing(player.skillCycles("stat.smithing", CRUSH_TICKS))
    }

    private fun ProtectedAccess.swing(delay: Int) {
        anim("seq.human_smithing")
        soundSynth("synth.anvil02")
        weakQueue(CRUSH_QUEUE, delay)
    }

    fun ProtectedAccess.crushDeposit(): Boolean {
        val moth = random.of(MOTH_ODDS) == 0
        val product =
            SkillingProduct(
                player = player,
                skill = "stat.smithing",
                item = if (moth) "obj.varlamore_mining_teleport" else "obj.blessed_bone_shard",
                count = if (moth) 1 else random.of(5, 15),
                experience = CRUSH_XP,
                source = SkillingProductSource.CalcifiedDepositCrushing,
                inputs = listOf(SkillingInput(DEPOSIT)),
            )
        when (awardSkillingProduct(product)) {
            SkillingAwardResult.Success -> {
                publish(PlayerActivityEvent(player, PlayerActivity.CrushCalcifiedDeposit))
                return true
            }
            SkillingAwardResult.InventoryFull -> mes("You don't have enough inventory space.")
            SkillingAwardResult.Cancelled -> {}
        }
        return false
    }
}

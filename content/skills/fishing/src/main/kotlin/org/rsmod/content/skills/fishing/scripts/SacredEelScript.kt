package org.rsmod.content.skills.fishing.scripts

import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.skilling.SkillingInput
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.player.stat.cookingLvl
import org.rsmod.api.player.stat.skillCycles
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onPlayerQueue
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val EEL = "obj.snakeboss_eel"
private const val DISSECT_QUEUE = "queue.sacred_eel_dissect"
private const val DISSECT_LEVEL = 72
private const val TOP_LEVEL = 104
private const val LEVELS_PER_SCALE = 8
private const val BASE_XP = 100.0
private const val XP_PER_SCALE = 3.0

// UNVERIFIED: ticks between eels (guess)
private const val DISSECT_TICKS = 3

class SacredEelScript @Inject constructor(private val random: GameRandom) : PluginScript() {
    override fun ScriptContext.startup() {
        onOpHeldU("obj.knife", EEL) { dissectAll() }
        onPlayerQueue(DISSECT_QUEUE) { dissectAll() }
    }

    private fun ProtectedAccess.dissectAll() {
        if (player.cookingLvl < DISSECT_LEVEL) {
            mes("You need a Cooking level of $DISSECT_LEVEL to dissect a sacred eel.")
            return
        }
        if ("obj.knife" in inv && dissectEel() && EEL in inv) {
            weakQueue(DISSECT_QUEUE, player.skillCycles("stat.cooking", DISSECT_TICKS))
        }
    }

    fun ProtectedAccess.dissectEel(): Boolean {
        val fewest = scaleRange(player.cookingLvl).first
        val scales = fewest + random.of(SCALE_SPREAD)
        val product =
            SkillingProduct(
                player = player,
                skill = "stat.cooking",
                item = "obj.snakeboss_scale",
                count = scales,
                experience = BASE_XP + XP_PER_SCALE * scales,
                source = SkillingProductSource.SacredEelDissection,
                inputs = listOf(SkillingInput(EEL)),
            )
        when (awardSkillingProduct(product)) {
            SkillingAwardResult.Success -> {
                anim("seq.snakeboss_sliceeel")
                publish(PlayerActivityEvent(player, PlayerActivity.DissectSacredEel))
                return true
            }
            SkillingAwardResult.InventoryFull -> mes("You don't have enough inventory space.")
            SkillingAwardResult.Cancelled -> {}
        }
        return false
    }

    companion object {
        private const val SCALE_SPREAD = 3

        fun scaleRange(cookingLevel: Int): IntRange {
            val fewest = 3 + (minOf(cookingLevel, TOP_LEVEL) - DISSECT_LEVEL) / LEVELS_PER_SCALE
            return fewest until fewest + SCALE_SPREAD
        }
    }
}

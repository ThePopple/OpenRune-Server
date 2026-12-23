package org.rsmod.content.skills.smithing

import org.rsmod.api.player.events.skilling.SkillingInput
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onOpLocCategoryU
import org.rsmod.content.skills.smithing.util.SmithingData
import org.rsmod.content.skills.smithing.util.SmithingUtils
import org.rsmod.content.skills.smithing.util.SmithingUtils.hasHammer
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val ANTI_DRAGON_SHIELD = "obj.antidragonbreathshield"
private const val DRACONIC_VISAGE = "obj.dragonfire_visage"
private const val SKELETAL_VISAGE = "obj.skeletal_visage"
private const val SMITHING_LEVEL = 90
private const val SMITHING_XP = 2000.0

class DragonfireShieldScript : PluginScript() {
    override fun ScriptContext.startup() {
        for (visage in listOf(DRACONIC_VISAGE, SKELETAL_VISAGE)) {
            onOpLocCategoryU(SmithingData.ANVIL_CATEGORY, visage) { forge(visage) }
            onOpHeldU(visage, ANTI_DRAGON_SHIELD) {
                mes("You need to use an anvil to attach the visage to the shield.")
            }
        }
        onOpLocCategoryU(SmithingData.ANVIL_CATEGORY, ANTI_DRAGON_SHIELD) {
            when {
                DRACONIC_VISAGE in inv -> forge(DRACONIC_VISAGE)
                SKELETAL_VISAGE in inv -> forge(SKELETAL_VISAGE)
                else -> mes("Nothing interesting happens.")
            }
        }
    }

    private suspend fun ProtectedAccess.forge(visage: String) {
        if (!hasHammer()) {
            mes("You need a hammer to work metal with an anvil.")
            return
        }
        if (ANTI_DRAGON_SHIELD !in inv) {
            mes("You need an anti-dragon shield to attach the visage to.")
            return
        }
        val canForge =
            SmithingUtils.requireSmithingLevel(
                this,
                SMITHING_LEVEL,
                "attach the visage to the shield",
            )
        if (!canForge) {
            return
        }
        mesbox("You set to work, trying to attach the ancient visage to your anti-dragon shield...")
        delay(3)
        anim("seq.human_smithing")
        soundSynth("synth.anvil02")
        delay(6)
        val shield =
            when (visage) {
                DRACONIC_VISAGE -> "obj.dragonfire_shield_uncharged"
                else -> "obj.dragonfire_ward_uncharged"
            }
        if (forgeDragonfireShield(visage, shield)) {
            objbox(
                shield,
                "Even for an experienced armourer it is not an easy task, but eventually it is done.",
            )
        }
    }
}

fun ProtectedAccess.forgeDragonfireShield(visage: String, shield: String): Boolean {
    val product =
        SkillingProduct(
            player = player,
            skill = "stat.smithing",
            item = shield,
            experience = SMITHING_XP,
            source = SkillingProductSource.DragonfireShieldForging,
            inputs = listOf(SkillingInput(ANTI_DRAGON_SHIELD), SkillingInput(visage)),
        )
    return awardSkillingProduct(product) == SkillingAwardResult.Success
}

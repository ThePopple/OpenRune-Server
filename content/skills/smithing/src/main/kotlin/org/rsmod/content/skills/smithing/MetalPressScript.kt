package org.rsmod.content.skills.smithing

import org.rsmod.api.player.events.skilling.SkillingInput
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.player.stat.skillCycles
import org.rsmod.api.player.stat.smithingLvl
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onPlayerQueue
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.content.skills.smithing.util.SmithingUtils
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val BAR = "obj.iron_bar"
private const val PRESS_QUEUE = "queue.smithing_metal_press"
private const val PRESS_LEVEL = 45
private const val PRESS_TICKS = 4
private const val PRESS_XP = 20.0

/** The press in Piscatoris' furnace building, which Swan Song repairs. */
class MetalPressScript : PluginScript() {
    override fun ScriptContext.startup() {
        onOpLocU("loc.swan_press", BAR) { startPressing() }
        onPlayerQueue(PRESS_QUEUE) {
            if (player.smithingLvl >= PRESS_LEVEL && pressSheet() && BAR in inv) {
                // Continuations also count down on the tick they are queued.
                press(player.skillCycles("stat.smithing", PRESS_TICKS) + 1)
            }
        }
    }

    private suspend fun ProtectedAccess.startPressing() {
        if (!QuestRequirements.hasCompleted(player, "quest_swansong")) {
            mes("The press isn't working.")
            return
        }
        if (SmithingUtils.requireSmithingLevel(this, PRESS_LEVEL, "make an iron sheet")) {
            press(player.skillCycles("stat.smithing", PRESS_TICKS))
        }
    }

    private fun ProtectedAccess.press(delay: Int) {
        anim("seq.swan_machine_use")
        weakQueue(PRESS_QUEUE, delay)
    }
}

fun ProtectedAccess.pressSheet(): Boolean {
    val sheet =
        SkillingProduct(
            player = player,
            skill = "stat.smithing",
            item = "obj.iron_sheet",
            experience = PRESS_XP,
            source = SkillingProductSource.IronSheetPressing,
            inputs = listOf(SkillingInput(BAR)),
        )
    return awardSkillingProduct(sheet) == SkillingAwardResult.Success
}

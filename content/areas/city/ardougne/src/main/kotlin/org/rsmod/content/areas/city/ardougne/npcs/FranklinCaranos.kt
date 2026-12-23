package org.rsmod.content.areas.city.ardougne.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.script.onOpNpc1
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val IRON_SHEET = "obj.iron_sheet"
private const val SHEET_PRICE = 20

// TODO(content): [quest:swansong] Dialogue during and before the quest.
class FranklinCaranos : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1("npc.swan_franklin") { startDialogue(it.npc) { talk() } }
    }

    private suspend fun Dialogue.talk() {
        val sheets = access.invTotal(access.inv, IRON_SHEET)
        if (sheets > 0) {
            offer(sheets)
            return
        }
        chatNpc(happy, "Hello again, ${player.displayName}.")
        chatPlayer(quiz, "Hello. How's the repair work going?")
        chatNpc(
            neutral,
            "I'm working on it. I can always do with more iron sheets, so if you've got any more, " +
                "I'll give you $SHEET_PRICE gp per sheet.",
        )
        chatPlayer(happy, "Thanks, I'll remember that.")
    }

    private suspend fun Dialogue.offer(sheets: Int) {
        val question =
            if (sheets == 1) {
                "Were you wanting to sell me that iron sheet? I'd give you $SHEET_PRICE gp for it."
            } else {
                "Were you wanting to sell me those iron sheets? I'd give you " +
                    "${sheets * SHEET_PRICE} gp."
            }
        chatNpc(quiz, "Hello again, ${player.displayName}. $question")
        if (!choice2("Yes, that'll do nicely.", true, "No, I'd rather not.", false)) {
            chatPlayer(neutral, "No, I'd rather not.")
            chatNpc(neutral, "That's ok.")
            return
        }
        chatPlayer(happy, "Yes, that'll do nicely.")
        val sold = access.sellAllForCoins(IRON_SHEET, SHEET_PRICE)
        if (sold > 0) {
            access.publish(PlayerActivityEvent(player, PlayerActivity.SellIronSheets, sold))
        }
    }
}

package org.rsmod.content.areas.city.ardougne.npcs

import jakarta.inject.Inject
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.shops.Shops
import org.rsmod.game.entity.Npc
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class Aemad @Inject constructor(private val shops: Shops) : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1("npc.aemad") { startDialogue(it.npc) { talk(it.npc) } }
        onOpNpc3("npc.aemad") { shops.open(player, it.npc) }
    }

    private suspend fun Dialogue.talk(npc: Npc) {
        chatNpc(
            happy,
            "Hello there. You've come to the right place if you're looking for adventurer's " +
                "equipment.",
        )
        val interested =
            choice2(
                "Oh that sounds interesting.",
                true,
                "No, I've come to the wrong place.",
                false,
            )
        if (interested) {
            chatPlayer(happy, "Oh that sounds interesting.")
            shops.open(player, npc)
        } else {
            chatPlayer(neutral, "No, sorry, I've come to the wrong place.")
            chatNpc(
                neutral,
                "Hmph. Well, perhaps next time you'll need something from me?",
            )
        }
    }
}

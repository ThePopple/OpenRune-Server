package org.rsmod.content.areas.misc.kandarin.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.content.skills.runecrafting.essence.teleportToRuneEssenceMine
import org.rsmod.game.entity.Npc
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class Brimstail : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1("npc.gnome_brimstail_1op") { startDialogue(it.npc) { brimstail() } }
        onOpNpc1("npc.gnome_brimstail_2op") { startDialogue(it.npc) { brimstail() } }
        onOpNpc3("npc.gnome_brimstail_2op") { teleport(it.npc) }
    }

    private suspend fun ProtectedAccess.teleport(npc: Npc) {
        startDialogue(npc) { teleport() }
    }

    private suspend fun Dialogue.brimstail() {
        chatNpc(happy, "Hello adventurer, what can I do for you?")
        if (!QuestRequirements.hasCompleted(player, "quest_runemysteries")) {
            justAChat()
            return
        }
        val chat =
            choice2(
                "Hello, just wanted a chat.",
                true,
                "Can you teleport me to the Rune Essence Mine?",
                false,
            )
        if (chat) {
            justAChat()
            return
        }
        chatPlayer(quiz, "Can you teleport me to the Rune Essence?")
        chatNpc(happy, "Okay. Hold onto your hat!")
        teleport()
    }

    private suspend fun Dialogue.justAChat() {
        chatPlayer(happy, "Hello, just wanted a chat.")
        chatNpc(happy, "It's always a pleasure to catch up with an another mage!")
    }

    private suspend fun Dialogue.teleport() {
        teleportToRuneEssenceMine()
        access.publish(PlayerActivityEvent(player, PlayerActivity.BrimstailEssenceTeleport))
    }
}

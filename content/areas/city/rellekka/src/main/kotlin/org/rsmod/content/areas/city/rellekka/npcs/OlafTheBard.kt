package org.rsmod.content.areas.city.rellekka.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.script.onOpNpc1
import org.rsmod.content.areas.city.rellekka.items.BASILISK_JAW
import org.rsmod.content.areas.city.rellekka.items.faceguardUnlocked
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class OlafTheBard : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1("npc.viking_olaf") { startDialogue(it.npc) { greet() } }
    }

    private suspend fun Dialogue.greet() {
        if (!QuestRequirements.hasCompleted(player, "quest_fremenniktrials")) {
            chatPlayer(happy, "Hello there. So you're a bard?")
            chatNpc(
                neutral,
                "I am afraid I cannot speak to outerlanders. Besides, I am busy composing an epic.",
            )
            return
        }
        chatNpc(
            happy,
            "Hello again to you ${player.displayName}. Us bards should stick together, what?",
        )
        val canLearnJaw =
            BASILISK_JAW in player.inv &&
                !player.faceguardUnlocked &&
                QuestRequirements.hasCompleted(player, "quest_fremennikexiles")
        if (!canLearnJaw) {
            return
        }
        val asksAboutJaw =
            choice2(
                "Do you know any great stories about Basilisk Jaws?",
                true,
                "Goodbye.",
                false,
            )
        if (asksAboutJaw) {
            basiliskJawStory()
        }
    }

    private suspend fun Dialogue.basiliskJawStory() {
        chatPlayer(quiz, "Do you know any great stories about Basilisk Jaws?")
        chatNpc(quiz, "Why do you ask?")
        objbox(BASILISK_JAW, "You show the Basilisk Jaw to Olaf.")
        chatNpc(
            shocked,
            "Oh my! This must be the jaw of a legendary Basilisk Knight. There's a great song " +
                "about how the Fremennik warriors of old would use these jaws to enhance their " +
                "helmets.",
        )
        chatPlayer(
            neutral,
            "I see. I have a nice helmet that Neitiznot's Burgher gave to me. I bet it would " +
                "work well with that.",
        )
        player.faceguardUnlocked = true
        chatNpc(
            happy,
            "I'm sure it would, ${player.displayName}. Now, do you want to hear the song?",
        )
        chatPlayer(worried, "Err... I think I'll pass. Thanks for the help though.")
    }
}

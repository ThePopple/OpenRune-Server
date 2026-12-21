package org.rsmod.content.areas.city.taverley.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.script.onOpNpc1
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Velrak the explorer, jailed in Taverley Dungeon with the key to its deeper half. */
class Velrak : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1("npc.velrak_the_explorer") { startDialogue(it.npc) { greeting() } }
    }

    private suspend fun Dialogue.greeting() {
        if (DUSTY_KEY in player.inv) {
            chatPlayer(quiz, "Are you still here?")
            chatNpc(
                sad,
                "Yes... I'm still plucking up the courage to run out past those Black Knights...",
            )
            return
        }
        chatNpc(happy, "Thank you for rescuing me! It isn't very comfy in this cell.")
        val explore =
            choice2(
                "So... do you know anywhere good to explore?",
                true,
                "Do I get a reward for freeing you?",
                false,
            )
        if (explore) offerKey() else askForReward()
    }

    private suspend fun Dialogue.offerKey() {
        chatPlayer(quiz, "So... do you know anywhere good to explore?")
        chatNpc(
            neutral,
            "Well, this dungeon was quite good to explore ...until I got captured, anyway. I was " +
                "given a key to an inner part of this dungeon by a mysterious cloaked stranger!",
        )
        chatNpc(
            sad,
            "It's rather tough for me to get that far into the dungeon however... I just keep " +
                "getting captured! Would you like to give it a go?",
        )
        if (!choice2("Yes please!", true, "No, it's too dangerous for me too.", false)) {
            chatPlayer(neutral, "No, it's too dangerous for me too.")
            chatNpc(neutral, "I don't blame you!")
            return
        }
        chatPlayer(happy, "Yes please!")
        if (access.invAdd(access.inv, DUSTY_KEY).failure) {
            mesbox("You don't have enough inventory space for the key.")
            return
        }
        objbox(DUSTY_KEY, "Velrak reaches somewhere mysterious and passes you a key.")
    }

    private suspend fun Dialogue.askForReward() {
        chatPlayer(quiz, "Do I get a reward? For freeing you and all...")
        chatNpc(
            sad,
            "Well... not really... The Black Knights took all of my stuff before throwing me in " +
                "here to rot!",
        )
    }

    private companion object {
        const val DUSTY_KEY = "obj.dusty_key"
    }
}

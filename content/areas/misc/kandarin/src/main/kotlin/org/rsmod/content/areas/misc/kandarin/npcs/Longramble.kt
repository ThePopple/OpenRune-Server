package org.rsmod.content.areas.misc.kandarin.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.boolVarBit
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpcU
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class Longramble : PluginScript() {
    // UNVERIFIED: which of the two varbits is the delivery and which the chat after the quest.
    private var Player.hasFed by boolVarBit("varbit.pog_longramble_delivery")
    private var Player.hasToldOfCity by boolVarBit("varbit.pog_longramble_done")

    override fun ScriptContext.startup() {
        onOpNpc1(LONGRAMBLE) { startDialogue(it.npc) { longramble() } }
        onOpNpcU(LONGRAMBLE) {
            if (it.objType.isType(TOADS_LEGS)) {
                startDialogue(it.npc) { longramble() }
            } else {
                mes("Nothing interesting happens.")
            }
        }
    }

    private suspend fun Dialogue.longramble() {
        if (access.feed()) {
            doubleobjbox(
                TOADS_LEGS,
                MINT_CAKE,
                "You hand over the tangled toads' legs to the very grateful-looking gnome. He " +
                    "stuffs them straight into his mouth and hands you a mint cake in return.",
            )
        }
        if (!player.hasToldOfCity && QuestRequirements.hasCompleted(player, "quest_pathofglouphrie")) {
            tellOfCity()
        } else {
            smallTalk()
        }
    }

    private fun ProtectedAccess.feed(): Boolean {
        if (player.hasFed || invReplace(inv, TOADS_LEGS, 1, MINT_CAKE).failure) {
            return false
        }
        player.hasFed = true
        publish(PlayerActivityEvent(player, PlayerActivity.FeedLongramble))
        return true
    }

    private suspend fun Dialogue.tellOfCity() {
        chatNpc(happy, "Hello there. How goes the hunt for Arposandra?")
        chatPlayer(
            sad,
            "I think I've found an entrance to the city, but it's too well defended. There's all " +
                "these traps, and some talking terrorbird guards!",
        )
        chatNpc(
            shocked,
            "Talking terrorbirds? There must be some strange magic being practised in there. " +
                "What do you plan to do?",
        )
        chatPlayer(sad, "I don't know. I think I've hit a dead end for now.")
        chatNpc(
            neutral,
            "That's a shame. Still, you've made a big discovery. It will be quite the tale to " +
                "tell... assuming anyone believes a story about talking terrorbirds, that is.",
        )
        player.hasToldOfCity = true
    }

    private suspend fun Dialogue.smallTalk() {
        chatNpc(happy, "Hello there.")
        chatPlayer(happy, "Hello, Longramble. How goes the hunt for the edge of the world?")
        chatNpc(
            happy,
            "Truth be told, I've found myself getting a bit side- tracked. The potential " +
                "discovery of Arposandra is quite an exciting one!",
        )
        chatPlayer(neutral, "And also quite dangerous.")
        chatNpc(
            neutral,
            "Yes, that's why I've not dared go inside again. It's much safer out here. Slightly " +
                "less smelly as well.",
        )
        chatPlayer(neutral, "Slightly being the key word there.")
    }

    private companion object {
        const val LONGRAMBLE = "npc.pog_gnome_longramble_vis"
        const val TOADS_LEGS = "obj.tangled_toads_legs"
        const val MINT_CAKE = "obj.aluft_gnome_mint_cake"
    }
}

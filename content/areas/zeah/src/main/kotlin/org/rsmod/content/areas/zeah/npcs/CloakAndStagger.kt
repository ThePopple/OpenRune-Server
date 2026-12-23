package org.rsmod.content.areas.zeah.npcs

import jakarta.inject.Inject
import org.rsmod.api.config.Constants
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.shops.Shops
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class CloakAndStagger @Inject constructor(private val shops: Shops) : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1(OSWALD) { startDialogue(it.npc) { oswald() } }
        onOpNpc3(OSWALD) { player.openBar() }
        onOpNpc1(SHERYL) { startDialogue(it.npc) { sheryl() } }
        onOpNpc3(SHERYL) { player.openBar() }
    }

    private suspend fun Dialogue.oswald() {
        val address =
            if (player.appearance.bodyType == Constants.bodytype_a) "lad" else "lassy"
        chatNpc(happy, "'Ello there $address! What can I be getting you?")
        barTalk()
    }

    private suspend fun Dialogue.sheryl() {
        chatNpc(happy, "Welcome to the Cloak and Stagger! Anything I can get you?")
        barTalk()
    }

    private suspend fun Dialogue.barTalk() {
        while (true) {
            when (
                choice5(
                    "I'd like to order a drink, please.",
                    1,
                    "Got anything special on tap?",
                    2,
                    "What is this place?",
                    3,
                    "Have you heard any rumours here?",
                    4,
                    "Actually, I think I need to be going.",
                    5,
                )
            ) {
                1 -> {
                    chatPlayer(happy, "I'd like to order a drink, please.")
                    chatNpc(happy, "Of course, what would you like?")
                    player.openBar()
                    return
                }
                2 -> specialOnTap()
                3 -> aboutBar()
                4 -> {
                    chatPlayer(quiz, "Have you heard any rumours here?")
                    chatNpc(neutral, "No, it hasn't been very busy lately.")
                    return
                }
                else -> {
                    chatPlayer(neutral, "Actually, I think I need to be going.")
                    chatNpc(happy, "Safe travels!")
                    return
                }
            }
        }
    }

    private suspend fun Dialogue.specialOnTap() {
        chatPlayer(quiz, "Got anything special on tap?")
        chatNpc(happy, "We're always running a keg of our locally-brewed ale, Lizardkicker.")
        chatNpc(neutral, "I will warn you though, its an acquired taste.")
        chatPlayer(quiz, "What's in it?")
        chatNpc(neutral, "Oh, the usual... Wheat, hops, yeast...")
        chatNpc(shifty, "...reptile scales...")
        chatPlayer(shocked, "Scales?!")
        chatNpc(neutral, "Don't worry about the scales.")
        chatNpc(quiz, "Was there anything else?")
    }

    private suspend fun Dialogue.aboutBar() {
        chatPlayer(quiz, "What is this place?")
        chatNpc(
            happy,
            "This here is the Cloak and Stagger. The finest drinking establishment in the whole " +
                "of Shayzien.",
        )
        chatPlayer(quiz, "Isn't it the only pub in the city?")
        chatNpc(happy, "Like I say, the finest in all of Shayzien!")
        chatNpc(
            neutral,
            "Most of our patrons are soldiers returning on leave from the frontlines. We do get a " +
                "few regular folk in too though.",
        )
        chatNpc(
            neutral,
            "By the way, its generally considered polite to buy a drink if you're going to stand " +
                "around and chat.",
        )
        chatNpc(quiz, "...With that said, is there anything else I can help you with?")
    }

    private fun Player.openBar() {
        shops.open(
            player = this,
            title = "The Cloak and Stagger",
            shopInv = "inv.shayzien_pub",
            buyPercentage = 55.0,
            sellPercentage = 100.0,
            changePercentage = 2.0,
        )
    }

    private companion object {
        const val OSWALD = "npc.shayzien_barman"
        const val SHERYL = "npc.shayzien_barmaid"
    }
}

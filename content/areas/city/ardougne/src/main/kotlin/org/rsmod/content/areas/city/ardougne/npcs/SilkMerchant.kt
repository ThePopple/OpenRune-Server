package org.rsmod.content.areas.city.ardougne.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.script.onOpNpc1
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val SILK = "obj.silk"

/** Buys silk by haggling in East Ardougne and Great Kourend; 60 coins each is his best price. */
class SilkMerchant : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1("npc.silk_merchant_ardougne") { startDialogue(it.npc) { talk() } }
        onOpNpc1("npc.silk_merchant") { startDialogue(it.npc) { talk() } }
    }

    private suspend fun Dialogue.talk() {
        if (SILK in access.inv) {
            haggle()
            return
        }
        chatNpc(neutral, "I buy silk. If you ever want to sell any silk, bring it here.")
        val noted = access.invTotal(access.inv, "obj.cert_silk")
        if (noted > 0) {
            refuseNotes(noted)
        }
    }

    private suspend fun Dialogue.refuseNotes(noted: Int) {
        chatPlayer(quiz, "I've got some silk here. Will you buy it?")
        chatNpc(quiz, "Silk? You're not carrying any silk.")
        chatPlayer(neutral, "Yes I am.")
        chatNpc(
            neutral,
            "No, you're carrying $noted bits of paper that say they can be exchanged for silk at a " +
                "bank or general store. I'm not buying those. Fetch me some real silk, then we'll " +
                "trade.",
        )
        chatPlayer(sad, "Oh, alright.")
    }

    private suspend fun Dialogue.haggle() {
        chatPlayer(happy, "Hello. I have some fine silk from far away to sell to you.")
        chatNpc(
            quiz,
            "Ah I may be interested in that. What sort of price were you looking at per piece of " +
                "silk?",
        )
        val offer = choice4("20 coins.", 20, "80 coins.", 80, "120 coins.", 120, "200 coins.", 200)
        chatPlayer(neutral, "$offer coins.")
        when (offer) {
            20 -> {
                chatNpc(happy, "Ok suits me.")
                sell(20)
            }
            80 -> offeredForty()
            120 -> offeredFifty()
            else ->
                chatNpc(
                    angry,
                    "Don't be ridiculous! That is far too much. You insult me with that price.",
                )
        }
    }

    private suspend fun Dialogue.offeredForty() {
        chatNpc(neutral, "80 coins? That's a bit steep! How about 40 coins?")
        when (
            choice3(
                "Ok, 40 sounds good.",
                40,
                "50, and that's my final price.",
                50,
                "No, that is not enough.",
                0,
            )
        ) {
            40 -> {
                chatPlayer(happy, "Ok, 40 sounds good.")
                sell(40)
            }
            50 -> {
                chatPlayer(neutral, "50, and that's my final price.")
                chatNpc(happy, "Done.")
                sell(50)
            }
            else -> chatPlayer(neutral, "No, that is not enough.")
        }
    }

    private suspend fun Dialogue.offeredFifty() {
        chatNpc(
            neutral,
            "You'll never get that much for it. I'll be generous and give you 50 for it.",
        )
        when (
            choice3(
                "Ok, I guess 50 will do.",
                50,
                "I'll give it to you for 60.",
                60,
                "No, that is not enough.",
                0,
            )
        ) {
            50 -> {
                chatPlayer(neutral, "Ok, I guess 50 will do.")
                sell(50)
            }
            60 -> {
                chatPlayer(neutral, "I'll give it to you for 60.")
                chatNpc(
                    neutral,
                    "You drive a hard bargain, but I guess that will have to do.",
                )
                sell(60)
            }
            else -> chatPlayer(neutral, "No, that is not enough.")
        }
    }

    private fun Dialogue.sell(price: Int) {
        if (access.sellAllForCoins(SILK, price) > 0) {
            access.publish(PlayerActivityEvent(player, PlayerActivity.SellSilk))
        }
    }
}

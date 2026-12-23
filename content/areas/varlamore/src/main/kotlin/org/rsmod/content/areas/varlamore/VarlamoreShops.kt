package org.rsmod.content.areas.varlamore

import jakarta.inject.Inject
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onPlayerShopSold
import org.rsmod.api.shops.Shops
import org.rsmod.events.EventBus
import org.rsmod.game.entity.Npc
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class VarlamoreShops @Inject constructor(private val shops: Shops, private val eventBus: EventBus) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for (keeper in KEEPERS) {
            onOpNpc1(keeper.npc) { startDialogue(it.npc) { talk(keeper, it.npc) } }
            onOpNpc3(keeper.npc) { shops.open(player, it.npc) }
        }
        onOpNpc1(BLACKSMITH) { startDialogue(it.npc) { blacksmith(it.npc) } }
        onOpNpc3(BLACKSMITH) { shops.open(player, it.npc) }
        onPlayerShopSold {
            if (shop.inv.type.gameval == "inv.fortis_shop_silk" && item.gameval == "obj.silk") {
                eventBus.publish(PlayerActivityEvent(player, PlayerActivity.SellSilk))
            }
        }
    }

    private suspend fun Dialogue.talk(keeper: Keeper, npc: Npc) {
        chatNpc(neutral, keeper.greeting)
        if (choice2(keeper.accept, true, keeper.decline, false)) {
            chatPlayer(neutral, keeper.accept)
            keeper.acceptReply?.let { chatNpc(neutral, it) }
            shops.open(player, npc)
        } else {
            chatPlayer(neutral, keeper.decline)
            chatNpc(neutral, keeper.farewell)
        }
    }

    private suspend fun Dialogue.blacksmith(npc: Npc) {
        chatNpc(neutral, "Nilsal. Interested in buying some weapons or armour?")
        while (true) {
            when (choice3("Yes please.", 1, "Do you make these yourself?", 2, "No thanks.", 3)) {
                1 -> {
                    chatPlayer(happy, "Yes please.")
                    shops.open(player, npc)
                    return
                }
                2 -> aboutSmithing()
                else -> {
                    chatPlayer(neutral, "No thanks.")
                    chatNpc(
                        neutral,
                        "As you wish. You are always welcome to return if you change your mind.",
                    )
                    return
                }
            }
        }
    }

    private suspend fun Dialogue.aboutSmithing() {
        chatPlayer(quiz, "Do you make these yourself?")
        chatNpc(
            neutral,
            "Of course, and you won't find anything finer than what I offer. I didn't become the " +
                "official blacksmith to the Royal Family of Varlamore by producing subpar goods.",
        )
        chatPlayer(
            quiz,
            "You're the official blacksmith? Does that mean you can sell me some armour like the " +
                "knights around here wear?",
        )
        chatNpc(quiz, "Are you a Knight of Varlamore?")
        chatPlayer(neutral, "No.")
        chatNpc(
            neutral,
            "Than I cannot. However, I still have plenty of other items that might interest you. " +
                "Would you like to take a look?",
        )
    }

    private class Keeper(
        val npc: String,
        val greeting: String,
        val accept: String,
        val acceptReply: String?,
        val farewell: String,
        val decline: String = "No thanks.",
    )

    private companion object {
        const val BLACKSMITH = "npc.fortis_shop_blacksmith"

        val KEEPERS =
            listOf(
                Keeper(
                    npc = "npc.fortis_shop_general_1",
                    greeting = "Nilsal. Can I help you?",
                    accept = "What do you have for sale?",
                    acceptReply = "Take a look.",
                    farewell = "Very well.",
                ),
                Keeper(
                    npc = "npc.fortis_shop_general_2",
                    greeting = "Hello there. How can I help you?",
                    accept = "What do you have for sale?",
                    acceptReply = "See for yourself.",
                    farewell = "Very well.",
                    decline = "I'm good, thanks.",
                ),
                Keeper(
                    npc = "npc.tal_teklan_archery_trader",
                    greeting =
                        "Hello there, iknami. Are you interested in some archery supplies?",
                    accept = "Yes please.",
                    acceptReply = null,
                    farewell = "Well, you know where I am if you change your mind, iknami.",
                ),
                Keeper(
                    npc = "npc.fortis_shop_silk",
                    greeting = "Nilsal. Looking to buy some fine silks?",
                    accept = "Yes please.",
                    acceptReply = null,
                    farewell = "You're missing out, but suit yourself.",
                ),
                Keeper(
                    npc = "npc.fortis_bartender_1",
                    greeting = "Welcome to The Flaming Arrow. What can I get for you?",
                    accept = "Let's see what you have.",
                    acceptReply = null,
                    farewell = "As you wish.",
                    decline = "Nothing for me, thanks.",
                ),
                Keeper(
                    npc = "npc.fortis_bartender_2",
                    greeting =
                        "Welcome to Atlazora's Rest. If you're in need of a drink, then you're " +
                            "in the right place.",
                    accept = "Show me what you have.",
                    acceptReply = null,
                    farewell = "Fair enough.",
                    decline = "I'm good, thanks.",
                ),
            )
    }
}

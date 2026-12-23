package org.rsmod.content.areas.misc.kandarin.npcs

import jakarta.inject.Inject
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onOpNpc4
import org.rsmod.api.script.onOpNpc5
import org.rsmod.api.shops.Shops
import org.rsmod.content.interfaces.bank.openCollectionBox
import org.rsmod.content.interfaces.bank.tryOpenBank
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class ArnoldLydspor
@Inject
constructor(private val shops: Shops, private val objRepo: ObjRepository) : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1(ARNOLD) { startDialogue(it.npc) { arnold() } }
        onOpNpc3(ARNOLD) { player.openSupplies() }
        onOpNpc4(ARNOLD) { tryOpenBank() }
        onOpNpc5(ARNOLD) { openCollectionBox() }
    }

    private suspend fun Dialogue.arnold() {
        chatNpc(happy, "Ah, you come back! What you want from Arnold, heh?")
        when (
            choice5(
                "Can you open my bank account, please?",
                1,
                "I'd like to check my Bank PIN settings.",
                2,
                "I'd like to collect items.",
                3,
                "Would you like to trade?",
                4,
                "Nothing, I just came to chat.",
                5,
            )
        ) {
            1 -> access.tryOpenBank()
            2 -> access.ifOpenMainModal("interface.bankpin_settings")
            3 -> access.openCollectionBox()
            4 -> {
                chatPlayer(quiz, "Would you like to trade?")
                chatNpc(happy, "Ja, I have wide range of stock...")
                player.openSupplies()
            }
            else -> chat()
        }
    }

    private suspend fun Dialogue.chat() {
        chatPlayer(happy, "Nothing, I just came to chat.")
        chatNpc(
            happy,
            "Ah, that is nice - always I like to chat, but Herr Caranos tell me to get back to " +
                "work! Here, you been nice, so have a present:",
        )
        access.invAddOrDrop(objRepo, "obj.cabbage")
        access.publish(PlayerActivityEvent(player, PlayerActivity.ReceiveArnoldGift))
        chatPlayer(quiz, "A cabbage?")
        chatNpc(happy, "Ja, cabbage is good for you!")
        chatPlayer(confused, "Um... thanks!")
    }

    private fun Player.openSupplies() {
        shops.open(
            player = this,
            title = "Arnold's Eclectic Supplies.",
            shopInv = "inv.skill_guide_crafting_leather",
            buyPercentage = 55.0,
            sellPercentage = 105.0,
            changePercentage = 2.0,
        )
    }

    private companion object {
        const val ARNOLD = "npc.swan_arnold"
    }
}

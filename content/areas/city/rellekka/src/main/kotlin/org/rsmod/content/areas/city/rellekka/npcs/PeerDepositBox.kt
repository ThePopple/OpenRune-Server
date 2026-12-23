package org.rsmod.content.areas.city.rellekka.npcs

import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.vars.boolVarBit
import org.rsmod.api.player.vars.boolVarp
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onPlayerIfOpened
import org.rsmod.content.interfaces.depositbox.DepositBoxEvent
import org.rsmod.content.interfaces.depositbox.openDepositBox
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private var Player.usingPeerDepositBox by boolVarp("varp.peer_deposit_box")
private val Player.fremennikEasyDiary by boolVarBit("varbit.fremennik_diary_easy_complete")

class PeerDepositBox : PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc3("npc.viking_peer") { startDialogue(it.npc) { openPeerDepositBox() } }
        onPlayerIfOpened("interface.bank_depositbox") { player.usingPeerDepositBox = false }
        onEvent<DepositBoxEvent> {
            if (player.usingPeerDepositBox) {
                eventBus.publish(PlayerActivityEvent(player, PlayerActivity.DepositWithPeer))
            }
        }
    }
}

internal suspend fun Dialogue.openPeerDepositBox() {
    if (!player.fremennikEasyDiary) {
        chatNpc(
            neutral,
            "I cannot do that for you until you have completed the easy tier of the Fremennik " +
                "achievement diary.",
        )
        return
    }
    player.usingPeerDepositBox = access.openDepositBox()
}

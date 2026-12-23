package org.rsmod.content.areas.misc.kandarin.npcs

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import net.rsprot.protocol.game.incoming.resumed.ResumePauseButton
import net.rsprot.protocol.util.CombinedId
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.enums.NamedEnums.essence_mine_teleporter_exits
import org.rsmod.api.net.rsprot.handlers.ResumePauseButtonHandler
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.interact.NpcEvents
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.entity.Npc
import org.rsmod.game.inv.InvObj
import org.rsmod.map.CoordGrid

@Execution(ExecutionMode.SAME_THREAD)
class KandarinNpcsTest {
    @Test
    fun GameTestState.`longramble takes one dish and gives one mint cake only once`() =
        runGameTest(Longramble::class) {
            val done = recordActivities()
            player.clearInv()
            talk(LONGRAMBLE)
            player.clearPendingAction()
            assertEquals(emptyList<PlayerActivity>(), done)

            player.fillInv(InvObj(TOADS_LEGS))
            talk(LONGRAMBLE)
            player.clearPendingAction()
            repeat(2) {
                talk(LONGRAMBLE)
                player.clearPendingAction()
            }
            assertEquals(player.inv.size - 1, player.inv.count(TOADS_LEGS))
            assertEquals(1, player.inv.count(MINT_CAKE))
            assertEquals(listOf(PlayerActivity.FeedLongramble), done)
        }

    @Test
    fun GameTestState.`arnold gives one cabbage and drops it when the pack is full`() =
        runInjectedGameTest(Deps::class, null, ArnoldLydspor::class) { deps ->
            val done = recordActivities()
            player.observerUUID = 1
            player.clearInv()
            chatWithArnold()
            assertEquals(1, player.inv.count(CABBAGE))

            player.fillInv()
            chatWithArnold()
            assertEquals(0, player.inv.count(CABBAGE))
            val cabbage = CABBAGE.asRSCM(RSCMType.OBJ)
            assertEquals(1, deps.objs.findAll(player.coords).count { it.type == cabbage })
            assertEquals(List(2) { PlayerActivity.ReceiveArnoldGift }, done)
        }

    @Test
    fun GameTestState.`brimstail is a rune essence teleporter that returns to his cave`() =
        runGameTest {
            val exits =
                essence_mine_teleporter_exits.backing.entries.associate { it.key.id to it.value }
            assertEquals(
                CoordGrid(2409, 9817),
                exits["npc.gnome_brimstail".asRSCM(RSCMType.NPC)],
            )
        }

    private fun GameTestScope.chatWithArnold() {
        talk("npc.swan_arnold")
        continueDialogue()
        continueDialogue(option = 5)
        repeat(2) { continueDialogue() }
        player.clearPendingAction()
    }

    private fun GameTestScope.recordActivities(): List<PlayerActivity> {
        val done = mutableListOf<PlayerActivity>()
        eventBus.subscribeUnbound(PlayerActivityEvent::class.java) { done += activity }
        return done
    }

    private fun GameTestScope.talk(type: String) {
        val npc = Npc(type, player.coords.translateZ(1))
        player.withProtectedAccess { check(eventBus.publish(this, NpcEvents.Op1(npc))) }
    }

    private fun GameTestScope.continueDialogue(option: Int = -1) {
        val component =
            when {
                player.ui.containsModal("interface.chat_left") -> "component.chat_left:continue"
                player.ui.containsModal("interface.chat_right") -> "component.chat_right:continue"
                player.ui.containsModal("interface.chatmenu") -> "component.chatmenu:options"
                else -> error("No open dialogue")
            }
        val packed = component.asRSCM(RSCMType.COMPONENT)
        ResumePauseButtonHandler()
            .handle(
                player,
                ResumePauseButton(CombinedId(packed ushr 16, packed and 0xffff), option),
            )
    }

    private class Deps @Inject constructor(val objs: ObjRepository)

    private companion object {
        const val LONGRAMBLE = "npc.pog_gnome_longramble_vis"
        const val TOADS_LEGS = "obj.tangled_toads_legs"
        const val MINT_CAKE = "obj.aluft_gnome_mint_cake"
        const val CABBAGE = "obj.cabbage"
    }
}

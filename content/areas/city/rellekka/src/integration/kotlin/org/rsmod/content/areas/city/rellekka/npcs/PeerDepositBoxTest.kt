package org.rsmod.content.areas.city.rellekka.npcs

import dev.openrune.ServerCacheManager
import dev.openrune.types.aconverted.interf.IfButtonOp
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.interact.NpcEvents
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.interfaces.bank.scripts.BankInvScript
import org.rsmod.content.interfaces.depositbox.openDepositBox
import org.rsmod.content.interfaces.depositbox.scripts.DepositBoxInterfaceScript
import org.rsmod.game.entity.Npc
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class PeerDepositBoxTest {
    @Test
    fun GameTestState.`only a deposit made through peer counts and nothing is lost`() =
        runGameTest(
            PeerDepositBox::class,
            BankInvScript::class,
            DepositBoxInterfaceScript::class,
        ) {
            val done = mutableListOf<PlayerActivity>()
            eventBus.subscribeUnbound(PlayerActivityEvent::class.java) { done += activity }
            val bank = player.invMap.getOrPut("inv.bank")
            player.clearInv()
            for (slot in 0 until 4) player.inv[slot] = InvObj(BEER)

            askPeer()
            assertModalNotOpen(DEPOSIT_BOX)
            player.clearPendingAction()

            player.setVarBit("varbit.fremennik_diary_easy_complete", 1)
            askPeer()
            assertModalOpen(DEPOSIT_BOX)
            depositFirst(slot = 10)
            assertEquals(emptyList<PlayerActivity>(), done)
            depositFirst(slot = 0)
            assertEquals(listOf(PlayerActivity.DepositWithPeer), done)
            assertEquals(3, player.inv.count(BEER))
            assertEquals(1, bank.count(BEER))

            player.ifClose()
            player.withProtectedAccess { openDepositBox() }
            depositFirst(slot = 1)
            assertEquals(listOf(PlayerActivity.DepositWithPeer), done)
            assertEquals(2, player.inv.count(BEER))
            assertEquals(2, bank.count(BEER))
        }

    private fun GameTestScope.askPeer() {
        val npc = Npc("npc.viking_peer", player.coords.translateZ(1))
        player.withProtectedAccess { check(eventBus.publish(this, NpcEvents.Op3(npc))) }
    }

    private fun GameTestScope.depositFirst(slot: Int) {
        val items = ServerCacheManager.fromComponent("component.bank_depositbox:inventory")
        player.ifButton(items, comsub = slot, op = IfButtonOp.Op2)
        advance()
    }

    private companion object {
        const val BEER = "obj.beer"
        const val DEPOSIT_BOX = "interface.bank_depositbox"
    }
}

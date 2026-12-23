package org.rsmod.content.areas.city.falador.npcs

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.random.GameRandom
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class MolePartsTest {
    @Test
    fun GameTestState.`every part gives its nests, five for an immaculate skin`() =
        runInjectedGameTest(GameRandom::class, null, FaladorTownsfolkScript::class) { rolls ->
            player.clearInv()
            player.inv[0] = InvObj("obj.mole_claw")
            player.inv[1] = InvObj("obj.cert_mole_claw", 3)
            player.inv[2] = InvObj("obj.mole_skin")
            player.inv[3] = InvObj("obj.cert_mole_skin", 2)
            player.inv[4] = InvObj("obj.immaculate_mole_skin")
            assertTrue(trade(rolls))
            assertEquals(12, nests())
            assertEquals(12, player.inv.occupiedSpace())
        }

    @Test
    fun GameTestState.`notes that do not fit stay in the inventory`() =
        runInjectedGameTest(GameRandom::class, null, FaladorTownsfolkScript::class) { rolls ->
            player.clearInv()
            player.inv[0] = InvObj("obj.cert_mole_claw", 100)
            assertFalse(trade(rolls))
            assertEquals(100, nests() + player.inv.count("obj.cert_mole_claw"))
            assertEquals(27, nests())
        }

    @Test
    fun GameTestState.`an immaculate skin without room for five nests is kept`() =
        runInjectedGameTest(GameRandom::class, null, FaladorTownsfolkScript::class) { rolls ->
            player.fillInv()
            for (slot in 0..3) player.inv[slot] = null
            player.inv[0] = InvObj("obj.immaculate_mole_skin")
            assertFalse(trade(rolls))
            assertEquals(1, player.inv.count("obj.immaculate_mole_skin"))
            assertEquals(0, nests())
        }

    private fun GameTestScope.trade(rolls: GameRandom): Boolean {
        var all = false
        player.withProtectedAccess { all = MoleParts.tradeAll(this, rolls) }
        return all
    }

    private fun GameTestScope.nests(): Int = NESTS.sumOf { player.inv.count(it) }

    private companion object {
        val NESTS =
            listOf("obj.bird_nest_decentseeds_jan2019", "obj.bird_nest_ring", "obj.bird_nest_empty")
    }
}

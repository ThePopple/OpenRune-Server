package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class LostRelicItemsTest {
    @Test
    fun GameTestState.`only missing items are handed out, once each`() =
        runInjectedGameTest(Deps::class) { deps ->
            deps.support.join(player)
            val bank = deps.support.bank(player)
            deps.support.pick(player, "Butler's Bell")
            deps.support.pick(player, "Barbarian Gathering")
            bank[0] = InvObj(CLOSED_KNAPSACK)
            player.inv[0] = InvObj("obj.spade")

            repeat(2) { assertTrue(deps.lost.collect(player).isEmpty()) }

            for (item in listOf(BELL, "obj.spade", "obj.dramen_staff", "obj.ii_impling_jar")) {
                assertEquals(1L, player.inv.total(item) + bank.total(item), item)
            }
            assertEquals(0L, player.inv.total(KNAPSACK) + bank.total(KNAPSACK))
            assertEquals(0L, player.inv.total("obj.league_guardian_summon"))
            assertTrue(deps.lost.missing(player).isEmpty())
        }

    @Test
    fun GameTestState.`items go to the bank, and are not lost when both are full`() =
        runInjectedGameTest(Deps::class) { deps ->
            deps.support.join(player)
            val bank = deps.support.bank(player)
            deps.support.pick(player, "Butler's Bell")
            for (slot in player.inv.indices) player.inv[slot] = InvObj("obj.shark")

            assertTrue(deps.lost.collect(player).isEmpty())
            assertEquals(1L, bank.total(BELL))
            assertEquals(player.inv.size.toLong(), player.inv.total("obj.shark"))

            for (slot in bank.indices) bank[slot] = InvObj("obj.coins")
            assertTrue(BELL in deps.lost.collect(player))
            assertEquals(0L, bank.total(BELL))
            assertTrue(BELL in deps.lost.missing(player))
        }

    class Deps
    @Inject
    constructor(val support: RelicTestSupport, val lost: LostRelicItems)

    private companion object {
        const val BELL = "obj.league_butlers_bell"
        const val KNAPSACK = "obj.barbarian_knapsack"
        const val CLOSED_KNAPSACK = "obj.barbarian_knapsack_closed"
    }
}

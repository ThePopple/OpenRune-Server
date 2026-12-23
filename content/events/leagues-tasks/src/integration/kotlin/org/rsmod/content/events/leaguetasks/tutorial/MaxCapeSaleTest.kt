package org.rsmod.content.events.leaguetasks.tutorial

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.effects.total
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class MaxCapeSaleTest {
    @Test
    fun GameTestState.`a maxed player pays once and gets the cape and hood`() = runGameTest {
        prepare(coins = MAX_CAPE_PRICE + 5, freeSlots = 2)

        assertEquals(MaxCapeSale.Sold, buy())
        assertInv(coins = 5, capes = 1, junk = 25)

        assertEquals(MaxCapeSale.TooFewCoins, buy())
        assertInv(coins = 5, capes = 1, junk = 25)
    }

    @Test
    fun GameTestState.`one coin short takes nothing`() = runGameTest {
        prepare(coins = MAX_CAPE_PRICE - 1, freeSlots = 2)

        assertEquals(MaxCapeSale.TooFewCoins, buy())
        assertInv(coins = MAX_CAPE_PRICE - 1, capes = 0, junk = 25)
    }

    @Test
    fun GameTestState.`room for only one of the two items takes nothing`() = runGameTest {
        prepare(coins = MAX_CAPE_PRICE + 5, freeSlots = 1)

        assertEquals(MaxCapeSale.TooLittleSpace, buy())
        assertInv(coins = MAX_CAPE_PRICE + 5, capes = 0, junk = 26)
    }

    @Test
    fun GameTestState.`one skill at 98 is refused`() = runGameTest {
        prepare(coins = MAX_CAPE_PRICE, freeSlots = 2)
        player.statMap.setBaseLevel("stat.hunter", 98)

        assertEquals(MaxCapeSale.NotMaxed, buy())
        assertInv(coins = MAX_CAPE_PRICE, capes = 0, junk = 25)
    }

    private fun GameTestScope.prepare(coins: Int, freeSlots: Int) {
        for (stat in ServerCacheManager.getStats().values.filterNot { it.unreleased }) {
            player.statMap.setBaseLevel(stat.gameval, 99)
        }
        player.clearAllInvs()
        player.inv[0] = InvObj("obj.coins", coins)
        for (slot in 1 until player.inv.size - freeSlots) {
            player.inv[slot] = InvObj("obj.kebab")
        }
    }

    private fun GameTestScope.buy(): MaxCapeSale {
        var result: MaxCapeSale? = null
        player.withProtectedAccess { result = buyMaxCape() }
        return checkNotNull(result)
    }

    private fun GameTestScope.assertInv(coins: Int, capes: Int, junk: Int) {
        assertEquals(coins.toLong(), player.inv.total("obj.coins"))
        assertEquals(capes.toLong(), player.inv.total("obj.skillcape_max"))
        assertEquals(capes.toLong(), player.inv.total("obj.skillcape_max_hood"))
        assertEquals(junk.toLong(), player.inv.total("obj.kebab"))
    }
}

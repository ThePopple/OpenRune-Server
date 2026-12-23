package org.rsmod.content.areas.city.ardougne.npcs

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class CoinSalesTest {
    @Test
    fun GameTestState.`a sale pays once for everything held`() =
        runGameTest(SilkMerchant::class, FranklinCaranos::class, GrandpaJack::class) {
            player.fillInv(InvObj("obj.silk"))
            val sold = mutableListOf<Int>()
            repeat(2) { player.withProtectedAccess { sold += sellAllForCoins("obj.silk", 60) } }
            assertEquals(listOf(28, 0), sold)
            assertEquals(0, player.inv.count("obj.silk"))
            assertEquals(1680, player.inv.count("obj.coins"))
        }

    @Test
    fun GameTestState.`a coin stack that cannot hold the payment stops the sale`() =
        runGameTest(FranklinCaranos::class) {
            player.clearInv()
            player.inv[0] = InvObj("obj.coins", Int.MAX_VALUE - 39)
            player.inv[1] = InvObj("obj.iron_sheet")
            player.inv[2] = InvObj("obj.iron_sheet")
            player.withProtectedAccess { assertEquals(0, sellAllForCoins("obj.iron_sheet", 20)) }
            assertEquals(2, player.inv.count("obj.iron_sheet"))
            assertEquals(Int.MAX_VALUE - 39, player.inv.count("obj.coins"))
        }

    @Test
    fun GameTestState.`the rod costs five coins and a refused sale is free`() =
        runGameTest(GrandpaJack::class) {
            for ((coins, bought) in listOf(4 to false, 5 to true, 6 to false)) {
                player.fillInv()
                player.inv[0] = InvObj("obj.coins", coins)
                player.withProtectedAccess {
                    assertEquals(bought, buyForCoins("obj.fishing_rod", 5))
                }
                assertEquals(if (bought) 1 else 0, player.inv.count("obj.fishing_rod"))
                assertEquals(if (bought) coins - 5 else coins, player.inv.count("obj.coins"))
            }
        }
}

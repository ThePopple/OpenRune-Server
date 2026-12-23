package org.rsmod.content.events.leaguetasks.shops

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.player.stopInvTransmit
import org.rsmod.api.shops.Shops
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope

class ShopsHolder @Inject constructor(val shops: Shops)

@Execution(ExecutionMode.SAME_THREAD)
class LeagueShopStockTest {
    @Test
    fun GameTestState.`shops open with their league stock and others keep their own`() =
        runInjectedGameTest(ShopsHolder::class, null, LeagueShopsScript::class) { holder ->
            for ((normal, league) in STOCK) {
                assertEquals(league, open(holder.shops, normal))
            }
            assertEquals("inv.fortis_shop_farming", open(holder.shops, "inv.fortis_shop_farming"))

            assertStocks("inv.league_trailblazer_slayershop", "obj.elemental_shield")
            assertStocks("inv.league_trailblazer_slayershop", "obj.antidragonbreathshield")
            assertStocks("inv.trader_shop_sunsetcoast_leagues", "obj.hunting_crossbow")
            assertStocks("inv.adventurershop_leagues", "obj.wrath_talisman")
        }

    @Test
    fun GameTestState.`shops keep their normal stock without the league script`() =
        runInjectedGameTest(ShopsHolder::class, null) { holder ->
            for (normal in STOCK.keys) {
                assertEquals(normal, open(holder.shops, normal))
            }
        }

    private fun GameTestScope.open(shops: Shops, inv: String): String {
        shops.open(player, "Shop", inv, 40.0, 130.0, 3.0)
        val opened = checkNotNull(player.openedShop).inv
        player.stopInvTransmit(opened)
        return opened.type.gameval
    }

    private fun assertStocks(inv: String, item: String) {
        val stock = checkNotNull(ServerCacheManager.getInventory(inv)).stock
        assertTrue(stock.any { it.obj == item.asRSCM() && it.count > 0 })
    }

    private companion object {
        val STOCK =
            mapOf(
                "inv.slayershop" to "inv.league_trailblazer_slayershop",
                "inv.slayershop_pre_porcine" to "inv.league_trailblazer_slayershop_preporcine",
                "inv.fortis_shop_general_1" to "inv.fortis_shop_general_league_6",
                "inv.fortis_shop_general_2" to "inv.fortis_shop_general_league_6",
                "inv.fortis_shop_blacksmith" to "inv.fortis_shop_blacksmith_league_6",
                "inv.tal_teklan_archershop" to "inv.tal_teklan_archershop_league_6",
                "inv.trader_shop_sunsetcoast" to "inv.trader_shop_sunsetcoast_leagues",
                "inv.adventurershop" to "inv.adventurershop_leagues",
            )
    }
}

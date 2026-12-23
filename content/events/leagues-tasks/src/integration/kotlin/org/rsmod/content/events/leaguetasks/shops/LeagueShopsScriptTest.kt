package org.rsmod.content.events.leaguetasks.shops

import dev.openrune.ServerCacheManager
import dev.openrune.types.InvStackType
import dev.openrune.types.InvStock
import dev.openrune.types.InventoryServerType
import dev.openrune.types.ItemServerType
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.rsmod.api.player.events.PlayerShopEvents
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.Inventory
import org.rsmod.game.shop.Shop

class LeagueShopsScriptTest {
    @Test
    fun GameTestState.`only the shop's own stock is endless`() =
        runGameTest(LeagueShopsScript::class) {
            val dagger = checkNotNull(ServerCacheManager.getItem("obj.bronze_dagger"))
            val whip = checkNotNull(ServerCacheManager.getItem("obj.abyssal_whip"))
            val chisel = checkNotNull(ServerCacheManager.getItem("obj.chisel"))
            val type =
                InventoryServerType(
                    size = 10,
                    stack = InvStackType.Always,
                    stock = listOf(InvStock(dagger.id, 5, 100), InvStock(chisel.id, 0, 100)),
                )
            val shop =
                Shop(Inventory(type, arrayOfNulls(10)), "currency.standard_gp", 60.0, 100.0, 2.0)

            fun depletes(item: ItemServerType): Boolean {
                val event = PlayerShopEvents.BuyPrepare(player, shop, item, item, baseCost = 1)
                eventBus.publish(event)
                return event.depletesStock
            }

            assertFalse(depletes(dagger))
            assertTrue(depletes(whip))
            assertTrue(depletes(chisel))
        }
}

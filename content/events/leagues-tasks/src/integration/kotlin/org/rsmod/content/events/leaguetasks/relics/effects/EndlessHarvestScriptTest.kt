package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj

class EndlessHarvestScriptTest {
    @Test
    fun GameTestState.`without the relic a catch is unchanged`() =
        runInjectedGameTest(RelicTestSupport::class, null, EndlessHarvestScript::class) { deps ->
            deps.join(player)

            val product = catch(player)
            assertEquals(SkillingAwardResult.Success, award(product))

            assertEquals(1L, player.inv.total(SHRIMP))
            assertEquals(XP, product.experience)
        }

    @Test
    fun GameTestState.`the relic doubles a catch and its xp and stops depletion`() =
        runInjectedGameTest(RelicTestSupport::class, null, EndlessHarvestScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BANK_TOGGLE, on = false)

            val product = catch(player)
            assertEquals(SkillingAwardResult.Success, award(product))

            assertEquals(2L, player.inv.total(SHRIMP))
            assertEquals(XP * 2, product.experience)
            assertFalse(product.depletes)
        }

    @Test
    fun GameTestState.`banking sends the catch to the main tab even with a full inventory`() =
        runInjectedGameTest(RelicTestSupport::class, null, EndlessHarvestScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BANK_TOGGLE, on = true)
            player.fillInv()
            val bank = deps.bank(player)
            bank[0] = InvObj(SHRIMP, 5)
            player.setVarBit("varbit.bank_tab_main", 1)

            assertEquals(SkillingAwardResult.Success, award(catch(player)))
            assertEquals(SkillingAwardResult.Success, award(catch(player, LOBSTER)))

            assertEquals(0L, player.inv.total(SHRIMP))
            assertEquals(InvObj(SHRIMP, 7), bank[0])
            assertEquals(InvObj(LOBSTER, 2), bank[1])
            assertEquals(2, player.vars["varbit.bank_tab_main"])
        }

    @Test
    fun GameTestState.`a bank with no room leaves the catch to the inventory`() =
        runInjectedGameTest(RelicTestSupport::class, null, EndlessHarvestScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BANK_TOGGLE, on = true)
            val bank = deps.bank(player)
            bank[0] = InvObj(SHRIMP, Int.MAX_VALUE - 1)
            player.setVarBit("varbit.bank_tab_main", 1)

            assertEquals(SkillingAwardResult.Success, award(catch(player)))

            assertEquals(Int.MAX_VALUE - 1, bank[0]?.count)
            assertEquals(2L, player.inv.total(SHRIMP))
        }

    @Test
    fun GameTestState.`banking fills a placeholder`() =
        runInjectedGameTest(RelicTestSupport::class, null, EndlessHarvestScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BANK_TOGGLE, on = true)
            val bank = deps.bank(player)
            bank[0] = InvObj("obj.placeholder_raw_shrimp", 0)
            player.setVarBit("varbit.bank_tab_main", 1)

            assertEquals(SkillingAwardResult.Success, award(catch(player)))

            assertEquals(InvObj(SHRIMP, 2), bank[0])
            assertEquals(1, player.vars["varbit.bank_tab_main"])
            assertEquals(0L, player.inv.total(SHRIMP))
        }

    private fun GameTestScope.award(product: SkillingProduct): SkillingAwardResult =
        product.player.awardSkillingProduct(eventBus, product)

    private fun catch(player: Player, item: String = SHRIMP): SkillingProduct =
        SkillingProduct(
            player = player,
            skill = "stat.fishing",
            item = item,
            experience = XP,
            source = SkillingProductSource.Fishing(checkNotNull(ServerCacheManager.getItem(item))),
        )

    private companion object {
        const val RELIC = "Endless Harvest"
        const val BANK_TOGGLE = "dbrow.league_relic_endless_harvest_toggle_bank"
        const val SHRIMP = "obj.raw_shrimp"
        const val LOBSTER = "obj.raw_lobster"
        const val XP = 10.0
    }
}

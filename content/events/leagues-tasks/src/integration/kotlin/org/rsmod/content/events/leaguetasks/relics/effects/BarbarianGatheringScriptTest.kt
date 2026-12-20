package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.player.events.interact.HeldBanksideEvents
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.player.stat.PlayerSkillXP
import org.rsmod.api.player.stat.skillNeedsBait
import org.rsmod.api.player.stat.skillTool
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class BarbarianGatheringScriptTest {
    @Test
    fun GameTestState.`bare hands count as crystal tools and fishing needs no bait`() =
        runInjectedGameTest(RelicTestSupport::class, null, BarbarianGatheringScript::class) { deps
            ->
            deps.join(player)
            withXpEvents { assertNull(player.skillTool(WOODCUTTING, null)) }

            deps.pick(player, RELIC)
            withXpEvents {
                assertEquals(InvObj("obj.crystal_axe"), player.skillTool(WOODCUTTING, null))
                assertEquals(InvObj("obj.crystal_pickaxe"), player.skillTool(MINING, null))
                assertEquals(false, player.skillNeedsBait(FISHING))
            }
        }

    @Test
    fun GameTestState.`unlocking grants one knapsack and never a second`() =
        runInjectedGameTest(RelicTestSupport::class, null, BarbarianGatheringScript::class) { deps
            ->
            deps.join(player)
            deps.bank(player)
            val (tier, relic) = deps.pick(player, RELIC)

            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))
            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))

            assertEquals(1L, player.inv.total(OPEN))
        }

    @Test
    fun GameTestState.`an open knapsack takes the catch and a full one leaves it to the inventory`() =
        runInjectedGameTest(
            RelicTestSupport::class,
            null,
            BarbarianGatheringScript::class,
            KnapsackScript::class,
        ) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.inv[0] = InvObj(OPEN, 1)
            val knapsack = Knapsack()

            assertEquals(SkillingAwardResult.Success, award(catch(player, SHRIMP)))
            assertEquals(listOf(Knapsack.Stack(0, SHRIMP.asRSCM(), 1)), knapsack.stacks(player))
            assertEquals(0L, player.inv.total(SHRIMP))

            knapsack.add(player, SHRIMP.asRSCM(), Knapsack.CAPACITY - 1)
            assertEquals(SkillingAwardResult.Success, award(catch(player, SHRIMP)))
            assertEquals(Knapsack.CAPACITY, knapsack.total(player))
            assertEquals(1L, player.inv.total(SHRIMP))
        }

    @Test
    fun GameTestState.`a closed knapsack takes nothing`() =
        runInjectedGameTest(RelicTestSupport::class, null, BarbarianGatheringScript::class) { deps
            ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.inv[0] = InvObj(CLOSED, 1)

            assertEquals(SkillingAwardResult.Success, award(catch(player, SHRIMP)))

            assertEquals(0, Knapsack().total(player))
            assertEquals(1L, player.inv.total(SHRIMP))
        }

    @Test
    fun GameTestState.`fill stores up to three kinds and the capacity, keeping every item`() =
        runGameTest(KnapsackScript::class) {
            player.clearInv()
            player.inv[0] = InvObj(OPEN, 1)
            player.inv[1] = InvObj(LOGS_NOTED_STACK, 200)
            listOf(SHRIMP, LOBSTER, "obj.iron_ore", "obj.coal").forEachIndexed { i, obj ->
                player.inv[2 + i] = InvObj(obj, 1)
            }
            val knapsack = Knapsack()
            knapsack.add(player, "obj.logs".asRSCM(), Knapsack.CAPACITY - 2)

            player.withProtectedAccess { opHeld1(0) }
            advance()

            assertEquals(Knapsack.CAPACITY, knapsack.total(player))
            assertEquals(Knapsack.TYPES, knapsack.stacks(player).size)
            val stored = knapsack.stacks(player).associate { it.obj to it.count }
            assertEquals(1, stored[SHRIMP.asRSCM()])
            assertEquals(1, stored[LOBSTER.asRSCM()])
            assertEquals(1L, player.inv.total("obj.iron_ore"))
            assertEquals(1L, player.inv.total("obj.coal"))
            assertEquals(200L, player.inv.total(LOGS_NOTED_STACK))
        }

    @Test
    fun GameTestState.`emptying into a bank keeps what the bank cannot take`() =
        runInjectedGameTest(RelicTestSupport::class, null, KnapsackScript::class) { deps ->
            val bank = deps.bank(player)
            bank[0] = InvObj(SHRIMP, Int.MAX_VALUE - 5)
            player.setVarBit("varbit.bank_tab_main", 1)
            val knapsack = Knapsack()
            knapsack.add(player, SHRIMP.asRSCM(), 20)
            knapsack.add(player, LOBSTER.asRSCM(), 7)

            emptyIntoBank()

            assertEquals(Int.MAX_VALUE.toLong(), bank.total(SHRIMP))
            assertEquals(7L, bank.total(LOBSTER))
            assertEquals(listOf(Knapsack.Stack(0, SHRIMP.asRSCM(), 15)), knapsack.stacks(player))

            emptyIntoBank()
            assertEquals(15, knapsack.total(player))
        }

    private fun GameTestScope.emptyIntoBank() {
        val type = checkNotNull(ServerCacheManager.getItem(OPEN))
        eventBus.publish(HeldBanksideEvents.Type(player, 0, type))
    }

    private fun GameTestScope.award(product: SkillingProduct): SkillingAwardResult =
        product.player.awardSkillingProduct(eventBus, product)

    private fun catch(player: Player, item: String): SkillingProduct =
        SkillingProduct(
            player = player,
            skill = FISHING,
            item = item,
            experience = 10.0,
            source = SkillingProductSource.Fishing(checkNotNull(ServerCacheManager.getItem(item))),
        )

    private fun GameTestScope.withXpEvents(action: () -> Unit) {
        val previous = PlayerSkillXP.eventBus
        PlayerSkillXP.eventBus = eventBus
        try {
            action()
        } finally {
            PlayerSkillXP.eventBus = previous
        }
    }

    private companion object {
        const val RELIC = "Barbarian Gathering"
        const val OPEN = "obj.barbarian_knapsack"
        const val CLOSED = "obj.barbarian_knapsack_closed"
        const val SHRIMP = "obj.raw_shrimp"
        const val LOBSTER = "obj.raw_lobster"
        const val LOGS_NOTED_STACK = "obj.cert_logs"
        const val WOODCUTTING = "stat.woodcutting"
        const val MINING = "stat.mining"
        const val FISHING = "stat.fishing"
    }
}

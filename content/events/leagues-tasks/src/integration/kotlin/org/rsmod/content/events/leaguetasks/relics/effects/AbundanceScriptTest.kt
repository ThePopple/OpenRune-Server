package org.rsmod.content.events.leaguetasks.relics.effects

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.player.stat.PlayerSkillXP
import org.rsmod.api.player.stat.stat
import org.rsmod.api.player.stat.statAdvance
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.inv.InvObj
import org.rsmod.game.stat.PlayerStatMap

@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class AbundanceScriptTest {
    @Test
    fun GameTestState.`an xp drop gains two more xp and twice its xp in banked coins`() =
        runInjectedGameTest(RelicTestSupport::class, null, AbundanceScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, INVENTORY_TOGGLE, on = false)
            val bank = deps.bank(player)

            withXpEvents { player.statAdvance(WOODCUTTING, 10.0, rate = 1.0, globalRate = 1.0) }

            assertEquals(120, player.statMap.getFineXP(WOODCUTTING))
            assertEquals(24L, bank.total(COINS))
            assertEquals(0L, player.inv.total(COINS))
        }

    @Test
    fun GameTestState.`inventory coins fall back to the bank when the inventory is full`() =
        runInjectedGameTest(RelicTestSupport::class, null, AbundanceScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, INVENTORY_TOGGLE, on = true)
            val bank = deps.bank(player)

            withXpEvents { player.statAdvance(WOODCUTTING, 10.0, rate = 1.0, globalRate = 1.0) }
            assertEquals(24L, player.inv.total(COINS))

            player.clearInv()
            player.fillInv(InvObj("obj.logs", 1))
            withXpEvents { player.statAdvance(WOODCUTTING, 10.0, rate = 1.0, globalRate = 1.0) }

            assertEquals(0L, player.inv.total(COINS))
            assertEquals(24L, bank.total(COINS))
        }

    @Test
    fun GameTestState.`coins are still earned at the xp cap`() =
        runInjectedGameTest(RelicTestSupport::class, null, AbundanceScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, INVENTORY_TOGGLE, on = false)
            val bank = deps.bank(player)
            player.statMap.setFineXP(WOODCUTTING, PlayerStatMap.MAX_FINE_XP)

            withXpEvents { player.statAdvance(WOODCUTTING, 10.0, rate = 1.0, globalRate = 1.0) }

            assertEquals(24L, bank.total(COINS))
        }

    @Test
    fun GameTestState.`unlocking the relic boosts non-combat skills by ten`() =
        runInjectedGameTest(RelicTestSupport::class, null, AbundanceScript::class) { deps ->
            deps.join(player)
            val (tier, relic) = deps.pick(player, RELIC)

            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))

            assertEquals(player.statBase(WOODCUTTING) + 10, player.stat(WOODCUTTING))
            assertEquals(player.statBase(ATTACK), player.stat(ATTACK))
        }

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
        const val RELIC = "Abundance"
        const val INVENTORY_TOGGLE = "dbrow.league_relic_abundance_toggle_coins_inv"
        const val COINS = "obj.coins"
        const val WOODCUTTING = "stat.woodcutting"
        const val ATTACK = "stat.attack"
    }
}

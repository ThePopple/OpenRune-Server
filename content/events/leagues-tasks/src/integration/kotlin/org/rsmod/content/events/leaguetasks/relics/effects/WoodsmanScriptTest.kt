package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.player.stat.PlayerSkillXP
import org.rsmod.api.player.stat.skillBatches
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.entity.Player
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.game.loc.LocEntity

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class WoodsmanScriptTest {
    @Test
    fun GameTestState.`burning turns chopped logs into firemaking xp`() =
        runInjectedGameTest(RelicTestSupport::class, null, WoodsmanScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BURN_TOGGLE, on = true)

            assertEquals(SkillingAwardResult.Success, award(chop(player)))

            assertEquals(0L, player.inv.total(LOGS))
            assertEquals(400, player.statMap.getFineXP("stat.firemaking"))
            assertEquals(250, player.statMap.getFineXP("stat.woodcutting"))
        }

    @Test
    fun GameTestState.`with burning off the logs are kept`() =
        runInjectedGameTest(RelicTestSupport::class, null, WoodsmanScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BURN_TOGGLE, on = false)

            assertEquals(SkillingAwardResult.Success, award(chop(player)))

            assertEquals(1L, player.inv.total(LOGS))
            assertEquals(0, player.statMap.getFineXP("stat.firemaking"))
        }

    @Test
    fun GameTestState.`fletching is batched only with the relic`() =
        runInjectedGameTest(RelicTestSupport::class, null, WoodsmanScript::class) { deps ->
            deps.join(player)
            withXpEvents {
                assertEquals(false, player.skillBatches("stat.fletching"))
                deps.pick(player, RELIC)
                assertEquals(true, player.skillBatches("stat.fletching"))
                assertEquals(false, player.skillBatches("stat.herblore"))
            }
        }

    private fun GameTestScope.award(product: SkillingProduct): SkillingAwardResult =
        product.player.awardSkillingProduct(eventBus, product)

    private fun chop(player: Player): SkillingProduct {
        val tree = checkNotNull(ServerCacheManager.getObject("loc.tree"))
        val logs = checkNotNull(ServerCacheManager.getItem(LOGS))
        val axe = checkNotNull(ServerCacheManager.getItem("obj.bronze_axe"))
        val loc = BoundLocInfo(player.coords, LocEntity(tree.id, 10, 0), 0, 1, 1, 0)
        return SkillingProduct(
            player = player,
            skill = "stat.woodcutting",
            item = LOGS,
            experience = 25.0,
            source = SkillingProductSource.Woodcutting(loc, logs, axe),
        )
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
        const val RELIC = "Woodsman"
        const val BURN_TOGGLE = "dbrow.league_relic_woodsman_toggle_burn"
        const val LOGS = "obj.logs"
    }
}

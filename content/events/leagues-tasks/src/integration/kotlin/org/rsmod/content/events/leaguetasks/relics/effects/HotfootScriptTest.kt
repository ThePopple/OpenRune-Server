package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.util.Wearpos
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
import org.rsmod.api.player.stat.resolveSkillRoll
import org.rsmod.api.table.mining.MiningRocksRow
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.game.loc.LocEntity

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class HotfootScriptTest {
    @Test
    fun GameTestState.`unlocking grants the boots once`() =
        runInjectedGameTest(RelicTestSupport::class, null, HotfootScript::class) { deps ->
            deps.join(player)
            deps.bank(player)
            val (tier, relic) = deps.pick(player, RELIC)

            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))
            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))

            assertEquals(1L, player.inv.total(BOOTS))
        }

    @Test
    fun GameTestState.`worn boots cook a catch and give its cooking xp`() =
        runInjectedGameTest(RelicTestSupport::class, null, HotfootScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.worn[Wearpos.Feet.slot] = InvObj(BOOTS)

            assertEquals(SkillingAwardResult.Success, award(fish(player, "obj.raw_shrimp")))

            assertEquals(1L, player.inv.total("obj.shrimp"))
            assertEquals(0L, player.inv.total("obj.raw_shrimp"))
            assertEquals(300, player.statMap.getFineXP("stat.cooking"))
        }

    @Test
    fun GameTestState.`worn boots smelt iron into steel and leave coal alone`() =
        runInjectedGameTest(RelicTestSupport::class, null, HotfootScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.worn[Wearpos.Feet.slot] = InvObj(BOOTS)

            assertEquals(SkillingAwardResult.Success, award(ore(player, "obj.iron_ore")))
            assertEquals(SkillingAwardResult.Success, award(ore(player, "obj.copper_ore")))
            assertEquals(SkillingAwardResult.Success, award(ore(player, "obj.coal")))

            assertEquals(1L, player.inv.total("obj.steel_bar"))
            assertEquals(1L, player.inv.total("obj.bronze_bar"))
            assertEquals(1L, player.inv.total("obj.coal"))
            assertEquals(0L, player.inv.total("obj.iron_ore"))
            assertEquals(237, player.statMap.getFineXP("stat.smithing"))
        }

    @Test
    fun GameTestState.`without the boots a catch stays raw`() =
        runInjectedGameTest(RelicTestSupport::class, null, HotfootScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)

            assertEquals(SkillingAwardResult.Success, award(fish(player, "obj.raw_shrimp")))

            assertEquals(1L, player.inv.total("obj.raw_shrimp"))
            assertEquals(0, player.statMap.getFineXP("stat.cooking"))
        }

    @Test
    fun GameTestState.`cooking never fails with the relic`() =
        runInjectedGameTest(RelicTestSupport::class, null, HotfootScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)

            withXpEvents {
                assertEquals(true, player.resolveSkillRoll("stat.cooking", 0.1, rolled = false))
                assertEquals(false, player.resolveSkillRoll("stat.mining", 0.1, rolled = false))
            }
        }

    private fun GameTestScope.award(product: SkillingProduct): SkillingAwardResult =
        product.player.awardSkillingProduct(eventBus, product)

    private fun fish(player: Player, item: String): SkillingProduct =
        SkillingProduct(
            player = player,
            skill = "stat.fishing",
            item = item,
            experience = 10.0,
            source = SkillingProductSource.Fishing(checkNotNull(ServerCacheManager.getItem(item))),
        )

    private fun ore(player: Player, item: String): SkillingProduct {
        val rock = MiningRocksRow.all().first { it.oreItemGameval == item }
        val loc = BoundLocInfo(player.coords, LocEntity(rock.rockObject.first().id, 10, 0), 0, 1, 1, 0)
        val pickaxe = checkNotNull(ServerCacheManager.getItem("obj.bronze_pickaxe"))
        return SkillingProduct(
            player = player,
            skill = "stat.mining",
            item = item,
            experience = 10.0,
            source = SkillingProductSource.Mining(loc, rock, pickaxe),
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
        const val RELIC = "Hotfoot"
        const val BOOTS = "obj.league_relic_agility_boots"
    }
}

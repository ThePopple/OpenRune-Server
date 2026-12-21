package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.player.events.skilling.SkillingInput
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.player.stat.PlayerSkillXP
import org.rsmod.api.player.stat.skillBatches
import org.rsmod.api.table.herblore.HerbloreFinishedRow
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.slayer.items.HerbSack
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class FriendlyForagerScriptTest {
    @Test
    fun GameTestState.`unlocking grants the pouch once`() =
        runInjectedGameTest(RelicTestSupport::class, null, FriendlyForagerScript::class) { deps ->
            deps.join(player)
            deps.bank(player)
            val (tier, relic) = deps.pick(player, RELIC)

            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))
            eventBus.publish(LeagueRelicUnlockedEvent(player, tier, relic))

            assertEquals(1L, player.inv.total(POUCH))
        }

    @Test
    fun GameTestState.`gathering forages a herb within reach that still has room`() =
        runInjectedGameTest(RelicTestSupport::class, null, FriendlyForagerScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.clearInv()
            player.inv[0] = InvObj(POUCH)
            val pouch = HerbSack()
            val reachable = pouch.herbs.filter { it.level <= 1 + 25 }
            val ranarr = pouch.herb("obj.unidentified_ranarr".asRSCM())!!
            for (herb in reachable - ranarr) {
                pouch.add(player, herb, HerbSack.LARGE_CAPACITY)
            }

            assertEquals(SkillingAwardResult.Success, award(catch(player)))

            assertEquals(1, pouch.count(player, ranarr))
            assertEquals(75, player.statMap.getFineXP("stat.herblore"))
            val unreachable = pouch.herbs - reachable.toSet()
            assertTrue(unreachable.all { pouch.count(player, it) == 0 })
        }

    @Test
    fun GameTestState.`gathering without the pouch forages nothing`() =
        runInjectedGameTest(RelicTestSupport::class, null, FriendlyForagerScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.clearInv()

            award(catch(player))

            assertEquals(0, HerbSack().total(player))
        }

    @Test
    fun GameTestState.`fill stops at the cap and keeps the rest in the inventory`() =
        runGameTest(FriendlyForagerScript::class) {
            player.clearInv()
            player.inv[0] = InvObj(POUCH)
            repeat(3) { player.inv[1 + it] = InvObj(GUAM) }
            player.inv[4] = InvObj(MARENTILL)
            player.inv[5] = InvObj("obj.logs")
            val pouch = HerbSack()
            val guam = pouch.herb(GUAM.asRSCM())!!
            pouch.add(player, guam, HerbSack.LARGE_CAPACITY - 1)

            player.withProtectedAccess { opHeld4(0) }
            advance()

            assertEquals(HerbSack.LARGE_CAPACITY, pouch.count(player, guam))
            assertEquals(2L, player.inv.total(GUAM))
            assertEquals(1, pouch.count(player, pouch.herb(MARENTILL.asRSCM())!!))
            assertEquals(0L, player.inv.total(MARENTILL))
            assertEquals(1L, player.inv.total("obj.logs"))
        }

    @Test
    fun GameTestState.`withdraw into a nearly full inventory keeps what does not fit`() =
        runGameTest(FriendlyForagerScript::class) {
            player.fillInv(InvObj("obj.logs"))
            player.inv[0] = InvObj(POUCH)
            repeat(4) { player.inv[1 + it] = null }
            val pouch = HerbSack()
            val guam = pouch.herb(GUAM.asRSCM())!!
            pouch.add(player, guam, 10)

            player.withProtectedAccess { opHeld3(0) }
            advance()

            assertEquals(4L, player.inv.total(GUAM))
            assertEquals(6, pouch.count(player, guam))
        }

    @Test
    fun GameTestState.`potions come out at four doses and the base is always used`() =
        runInjectedGameTest(RelicTestSupport::class, null, FriendlyForagerScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            val potion = HerbloreFinishedRow.all().first { it.outputGameval == "obj.3dose1attack" }
            repeat(20) {
                val product = brew(player, potion)
                eventBus.publish(SkillingProductPrepareEvent(product))
                assertEquals("obj.4dose1attack", product.item)
                assertEquals(potion.inputGamevals.first(), product.inputs.first().item)
            }
        }

    @Test
    fun GameTestState.`herblore is batched only with the relic`() =
        runInjectedGameTest(RelicTestSupport::class, null, FriendlyForagerScript::class) { deps ->
            deps.join(player)
            withXpEvents {
                assertEquals(false, player.skillBatches("stat.herblore"))
                deps.pick(player, RELIC)
                assertEquals(true, player.skillBatches("stat.herblore"))
            }
        }

    private fun GameTestScope.award(product: SkillingProduct): SkillingAwardResult =
        product.player.awardSkillingProduct(eventBus, product)

    private fun catch(player: Player): SkillingProduct =
        SkillingProduct(
            player = player,
            skill = "stat.fishing",
            item = "obj.raw_shrimp",
            experience = 10.0,
            source =
                SkillingProductSource.Fishing(
                    checkNotNull(ServerCacheManager.getItem("obj.raw_shrimp"))
                ),
        )

    private fun brew(player: Player, potion: HerbloreFinishedRow): SkillingProduct =
        SkillingProduct(
            player = player,
            skill = "stat.herblore",
            item = potion.outputGameval,
            source = SkillingProductSource.FinishedPotion(potion, false),
            inputs = potion.inputGamevals.map { SkillingInput(it, 1) },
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
        const val RELIC = "Friendly Forager"
        const val POUCH = "obj.foragers_pouch"
        const val GUAM = "obj.unidentified_guam"
        const val MARENTILL = "obj.unidentified_marentill"
    }
}

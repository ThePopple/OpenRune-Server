package org.rsmod.content.events.leaguetasks.relics.effects

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.table.ButlersBellActionsRow
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.Inventory

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class LeagueButlerTest {
    @Test
    fun GameTestState.`every job makes its rate for each whole minute once`() =
        runInjectedGameTest(LeagueButler::class) { butler ->
            for (row in ButlersBellActionsRow.all()) {
                for (processed in listOf(false, true)) {
                    val job = LeagueButler.Job(row, processed)
                    butler.collection(player).fillNulls()
                    butler.assign(player, job, minute = 1000)

                    butler.work(player, minute = 1010)
                    butler.work(player, minute = 1010)
                    butler.work(player, minute = 990)

                    assertEquals(job.perMinute * 10L, butler.collection(player).count())
                }
            }
        }

    @Test
    fun GameTestState.`processing shares xp and gathering does not`() =
        runInjectedGameTest(LeagueButler::class) { butler ->
            val flax = ButlersBellActionsRow.getRow("dbrow.butlers_bell_flax")
            butler.assign(player, LeagueButler.Job(flax, processed = false), minute = 0)
            butler.work(player, minute = 2)
            assertEquals(0, player.statMap.getFineXP("stat.crafting"))

            butler.assign(player, LeagueButler.Job(flax, processed = true), minute = 0)
            butler.work(player, minute = 2)
            assertEquals(5000, player.statMap.getFineXP("stat.crafting"))
        }

    @Test
    fun GameTestState.`banking moves everything once and keeps what does not fit`() =
        runInjectedGameTest(LeagueButler::class) { butler ->
            VarPlayerIntMapSetter.set(player, "varbit.bank_capacity", 1)
            val bank = player.invMap.getOrPut("inv.bank")
            val collection = butler.collection(player)
            collection[0] = InvObj("obj.logs", 20)
            collection[1] = InvObj("obj.oak_logs", 30)

            assertFalse(butler.bankAll(player))
            assertFalse(butler.bankAll(player))
            assertEquals(20L, bank.total("obj.logs"))
            assertEquals(0L, collection.total("obj.logs"))
            assertEquals(30L, collection.total("obj.oak_logs"))

            bank[0] = InvObj("obj.oak_logs", Int.MAX_VALUE)
            assertFalse(butler.bankAll(player))
            assertEquals(30L, collection.total("obj.oak_logs"))

            VarPlayerIntMapSetter.set(player, "varbit.bank_capacity", 800)
            bank[0] = InvObj("obj.oak_logs", 5)
            assertTrue(butler.bankAll(player))
            assertEquals(35L, bank.total("obj.oak_logs"))
            assertTrue(collection.isEmpty())
        }

    private fun Inventory.count(): Long = objs.filterNotNull().sumOf { it.count.toLong() }
}

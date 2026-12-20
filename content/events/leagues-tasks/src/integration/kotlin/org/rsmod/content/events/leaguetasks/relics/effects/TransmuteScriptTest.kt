package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.player.events.skilling.AlchemyPrepareEvent
import org.rsmod.api.player.events.skilling.AlchemyTransmutation
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.inv.InvObj

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
class TransmuteScriptTest {
    @Test
    fun GameTestState.`noted logs upgrade ten at a time into notes`() =
        runInjectedGameTest(RelicTestSupport::class, null, TransmuteScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BANK_TOGGLE, on = false)
            player.clearInv()
            player.inv[0] = InvObj(NOTED_LOGS, 25)

            val transmuted = List(4) { cast(NOTED_LOGS, high = true)!!.transmute() }

            assertEquals(listOf(10, 10, 5, 0), transmuted)
            assertEquals(0L, player.inv.total(NOTED_LOGS))
            assertEquals(25L, player.inv.total("obj.cert_oak_logs"))
        }

    @Test
    fun GameTestState.`noted products go to the bank when toggled on`() =
        runInjectedGameTest(RelicTestSupport::class, null, TransmuteScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            val bank = deps.bank(player)
            deps.setToggle(player, BANK_TOGGLE, on = true)
            player.clearInv()
            player.inv[0] = InvObj("obj.cert_oak_logs", 12)

            assertEquals(10, cast("obj.cert_oak_logs", high = false)!!.transmute())

            assertEquals(2L, player.inv.total("obj.cert_oak_logs"))
            assertEquals(10L, bank.total("obj.logs"))
        }

    @Test
    fun GameTestState.`a full inventory transmutes unnoted logs in place`() =
        runInjectedGameTest(RelicTestSupport::class, null, TransmuteScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.fillInv(InvObj("obj.logs"))

            val effect = cast("obj.logs", high = true)!!

            assertNull(effect.refusal())
            assertEquals(10, effect.transmute())
            assertEquals(18L, player.inv.total("obj.logs"))
            assertEquals(10L, player.inv.total("obj.oak_logs"))
        }

    @Test
    fun GameTestState.`a cast with no room for the product takes nothing`() =
        runInjectedGameTest(RelicTestSupport::class, null, TransmuteScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            deps.setToggle(player, BANK_TOGGLE, on = false)
            player.fillInv(InvObj("obj.coal"))
            player.inv[0] = InvObj(NOTED_LOGS, 20)
            player.inv[1] = InvObj("obj.cert_oak_logs", Int.MAX_VALUE - 5)

            val effect = cast(NOTED_LOGS, high = true)!!

            assertNotNull(effect.refusal())
            assertEquals(0, effect.transmute())
            assertEquals(20L, player.inv.total(NOTED_LOGS))
            assertEquals(Int.MAX_VALUE - 5L, player.inv.total("obj.cert_oak_logs"))
        }

    @Test
    fun GameTestState.`the ends of a ladder and unlisted items are refused or left to alchemy`() =
        runInjectedGameTest(RelicTestSupport::class, null, TransmuteScript::class) { deps ->
            deps.join(player)
            deps.pick(player, RELIC)
            player.clearInv()
            player.inv[0] = InvObj("obj.logs")

            assertNotNull(cast("obj.logs", high = false)!!.refusal())
            assertNull(cast("obj.abyssal_whip", high = true))
        }

    private fun GameTestScope.cast(item: String, high: Boolean): AlchemyTransmutation? {
        val type = checkNotNull(ServerCacheManager.getItem(item))
        val event = AlchemyPrepareEvent(player, type, slot = 0, high = high, coins = 1)
        eventBus.publish(event)
        return event.transmutation
    }

    private companion object {
        const val RELIC = "Transmute"
        const val BANK_TOGGLE = "dbrow.league_relic_transmutation_bank_toggle"
        const val NOTED_LOGS = "obj.cert_logs"
    }
}

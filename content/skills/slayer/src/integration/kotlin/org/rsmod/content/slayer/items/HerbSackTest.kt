package org.rsmod.content.slayer.items

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("ServerCacheManager")
class HerbSackTest {
    private val sack = HerbSack()

    private fun herb() = checkNotNull(sack.herb(GUAM.asRSCM()))

    private fun Player.held(): Int = inv.objs.count { it?.id == GUAM.asRSCM() }

    private fun Player.give(count: Int) {
        val type = checkNotNull(ServerCacheManager.getItem(GUAM))
        inv.fillNulls()
        repeat(count) { inv[it] = InvObj(type, 1) }
    }

    @Test
    fun GameTestState.`filling stops at the capacity and keeps the rest`() =
        runGameTest {
            player.give(8)
            sack.add(player, herb(), HerbSack.CAPACITY - 5)

            player.withProtectedAccess { fillHerbs(sack, "herb sack", HerbSack.CAPACITY) }

            assertEquals(HerbSack.CAPACITY, sack.count(player, herb()))
            assertEquals(3, player.held())
        }

    @Test
    fun GameTestState.`emptying into a nearly full inventory keeps the rest stored`() =
        runGameTest {
            player.give(player.inv.size - 2)
            sack.add(player, herb(), 10)

            player.withProtectedAccess { withdrawHerbs(sack, "herb sack") }

            assertEquals(player.inv.size, player.held())
            assertEquals(8, sack.count(player, herb()))
        }

    @Test
    fun GameTestState.`a pickup goes in whole or not at all`() =
        runGameTest {
            val store = HerbSackStore(sack, player, HerbSack.CAPACITY)
            sack.add(player, herb(), HerbSack.CAPACITY - 1)

            assertFalse(store.fits(GUAM, 2))
            assertTrue(store.fits(GUAM, 1))
            store.store(GUAM, 1)

            assertFalse(store.fits(GUAM, 1))
            assertEquals(HerbSack.CAPACITY, sack.count(player, herb()))
        }

    @Test
    fun GameTestState.`a small sack takes nothing more once a larger one filled it`() =
        runGameTest {
            player.give(1)
            sack.add(player, herb(), HerbSack.LARGE_CAPACITY)

            player.withProtectedAccess { fillHerbs(sack, "herb sack", HerbSack.CAPACITY) }

            assertEquals(HerbSack.LARGE_CAPACITY, sack.count(player, herb()))
            assertEquals(1, player.held())
        }

    private companion object {
        const val GUAM = "obj.unidentified_guam"
    }
}

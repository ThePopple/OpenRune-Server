package org.rsmod.content.areas.wilderness

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.areas.wilderness.locs.VolcanicForgeScript
import org.rsmod.content.areas.wilderness.locs.forgeWard
import org.rsmod.content.areas.wilderness.npcs.MadamSikaro
import org.rsmod.content.areas.wilderness.npcs.assembleVoidwaker
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class BossPartAssemblyTest {
    @Test
    fun GameTestState.`forging uses one of each shard and makes one ward`() =
        runGameTest(VolcanicForgeScript::class, MadamSikaro::class) {
            player.fillInv()
            SHARDS.forEachIndexed { slot, shard -> player.inv[slot] = obj(shard) }
            player.inv[3] = obj(SHARDS[0])
            player.withProtectedAccess { forgeWard(SHARDS, WARD) }
            advance(5)
            assertEquals(1, player.inv.count(WARD))
            assertEquals(1, player.inv.count(SHARDS[0]))
            assertEquals(0, player.inv.count(SHARDS[1]))
            assertEquals(0, player.inv.count(SHARDS[2]))
        }

    @Test
    fun GameTestState.`a shard lost while forging leaves the others untouched`() =
        runGameTest {
            player.clearInv()
            SHARDS.forEachIndexed { slot, shard -> player.inv[slot] = obj(shard) }
            player.withProtectedAccess { forgeWard(SHARDS, WARD) }
            player.inv[2] = null
            advance(5)
            assertEquals(0, player.inv.count(WARD))
            assertEquals(1, player.inv.count(SHARDS[0]))
            assertEquals(1, player.inv.count(SHARDS[1]))
        }

    @Test
    fun GameTestState.`the voidwaker costs all three parts and the fee once`() =
        runGameTest {
            player.fillInv()
            PARTS.forEachIndexed { slot, part -> player.inv[slot] = obj(part) }
            player.inv[3] = obj(COINS, FEE + 7)
            val results = mutableListOf<Boolean>()
            player.withProtectedAccess { repeat(2) { results += assembleVoidwaker() } }
            assertEquals(listOf(true, false), results)
            assertEquals(1, player.inv.count(VOIDWAKER))
            assertEquals(7, player.inv.count(COINS))
            assertTrue(PARTS.all { player.inv.count(it) == 0 })
        }

    @Test
    fun GameTestState.`a missing part or coin keeps everything`() =
        runGameTest {
            for (missing in 0..3) {
                player.clearInv()
                PARTS.forEachIndexed { slot, part -> player.inv[slot] = obj(part) }
                player.inv[3] = obj(COINS, if (missing == 3) FEE - 1 else FEE)
                if (missing < 3) player.inv[missing] = null
                val before = player.inv.objs.toList()
                var assembled = true
                player.withProtectedAccess { assembled = assembleVoidwaker() }
                assertFalse(assembled)
                assertEquals(before, player.inv.objs.toList())
            }
        }

    private fun obj(name: String, count: Int = 1) = InvObj(name, count)

    private companion object {
        const val WARD = "obj.malediction_ward"
        const val VOIDWAKER = "obj.voidwaker"
        const val COINS = "obj.coins"
        const val FEE = 500_000
        val SHARDS =
            listOf("obj.malediction_shard1", "obj.malediction_shard2", "obj.malediction_shard3")
        val PARTS =
            listOf("obj.wbr_voidwaker_blade", "obj.wbr_voidwaker_hilt", "obj.wbr_voidwaker_gem")
    }
}

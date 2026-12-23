package org.rsmod.content.skills.fishing

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.skills.fishing.scripts.Fishing
import org.rsmod.content.skills.fishing.scripts.SacredEelScript
import org.rsmod.game.inv.InvObj
import org.rsmod.map.CoordGrid

@Execution(ExecutionMode.SAME_THREAD)
class SacredEelScriptTest {
    @Test
    fun GameTestState.`scales rise by one every eight levels up to 104`() =
        runGameTest {
            val expected =
                mapOf(72 to 3..5, 79 to 3..5, 80 to 4..6, 95 to 5..7, 103 to 6..8, 104 to 7..9, 118 to 7..9)
            for ((level, range) in expected) {
                assertEquals(range, SacredEelScript.scaleRange(level))
            }
        }

    @Test
    fun GameTestState.`each eel is dissected once and pays for its scales`() =
        runInjectedGameTest(SacredEelScript::class, null, SacredEelScript::class) { script ->
            player.fillInv()
            player.xpRate = 1.0
            player.setCurrentLevel("stat.cooking", 72)
            player.inv[0] = InvObj(EEL)
            player.inv[1] = InvObj(EEL)
            val before = player.statMap.getFineXP("stat.cooking")
            val results = mutableListOf<Boolean>()
            repeat(3) {
                player.withProtectedAccess { with(script) { results += dissectEel() } }
            }
            assertEquals(listOf(true, true, false), results)
            assertEquals(0, player.inv.count(EEL))
            val scales = player.inv.count(SCALE)
            assertTrue(scales in 6..10)
            assertEquals(2000 + 30 * scales, player.statMap.getFineXP("stat.cooking") - before)
        }

    @Test
    fun GameTestState.`a full scale stack keeps the eel`() =
        runInjectedGameTest(SacredEelScript::class, null, SacredEelScript::class) { script ->
            player.clearInv()
            player.setCurrentLevel("stat.cooking", 99)
            player.inv[0] = InvObj(EEL)
            player.inv[1] = InvObj(SCALE, Int.MAX_VALUE)
            player.withProtectedAccess { with(script) { assertFalse(dissectEel()) } }
            assertEquals(1, player.inv.count(EEL))
            assertEquals(Int.MAX_VALUE, player.inv.count(SCALE))
        }

    @Test
    fun GameTestState.`the zul-andra spot gives a sacred eel for one bait`() =
        runGameTest(Fishing::class) {
            player.clearAllInvs()
            player.setBaseLevel("stat.fishing", 87)
            player.setCurrentLevel("stat.fishing", 87)
            player.inv[0] = InvObj("obj.fishing_rod")
            player.inv[1] = InvObj("obj.fishing_bait", 2)
            val target = CoordGrid(0, 50, 50, 0, 1)
            allocZoneCollision(player.coords)
            allocZoneCollision(target)
            val spot =
                spawnNpc(target, checkNotNull(ServerCacheManager.getNpc("npc.snakeboss_fishingspot")))
            random.next = 0
            random.then = 0
            random.then = 0
            player.opNpc1(spot)
            advanceUntil({ EEL in player.inv }, timeoutTicks = 200)
            assertEquals(1, player.inv.count(EEL))
            assertEquals(1, player.inv.count("obj.fishing_bait"))
        }

    private companion object {
        const val EEL = "obj.snakeboss_eel"
        const val SCALE = "obj.snakeboss_scale"
    }
}

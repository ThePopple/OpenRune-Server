package org.rsmod.content.raids.toa.integration

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.raids.toa.raid.loot.CursedPhalanxScript
import org.rsmod.content.raids.toa.raid.loot.attachCursedPhalanx
import org.rsmod.content.raids.toa.raid.loot.detachCursedPhalanx
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class CursedPhalanxTest {
    @Test
    fun GameTestState.`the phalanx goes on and comes off without loss`() =
        runGameTest(CursedPhalanxScript::class) {
            player.fillInv()
            player.inv[0] = obj(KIT)
            player.inv[1] = obj(FANG)
            val results = mutableListOf<Boolean>()
            player.withProtectedAccess {
                repeat(2) { results += attachCursedPhalanx() }
                repeat(2) { results += detachCursedPhalanx() }
            }
            assertEquals(listOf(true, false, true, false), results)
            assertEquals(1, player.inv.count(KIT))
            assertEquals(1, player.inv.count(FANG))
            assertEquals(0, player.inv.count(ORNAMENT_FANG))
        }

    @Test
    fun GameTestState.`a full pack keeps the ornamented fang whole`() =
        runGameTest {
            player.fillInv()
            player.inv[0] = obj(ORNAMENT_FANG)
            var detached = true
            player.withProtectedAccess { detached = detachCursedPhalanx() }
            assertFalse(detached)
            assertEquals(1, player.inv.count(ORNAMENT_FANG))
            assertEquals(0, player.inv.count(FANG))
        }

    private fun obj(name: String, count: Int = 1) = InvObj(name, count)

    private companion object {
        const val KIT = "obj.osmumtens_fang_ornament_kit"
        const val FANG = "obj.osmumtens_fang"
        const val ORNAMENT_FANG = "obj.osmumtens_fang_ornament"
    }
}

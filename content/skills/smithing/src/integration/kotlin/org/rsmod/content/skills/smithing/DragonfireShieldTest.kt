package org.rsmod.content.skills.smithing

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class DragonfireShieldTest {
    @Test
    fun GameTestState.`forging takes one visage and one shield for one dragonfire shield`() =
        runGameTest(DragonfireShieldScript::class) {
            player.fillInv()
            player.inv[0] = obj(VISAGE)
            player.inv[1] = obj(BASE)
            player.inv[2] = obj(VISAGE)
            val results = mutableListOf<Boolean>()
            player.withProtectedAccess {
                repeat(2) { results += forgeDragonfireShield(VISAGE, SHIELD) }
            }
            assertEquals(listOf(true, false), results)
            assertEquals(1, player.inv.count(VISAGE))
            assertEquals(0, player.inv.count(BASE))
            assertEquals(1, player.inv.count(SHIELD))
        }

    private fun obj(name: String, count: Int = 1) = InvObj(name, count)

    private companion object {
        const val VISAGE = "obj.dragonfire_visage"
        const val BASE = "obj.antidragonbreathshield"
        const val SHIELD = "obj.dragonfire_shield_uncharged"
    }
}

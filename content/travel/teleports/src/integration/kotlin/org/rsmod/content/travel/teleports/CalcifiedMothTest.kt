package org.rsmod.content.travel.teleports

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.player.events.interact.HeldObjEvents
import org.rsmod.game.inv.InvObj
import org.rsmod.map.CoordGrid

@Execution(ExecutionMode.SAME_THREAD)
class CalcifiedMothTest {
    @Test
    fun GameTestState.`crushing spends one moth and lands in cam torum`() =
        runGameTest(TeleportItemScript::class) {
            val start = CoordGrid(3222, 3218)
            allocZoneCollision(start)
            allocZoneCollision(CAM_TORUM)
            player.placeAt(start)
            player.clearInv()
            val moths = InvObj(MOTH, 5)
            player.inv[3] = moths
            val type = checkNotNull(ServerCacheManager.getItem(moths.id))
            repeat(2) {
                player.withProtectedAccess {
                    eventBus.publish(this, HeldObjEvents.Op1(3, moths, type, player.inv))
                }
            }
            advance(5)
            assertEquals(CAM_TORUM, player.coords)
            assertEquals(4, player.inv.count(MOTH))
        }

    private companion object {
        const val MOTH = "obj.varlamore_mining_teleport"
        val CAM_TORUM = CoordGrid(1439, 9550, 1)
    }
}

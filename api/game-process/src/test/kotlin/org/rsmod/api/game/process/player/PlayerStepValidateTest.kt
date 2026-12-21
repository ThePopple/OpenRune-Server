package org.rsmod.api.game.process.player

import dev.openrune.ServerCacheManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.player.events.PlayerStepValidateEvent
import org.rsmod.api.player.vars.varMoveSpeed
import org.rsmod.api.route.RouteFactory
import org.rsmod.api.route.StepFactory
import org.rsmod.events.EventBus
import org.rsmod.game.entity.Player
import org.rsmod.game.movement.MoveSpeed
import org.rsmod.map.CoordGrid
import org.rsmod.routefinder.collision.CollisionFlagMap

@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("ServerCacheManager")
class PlayerStepValidateTest {
    @Test
    fun `a refused step stops the player at the border and drops the route`() {
        for (speed in listOf(MoveSpeed.Walk, MoveSpeed.Run)) {
            val f = Fixture(start = CoordGrid(BORDER_X - 3, 3200), speed = speed)
            f.refuseCrossing()
            f.route(listOf(CoordGrid(BORDER_X - 3, 3201), CoordGrid(BORDER_X + 4, 3201)))

            val refusedCycles = (1..8).count { f.tick() }

            assertEquals(CoordGrid(BORDER_X - 1, 3201), f.player.coords)
            assertEquals(1, refusedCycles)
            assertEquals(1, f.refusals)
            assertTrue(f.player.routeDestination.isEmpty())
            assertNull(f.player.tempMoveSpeed)
        }
    }

    @Test
    fun `running halts after the first step when only the second is refused`() {
        val f = Fixture(start = CoordGrid(BORDER_X - 2, 3200), speed = MoveSpeed.Run)
        f.refuseCrossing()
        f.route(listOf(CoordGrid(BORDER_X + 4, 3200)))

        assertTrue(f.tick())

        assertEquals(CoordGrid(BORDER_X - 1, 3200), f.player.coords)
        assertEquals(1, f.player.pendingStepCount)
    }

    @Test
    fun `a player already past the border can move around and leave`() {
        val f = Fixture(start = CoordGrid(BORDER_X + 2, 3200), speed = MoveSpeed.Run)
        f.refuseCrossing()
        f.route(listOf(CoordGrid(BORDER_X + 4, 3200), CoordGrid(BORDER_X - 4, 3200)))

        repeat(6) { assertFalse(f.tick()) }

        assertEquals(CoordGrid(BORDER_X - 4, 3200), f.player.coords)
        assertEquals(0, f.refusals)
    }

    @Test
    fun `movement is unaffected when nothing listens`() {
        val f = Fixture(start = CoordGrid(BORDER_X - 2, 3200), speed = MoveSpeed.Run)
        f.route(listOf(CoordGrid(BORDER_X + 2, 3200)))

        repeat(2) { assertFalse(f.tick()) }

        assertEquals(CoordGrid(BORDER_X + 2, 3200), f.player.coords)
    }

    private class Fixture(start: CoordGrid, speed: MoveSpeed) {
        var refusals = 0
        val player =
            Player().apply {
                coords = start
                currentMapClock = 0
                processedMapClock = 0
                varMoveSpeed = speed
                moveSpeed = speed
            }
        private val collision = CollisionFlagMap()
        private val events = EventBus()
        private val movement =
            PlayerMovementProcessor(
                collision,
                RouteFactory(collision),
                StepFactory(collision),
                events,
            )

        init {
            for (x in BORDER_X - 16..BORDER_X + 16 step 8) {
                for (z in 3192..3208 step 8) {
                    collision.allocateIfAbsent(x, z, 0)
                }
            }
        }

        fun refuseCrossing() {
            events.subscribeUnbound(PlayerStepValidateEvent::class.java) {
                if (from.x < BORDER_X && dest.x >= BORDER_X) {
                    refusal = "Locked."
                    refusals++
                }
            }
        }

        fun route(waypoints: List<CoordGrid>) {
            player.routeDestination.addAll(waypoints)
        }

        fun tick(): Boolean {
            player.previousCoords = player.coords
            player.currentMapClock++
            player.processedMapClock++
            return movement.process(player)
        }
    }

    companion object {
        private const val BORDER_X = 3203

        @JvmStatic
        @BeforeAll
        fun cache() {
            ServerCacheManager.init(240).close()
        }
    }
}

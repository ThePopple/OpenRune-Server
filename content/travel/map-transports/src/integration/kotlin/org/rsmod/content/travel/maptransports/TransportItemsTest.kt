package org.rsmod.content.travel.maptransports

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.inv.InvObj
import org.rsmod.map.CoordGrid

@Execution(ExecutionMode.SAME_THREAD)
class TransportItemsTest {
    @Test
    fun GameTestState.`the grove takes 100 sticks on the way in only`() =
        runInjectedGameTest(MapTransportTable::class) { table ->
            player.inv[0] = InvObj(STICKS, 99)
            use(table, "loc.tbwcu_bamboo_door_l", GROVE_OUTSIDE)
            assertEquals(GROVE_OUTSIDE, player.coords)
            assertEquals(99, player.inv.count(STICKS))

            player.inv[0] = InvObj(STICKS, 150)
            use(table, "loc.tbwcu_bamboo_door_l", GROVE_OUTSIDE)
            assertEquals(GROVE_INSIDE, player.coords)
            assertEquals(50, player.inv.count(STICKS))

            use(table, "loc.tbwcu_bamboo_door_l", GROVE_INSIDE)
            assertEquals(GROVE_OUTSIDE, player.coords)
            assertEquals(50, player.inv.count(STICKS))
        }

    @Test
    fun GameTestState.`the dungeon gate needs the dusty key and keeps it`() =
        runInjectedGameTest(MapTransportTable::class) { table ->
            use(table, "loc.deepdungeondoor", GATE_OUTSIDE)
            assertEquals(GATE_OUTSIDE, player.coords)

            player.inv[0] = InvObj(KEY)
            use(table, "loc.deepdungeondoor", GATE_OUTSIDE)
            assertEquals(GATE_INSIDE, player.coords)
            assertEquals(1, player.inv.count(KEY))

            player.inv[0] = null
            use(table, "loc.deepdungeondoor", GATE_INSIDE)
            assertEquals(GATE_OUTSIDE, player.coords)
        }

    private fun GameTestScope.use(table: MapTransportTable, loc: String, from: CoordGrid) {
        player.teleport(from)
        advance(ticks = 1)
        player.withProtectedAccess { with(table) { travel(table.rows.filter { it.loc == loc }) } }
        advance(ticks = 2)
    }

    private companion object {
        const val STICKS = "obj.village_trade_sticks"
        const val KEY = "obj.dusty_key"
        val GROVE_OUTSIDE = CoordGrid(2816, 3083, 0)
        val GROVE_INSIDE = CoordGrid(2817, 3083, 0)
        val GATE_OUTSIDE = CoordGrid(2924, 9803, 0)
        val GATE_INSIDE = CoordGrid(2923, 9803, 0)
    }
}

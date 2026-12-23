package org.rsmod.api.death

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

class PlayerRespawnPointTest {
    @Test
    fun `a fallback hook never pre-empts another hook`() {
        val fallback = hook(CoordGrid(1, 1, 0), fallback = true)
        val instance = hook(CoordGrid(2, 2, 0), fallback = false)
        val point = PlayerRespawnPoint(linkedSetOf(fallback, instance))

        assertEquals(CoordGrid(2, 2, 0), point.coords(Player()))
        assertEquals(CoordGrid(1, 1, 0), PlayerRespawnPoint(setOf(fallback)).coords(Player()))
    }

    private fun hook(coords: CoordGrid, fallback: Boolean): PlayerRespawnHook =
        object : PlayerRespawnHook {
            override val isFallback: Boolean = fallback

            override fun respawnCoords(player: Player): CoordGrid = coords
        }
}

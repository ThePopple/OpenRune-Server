package org.rsmod.content.events.leaguetasks.regions

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.server.config.GameplayConfig
import org.rsmod.api.server.config.LeaguesYaml
import org.rsmod.api.server.config.ServerConfig
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.area.AreaIndex
import org.rsmod.map.CoordGrid

class LeagueRegionsTest {
    @Test
    fun GameTestState.`opening all regions ignores selections without changing them`() =
        runInjectedGameTest(Deps::class) { deps ->
            val karamja = "area.league_region_karamja".asRSCM(RSCMType.AREA).toShort()
            deps.index.registerAll(KARAMJA_TILE, listOf(karamja).iterator())
            VarPlayerIntMapSetter.set(player, "varbit.league_area_selection_0", VARLAMORE)
            VarPlayerIntMapSetter.set(player, "varbit.league_total_tasks_completed", 2000)
            val normal = deps.regions(allUnlocked = false)
            val open = deps.regions(allUnlocked = true)

            assertTrue(normal.isUnlocked(player, VARLAMORE))
            assertFalse(normal.isUnlocked(player, KARAMJA))
            assertEquals(KARAMJA, normal.lockedRegion(player, KARAMJA_TILE)?.regionId)
            assertEquals(1, normal.pendingSlot(player))

            assertTrue(open.isUnlocked(player, KARAMJA))
            assertNull(open.lockedRegion(player, KARAMJA_TILE))
            assertNull(open.pendingSlot(player))
            assertEquals(VARLAMORE, player.vars["varbit.league_area_selection_0"])
            assertEquals(0, player.vars["varbit.league_area_selection_1"])
        }

    private fun Deps.regions(allUnlocked: Boolean): LeagueRegions {
        val config =
            ServerConfig(
                name = "test",
                gamePort = 0,
                revision = 240,
                environment = "TEST",
                world = 1,
                gameplay = GameplayConfig(leagues = LeaguesYaml(allRegionsUnlocked = allUnlocked)),
            )
        return LeagueRegions(areas, config)
    }

    class Deps
    @Inject
    constructor(val index: AreaIndex, val areas: AreaChecker)

    private companion object {
        const val KARAMJA = 2
        const val VARLAMORE = 21
        val KARAMJA_TILE = CoordGrid(2800, 3000, 0)
    }
}

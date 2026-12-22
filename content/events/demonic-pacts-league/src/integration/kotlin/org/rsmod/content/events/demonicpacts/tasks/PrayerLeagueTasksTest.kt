package org.rsmod.content.events.demonicpacts.tasks

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.events.leaguetasks.LeagueTaskDefinitions
import org.rsmod.game.area.AreaIndex
import org.rsmod.game.world.WorldType
import org.rsmod.map.CoordGrid

class PrayerLeagueTasksTest {
    @Test
    fun GameTestState.`only exactly 14 points at a Hosidius altar count`() =
        runInjectedGameTest(
            Deps::class,
            null,
            PrayerLeagueTasks::class,
            MiscLeagueTasks::class,
            CombatLeagueTasks::class,
        ) { deps ->
            player.worldType = WorldType.DEMONIC_PACTS_LEAGUE
            val type = deps.definitions.typeOf(WorldType.DEMONIC_PACTS_LEAGUE)
            VarPlayerIntMapSetter.set(player, "varbit.league_type", type)
            val area = "area.league_hosidius".asRSCM(RSCMType.AREA).toShort()
            deps.areas.registerAll(ALTAR, listOf(area).iterator())

            fun completedAfter(points: Int): Int {
                eventBus.publish(
                    PlayerActivityEvent(player, PlayerActivity.AltarRecharge, points)
                )
                return player.vars["varbit.league_total_tasks_completed"]
            }

            assertEquals(0, completedAfter(14))
            player.coords = ALTAR
            assertEquals(0, completedAfter(15))
            assertEquals(1, completedAfter(14))
        }

    class Deps
    @Inject
    constructor(val definitions: LeagueTaskDefinitions, val areas: AreaIndex)

    private companion object {
        val ALTAR = CoordGrid(1733, 3571, 0)
    }
}

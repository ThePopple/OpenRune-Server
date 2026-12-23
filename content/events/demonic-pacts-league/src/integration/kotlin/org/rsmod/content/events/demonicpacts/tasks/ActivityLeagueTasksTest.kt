package org.rsmod.content.events.demonicpacts.tasks

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.PlayerTravelEvent
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.LeagueTaskDefinitions
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.content.events.leaguetasks.triggers.ActivityTriggers
import org.rsmod.content.events.leaguetasks.triggers.TravelTriggers
import org.rsmod.game.world.WorldType

class ActivityLeagueTasksTest {
    @Test
    fun GameTestState.`counted activities complete on exactly their target`() =
        runInjectedGameTest(
            Dependencies::class,
            null,
            ActivityTriggers::class,
            TravelTriggers::class,
        ) { deps ->
            player.worldType = WorldType.DEMONIC_PACTS_LEAGUE
            val type = deps.definitions.typeOf(WorldType.DEMONIC_PACTS_LEAGUE)
            VarPlayerIntMapSetter.set(player, "varbit.league_type", type)

            for ((task, activity, target) in TASKS) {
                val counted = if (task == EELS_250) 50 else 0
                if (target > 1) {
                    publish(activity, target - 1 - counted)
                    assertFalse(done(deps, task))
                }
                publish(activity, 1)
                assertTrue(done(deps, task))
            }

            assertFalse(done(deps, MOTH))
            val camTorum = "dbrow.teleport_dest_cam_torum_0".asRSCM(RSCMType.DBROW)
            eventBus.publish(PlayerTravelEvent(player, destination = camTorum))
            assertTrue(done(deps, MOTH))
        }

    private fun GameTestScope.publish(activity: PlayerActivity, amount: Int) {
        eventBus.publish(PlayerActivityEvent(player, activity, amount))
    }

    private fun GameTestScope.done(deps: Dependencies, task: String): Boolean {
        val league = checkNotNull(deps.tasks.leagueOf(player))
        val index = checkNotNull(league.indexOf(task.asRSCM(RSCMType.DBROW)))
        return deps.tasks.isComplete(player, index)
    }

    class Dependencies
    @Inject
    constructor(val tasks: LeagueTasks, val definitions: LeagueTaskDefinitions)

    private companion object {
        const val EELS_250 = "dbrow.league_task_dissect_250_sacred_eels"
        const val MOTH = "dbrow.league_task_teleport_to_cam_torum_using_a_calcified_moth"
        val TASKS =
            listOf(
                Triple("dbrow.league_task_dissect_50_sacred_eels", PlayerActivity.DissectSacredEel, 50),
                Triple(EELS_250, PlayerActivity.DissectSacredEel, 250),
                Triple(
                    "dbrow.league_task_break_down_10_calcified_deposits",
                    PlayerActivity.CrushCalcifiedDeposit,
                    10,
                ),
                Triple(
                    "dbrow.league_task_turn_in_100_mole_claws_to_wyson_the_gardener",
                    PlayerActivity.TradeMoleClaws,
                    100,
                ),
                Triple("dbrow.league_task_sell_20_iron_sheets", PlayerActivity.SellIronSheets, 20),
                Triple(
                    "dbrow.league_task_sell_some_silk_to_a_silk_trader",
                    PlayerActivity.SellSilk,
                    1,
                ),
                Triple(
                    "dbrow.league_task_obtain_jacks_legendary_rod",
                    PlayerActivity.BuyJacksFishingRod,
                    1,
                ),
            )
    }
}

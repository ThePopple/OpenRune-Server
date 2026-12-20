package org.rsmod.content.events.demonicpacts.tasks

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.util.Wearpos
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.events.leaguetasks.LeagueTaskDefinitions
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj
import org.rsmod.game.world.WorldType
import org.rsmod.map.CoordGrid

class RevenantCavesTeamCapeTest {
    @Test
    fun GameTestState.`entering the revenant caves wearing a team cape completes the task`() =
        runInjectedGameTest(Dependencies::class, null, EquipLeagueTasks::class) { deps ->
            player.joinDemonicPacts(deps)
            player.telejump(EDGEVILLE)
            advance()
            player.worn[Wearpos.Back.slot] = InvObj("obj.wilderness_cape_1")
            assertFalse(deps.teamCapeDone(player))

            player.telejump(CAVES_ENTRANCE)
            advanceUntil({ deps.teamCapeDone(player) }, timeoutTicks = 3) {
                "Team cape task not completed on entering the Revenant Caves."
            }
        }

    @Test
    fun GameTestState.`entering the revenant caves without a team cape leaves the task open`() =
        runInjectedGameTest(Dependencies::class, null, EquipLeagueTasks::class) { deps ->
            player.joinDemonicPacts(deps)
            player.telejump(EDGEVILLE)
            advance()

            player.telejump(CAVES_ENTRANCE)
            advance(3)
            assertFalse(deps.teamCapeDone(player))
        }

    private fun Player.joinDemonicPacts(deps: Dependencies) {
        worldType = WorldType.DEMONIC_PACTS_LEAGUE
        val type = deps.definitions.typeOf(WorldType.DEMONIC_PACTS_LEAGUE)
        VarPlayerIntMapSetter.set(this, "varbit.league_type", type)
    }

    class Dependencies
    @Inject
    constructor(val tasks: LeagueTasks, val definitions: LeagueTaskDefinitions) {
        fun teamCapeDone(player: Player): Boolean {
            val league = checkNotNull(tasks.leagueOf(player))
            val index = checkNotNull(league.indexOf(TEAM_CAPE_TASK))
            return tasks.isComplete(player, index)
        }
    }

    private companion object {
        val TEAM_CAPE_TASK = "dbrow.league_task_equip_a_team_cape".asRSCM(RSCMType.DBROW)
        val EDGEVILLE = CoordGrid(3094, 3491, 0)
        val CAVES_ENTRANCE = CoordGrid(3197, 10056, 0)
    }
}

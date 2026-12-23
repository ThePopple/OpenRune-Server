package org.rsmod.content.events.demonicpacts.tasks

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.rsmod.api.player.events.LootSource
import org.rsmod.api.player.events.PlayerLootEvents
import org.rsmod.api.player.events.ReceivedLoot
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.LeagueTaskDefinitions
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.world.WorldType

class RevenantLeagueTasksTest {
    @Test
    fun GameTestState.`only revenants dropping all three weapons complete the task`() =
        runInjectedGameTest(Dependencies::class, null, RevenantLeagueTasks::class) { deps ->
            player.worldType = WorldType.DEMONIC_PACTS_LEAGUE
            val type = deps.definitions.typeOf(WorldType.DEMONIC_PACTS_LEAGUE)
            VarPlayerIntMapSetter.set(player, "varbit.league_type", type)

            for (weapon in WEAPONS) loot("npc.man", weapon)
            assertFalse(done(deps))

            loot("npc.wild_cave_imp", WEAPONS[0])
            loot("npc.wild_cave_dragon", WEAPONS[1])
            loot("npc.wild_cave_dragon", WEAPONS[1])
            assertFalse(done(deps))
            loot("npc.wild_cave_ork", WEAPONS[2])
            assertTrue(done(deps))
        }

    private fun GameTestScope.loot(npc: String, weapon: String) {
        val source = spawnNpc(player.coords, checkNotNull(ServerCacheManager.getNpc(npc)))
        val items = listOf(ReceivedLoot(weapon, 1, null))
        eventBus.publish(PlayerLootEvents.Received(player, LootSource.Npc(source), items))
    }

    private fun GameTestScope.done(deps: Dependencies): Boolean {
        val league = checkNotNull(deps.tasks.leagueOf(player))
        val index = checkNotNull(league.indexOf(TASK))
        return deps.tasks.isComplete(player, index)
    }

    class Dependencies
    @Inject
    constructor(val tasks: LeagueTasks, val definitions: LeagueTaskDefinitions)

    private companion object {
        val TASK = "dbrow.league_task_obtain_every_revenant_weapon".asRSCM(RSCMType.DBROW)
        val WEAPONS =
            listOf(
                "obj.wild_cave_bow_uncharged",
                "obj.wild_cave_chainmace_uncharged",
                "obj.wild_cave_sceptre_uncharged",
            )
    }
}

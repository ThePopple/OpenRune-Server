package org.rsmod.content.events.leaguetasks.regions

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.rsmod.api.droptable.ClueStepRollEvent
import org.rsmod.api.droptable.ClueTier
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.other.treasuretrails.ClueStep
import org.rsmod.content.other.treasuretrails.ClueSteps
import org.rsmod.game.area.AreaIndex

class LeagueClueStepsScriptTest {
    @Test
    fun GameTestState.`a step in a locked region becomes a reachable one`() =
        runInjectedGameTest(Deps::class, null, LeagueClueStepsScript::class) { deps ->
            val steps =
                ClueSteps.all(EASY)
                    .filter { ClueSteps.target(player, it)?.places().orEmpty().size == 1 }
                    .distinctBy { ClueSteps.target(player, it)?.places() }
                    .take(2)
            val (locked, open) = steps.map { it.rowId }
            deps.areas.registerAll(steps[0].place(this), area("area.league_region_karamja"))
            deps.areas.registerAll(steps[1].place(this), area("area.league_region_varlamore"))
            VarPlayerIntMapSetter.set(player, "varbit.league_area_selection_0", VARLAMORE)

            fun roll(candidates: List<Int>, chosen: Int): Int {
                val event = ClueStepRollEvent(player, ClueTier.Easy, candidates, chosen)
                eventBus.publish(event)
                return event.rowId
            }

            assertEquals(open, roll(listOf(locked, open), chosen = locked))
            assertEquals(open, roll(listOf(locked, open), chosen = open))
            assertEquals(locked, roll(listOf(locked), chosen = locked))
        }

    private fun ClueStep.place(scope: GameTestScope) = checkNotNull(ClueSteps.target(scope.player, this)).places().single()

    private fun area(name: String) =
        listOf(name.asRSCM(RSCMType.AREA).toShort()).iterator()

    class Deps @Inject constructor(val areas: AreaIndex)

    private companion object {
        const val EASY = 1
        const val VARLAMORE = 21
    }
}

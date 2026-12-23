package org.rsmod.content.events.leaguetasks.regions

import jakarta.inject.Inject
import org.rsmod.api.droptable.ClueStepRollEvent
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.content.other.treasuretrails.ClueSteps
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Swaps a clue step in a locked region for one the player can reach, if the tier has any. */
class LeagueClueStepsScript
@Inject
constructor(private val regions: LeagueRegions, private val random: GameRandom) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<ClueStepRollEvent> {
            if (!reachable(player, rowId)) {
                rowId = random.pickOrNull(candidates.filter { reachable(player, it) }) ?: rowId
            }
        }
    }

    private fun reachable(player: Player, step: Int): Boolean {
        val target = ClueSteps.target(player, step) ?: return true
        return target.places().all { regions.lockedRegion(player, it) == null }
    }
}

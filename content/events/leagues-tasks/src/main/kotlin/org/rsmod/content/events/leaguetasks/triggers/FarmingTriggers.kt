package org.rsmod.content.events.leaguetasks.triggers

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.LeagueTaskProgress
import org.rsmod.content.events.leaguetasks.LeagueTaskTrigger
import org.rsmod.content.skills.farming.FarmingCheckHealthEvent
import org.rsmod.content.skills.farming.FarmingHarvestEvent
import org.rsmod.content.skills.farming.FarmingPlantEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class FarmingTriggers @Inject constructor(private val progress: LeagueTaskProgress) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val plant = progress.perLeague { it.rowsByObj(LeagueTaskTrigger.FarmingPlant) }
    private val check = progress.perLeague { it.rowsByObj(LeagueTaskTrigger.FarmingCheck) }
    private val harvest = progress.perLeague { it.rowsByObj(LeagueTaskTrigger.FarmingHarvest) }

    override fun ScriptContext.startup() {
        onEvent<FarmingPlantEvent> {
            val rows = plant[player]?.get(crop.seed.asRSCM(RSCMType.OBJ)) ?: return@onEvent
            progress.record(player, rows)
        }
        onEvent<FarmingCheckHealthEvent> {
            val rows = check[player]?.get(crop.seed.asRSCM(RSCMType.OBJ)) ?: return@onEvent
            progress.record(player, rows)
        }
        onEvent<FarmingHarvestEvent> {
            val rows = harvest[player]?.get(obj.asRSCM(RSCMType.OBJ)) ?: return@onEvent
            progress.record(player, rows, count)
        }
    }
}

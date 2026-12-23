package org.rsmod.content.events.leaguetasks.triggers

import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerTravelEvent
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.LeagueTaskProgress
import org.rsmod.content.events.leaguetasks.LeagueTaskTrigger
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class TravelTriggers @Inject constructor(private val progress: LeagueTaskProgress) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val rows = progress.perLeague { it.rows(LeagueTaskTrigger.Travel) }

    override fun ScriptContext.startup() {
        onEvent<PlayerTravelEvent> {
            val met =
                rows[player].orEmpty().filter {
                    it.origins.accepts(origin) &&
                        it.destinations.accepts(destination) &&
                        it.locs.accepts(loc)
                }
            progress.record(player, met)
        }
    }

    private fun List<Int>.accepts(id: Int?): Boolean = isEmpty() || id in this
}

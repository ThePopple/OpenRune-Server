package org.rsmod.content.events.leaguetasks.triggers

import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.LeagueTaskProgress
import org.rsmod.content.events.leaguetasks.LeagueTaskTrigger
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class ActivityTriggers @Inject constructor(private val progress: LeagueTaskProgress) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val rowsByActivity =
        progress.perLeague { index ->
            index.rowsBy(LeagueTaskTrigger.Activity) { listOfNotNull(it.activity) }
        }

    override fun ScriptContext.startup() {
        onEvent<PlayerActivityEvent> {
            val rows = rowsByActivity[player]?.get(activity) ?: return@onEvent
            val met =
                rows.filter { amount >= it.value && (it.objs.isEmpty() || obj?.id in it.objs) }
            progress.record(player, met, amount)
        }
    }
}

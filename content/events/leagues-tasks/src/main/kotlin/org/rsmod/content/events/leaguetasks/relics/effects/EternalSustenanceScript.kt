package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerConsumeEvents
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class EternalSustenanceScript @Inject constructor(private val relics: LeagueRelics) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<PlayerConsumeEvents.Prepare> {
            if (!potion && relics.has(player, RELIC)) {
                consumed = false
            }
        }
    }

    private companion object {
        const val RELIC = "Eternal Sustenance"
    }
}

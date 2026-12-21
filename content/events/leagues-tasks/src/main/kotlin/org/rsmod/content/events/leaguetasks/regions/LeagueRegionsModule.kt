package org.rsmod.content.events.leaguetasks.regions

import org.rsmod.api.death.PlayerRespawnHook
import org.rsmod.plugin.module.PluginModule

class LeagueRegionsModule : PluginModule() {
    override fun bind() {
        addSetBinding<PlayerRespawnHook>(LeagueRespawnHook::class.java)
    }
}

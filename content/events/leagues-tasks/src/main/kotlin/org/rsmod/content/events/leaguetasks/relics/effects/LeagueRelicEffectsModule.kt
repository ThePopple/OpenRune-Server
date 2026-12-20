package org.rsmod.content.events.leaguetasks.relics.effects

import org.rsmod.api.player.stat.PermanentStatBoost
import org.rsmod.plugin.module.PluginModule

class LeagueRelicEffectsModule : PluginModule() {
    override fun bind() {
        addSetBinding<PermanentStatBoost>(AbundanceBoost::class.java)
    }
}

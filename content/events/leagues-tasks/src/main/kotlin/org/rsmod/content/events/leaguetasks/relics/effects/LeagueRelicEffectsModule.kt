package org.rsmod.content.events.leaguetasks.relics.effects

import org.rsmod.api.death.NpcDeathDropHook
import org.rsmod.api.death.NpcDeathKillHook
import org.rsmod.api.player.stat.PermanentStatBoost
import org.rsmod.plugin.module.PluginModule

class LeagueRelicEffectsModule : PluginModule() {
    override fun bind() {
        addSetBinding<NpcDeathKillHook>(CullingSpreeKillHook::class.java)
        addSetBinding<NpcDeathDropHook>(SoulShardDropHook::class.java)
        addSetBinding<PermanentStatBoost>(AbundanceBoost::class.java)
    }
}

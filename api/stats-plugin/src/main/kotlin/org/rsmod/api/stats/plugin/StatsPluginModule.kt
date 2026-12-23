package org.rsmod.api.stats.plugin

import org.rsmod.api.player.stat.PermanentStatBoost
import org.rsmod.plugin.module.PluginModule

public class StatsPluginModule : PluginModule() {
    override fun bind() {
        newSetBinding<PermanentStatBoost>()
    }
}

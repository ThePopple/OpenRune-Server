package org.rsmod.content.events.leaguetasks

import jakarta.inject.Inject
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onPlayerInit
import org.rsmod.game.entity.Player
import org.rsmod.game.stat.PlayerSkillXPTable
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class LeagueWorldScript @Inject constructor() : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onPlayerInit {
            VarPlayerIntMapSetter.set(player, "varp.map_flags_cached", LEAGUE_WORLD_FLAGS)
            player.startAt("stat.herblore", HERBLORE_LEVEL)
            player.startAt("stat.runecrafting", RUNECRAFT_LEVEL)
        }
    }

    private fun Player.startAt(stat: String, level: Int) {
        if (statBase(stat) >= level) {
            return
        }
        statMap.setXP(stat, PlayerSkillXPTable.getXPFromLevel(level))
        statMap.setBaseLevel(stat, level.toByte())
        statMap.setCurrentLevel(stat, level.toByte())
    }

    private companion object {
        const val LEAGUE_WORLD_FLAGS = 0x40000001
        const val HERBLORE_LEVEL = 3
        const val RUNECRAFT_LEVEL = 5
    }
}

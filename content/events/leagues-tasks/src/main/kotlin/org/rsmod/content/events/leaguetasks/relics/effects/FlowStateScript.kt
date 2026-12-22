package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.script.onPlayerSkillAttempt
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: minigame actions, see docs/leagues/demonic-pacts/league-relics.md
class FlowStateScript @Inject constructor(private val relics: LeagueRelics) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onPlayerSkillAttempt {
            if (cycles > FLOW_CYCLES && stat in SKILLS && relics.has(player, RELIC)) {
                cycles = FLOW_CYCLES
            }
        }
    }

    private companion object {
        const val RELIC = "Flow State"
        const val FLOW_CYCLES = 2

        val SKILLS =
            setOf(
                "stat.mining",
                "stat.woodcutting",
                "stat.fishing",
                "stat.cooking",
                "stat.firemaking",
                "stat.prayer",
                "stat.fletching",
                "stat.smithing",
                "stat.crafting",
                "stat.farming",
                "stat.magic",
            )
    }
}

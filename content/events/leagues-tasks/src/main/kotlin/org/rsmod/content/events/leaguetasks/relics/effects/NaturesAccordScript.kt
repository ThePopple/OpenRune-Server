package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.skills.farming.FarmingPerksEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: Tree Gnome Village completion, see docs/leagues/demonic-pacts/league-relics.md
class NaturesAccordScript @Inject constructor(private val relics: LeagueRelics) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<FarmingPerksEvent> {
            if (relics.has(player, RELIC)) {
                requiresLevel = false
                yield = YIELD
                noted = true
                immortal = true
                seedSavePercent = SEED_SAVE_PERCENT
            }
        }
    }

    private companion object {
        const val RELIC = "Nature's Accord"
        const val YIELD = 10
        const val SEED_SAVE_PERCENT = 20
    }
}

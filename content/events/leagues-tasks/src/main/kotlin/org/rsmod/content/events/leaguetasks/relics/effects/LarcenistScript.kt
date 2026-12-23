package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerSkillAttempt
import org.rsmod.api.script.onPlayerSkillRollModify
import org.rsmod.api.table.thieving.ThievingStallRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.skills.thieving.ThievingPerksEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: clue loot and house valuables, see docs/leagues/demonic-pacts/league-relics.md
class LarcenistScript @Inject constructor(private val relics: LeagueRelics) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val magicStall: Int by lazy {
        ThievingStallRow.getRow("dbrow.thieving_stall_ape_atoll_magic").rowId
    }
    private val scimitarStall: Int by lazy {
        ThievingStallRow.getRow("dbrow.thieving_stall_ape_atoll_scimitar").rowId
    }

    override fun ScriptContext.startup() {
        onEvent<ThievingPerksEvent> { apply() }
        onPlayerSkillRollModify {
            if (stat == THIEVING && relics.has(player, RELIC)) {
                success = true
            }
        }
        onPlayerSkillAttempt {
            if (stat == THIEVING && relics.has(player, RELIC)) {
                canBeCaught = false
            }
        }
        onEvent<SkillingProductPrepareEvent> {
            if (
                product.source is SkillingProductSource.StallThieving &&
                    relics.has(product.player, RELIC)
            ) {
                product.depletes = false
            }
        }
    }

    private fun ThievingPerksEvent.apply() {
        val row = stall?.rowId
        if (row == scimitarStall || !relics.has(player, RELIC)) {
            return
        }
        lootMultiplier = if (row == magicStall) 1 else LOOT_MULTIPLIER
        noted = true
        repeats = true
        pouchLimitMultiplier = POUCH_LIMIT_MULTIPLIER
    }

    private companion object {
        const val RELIC = "Larcenist"
        const val THIEVING = "stat.thieving"
        const val LOOT_MULTIPLIER = 10
        const val POUCH_LIMIT_MULTIPLIER = 10
    }
}

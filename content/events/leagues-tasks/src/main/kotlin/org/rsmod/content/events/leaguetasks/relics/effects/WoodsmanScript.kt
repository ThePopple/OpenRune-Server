package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.events.skilling.SkillingProductStore
import org.rsmod.api.player.stat.statAdvance
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerSkillAttempt
import org.rsmod.api.table.FiremakingLogsRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: Hunter effects, see docs/leagues/demonic-pacts/league-relics.md
class WoodsmanScript
@Inject
constructor(private val relics: LeagueRelics, private val toggles: LeagueRelicToggles) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val burnXp: Map<Int, Int> by lazy {
        FiremakingLogsRow.all().associate { it.input.id to it.xp }
    }

    override fun ScriptContext.startup() {
        onPlayerSkillAttempt {
            if (stat == FLETCHING && relics.has(player, RELIC)) {
                batch = true
            }
        }

        onEvent<SkillingProductPrepareEvent> {
            val product = product
            if (product.source !is SkillingProductSource.Woodcutting) {
                return@onEvent
            }
            val xp = burnXp[product.item.asRSCM(RSCMType.OBJ)] ?: return@onEvent
            if (relics.has(product.player, RELIC) && toggles.isOn(product.player, BURN_TOGGLE)) {
                product.store = BurnStore(product.player, xp)
            }
        }
    }

    private class BurnStore(private val player: Player, private val xp: Int) :
        SkillingProductStore {
        override fun fits(item: String, count: Int): Boolean = true

        override fun store(item: String, count: Int) {
            player.statAdvance(FIREMAKING, xp.toDouble() * count)
        }
    }

    private companion object {
        const val RELIC = "Woodsman"
        const val BURN_TOGGLE = "dbrow.league_relic_woodsman_toggle_burn"
        const val FLETCHING = "stat.fletching"
        const val FIREMAKING = "stat.firemaking"
    }
}

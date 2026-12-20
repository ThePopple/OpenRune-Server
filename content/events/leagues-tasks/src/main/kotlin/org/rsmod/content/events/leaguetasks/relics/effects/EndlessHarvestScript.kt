package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.events.skilling.SkillingProductStore
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class EndlessHarvestScript
@Inject
constructor(private val relics: LeagueRelics, private val toggles: LeagueRelicToggles) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<SkillingProductPrepareEvent> { product.harvest() }
    }

    private fun SkillingProduct.harvest() {
        if (!source.isGathering() || !relics.has(player, RELIC)) {
            return
        }
        depletes = false
        count *= MULTIPLIER
        experience *= MULTIPLIER
        if (store == null && toggles.isOn(player, BANK_TOGGLE)) {
            store = BankStore(player)
        }
    }

    private fun SkillingProductSource.isGathering(): Boolean =
        this is SkillingProductSource.Woodcutting ||
            this is SkillingProductSource.Mining ||
            this is SkillingProductSource.Fishing

    private class BankStore(private val player: Player) : SkillingProductStore {
        override fun fits(item: String, count: Int): Boolean = player.bankFits(type(item), count)

        override fun store(item: String, count: Int) {
            player.bankAdd(type(item), count)
        }

        private fun type(item: String) = checkNotNull(ServerCacheManager.getItem(item))
    }

    private companion object {
        const val RELIC = "Endless Harvest"
        const val BANK_TOGGLE = "dbrow.league_relic_endless_harvest_toggle_bank"
        const val MULTIPLIER = 2
    }
}

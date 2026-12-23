package org.rsmod.content.events.leaguetasks.shops

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.gameval
import dev.openrune.types.enums.enum
import org.rsmod.api.script.onPlayerShopBuyPrepare
import org.rsmod.api.script.onPlayerShopOpen
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** A shop's own stock never runs out. What players sold to it does, or one item could be copied. */
class LeagueShopsScript : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val leagueStock: Map<String, String> =
        enum<Int, Int>("league_shop_stock")
            .filterValuesNotNull()
            .associate { (normal, league) -> invName(normal) to invName(league) }

    override fun ScriptContext.startup() {
        onPlayerShopOpen { shopInv = leagueStock[shopInv] ?: shopInv }
        onPlayerShopBuyPrepare {
            if (shop.inv.type.stock.any { it.obj == stock.id && it.count > 0 }) {
                depletesStock = false
            }
        }
    }

    private fun invName(id: Int): String =
        checkNotNull(ServerCacheManager.getInventory(id)) { "No inventory: $id" }.gameval
}

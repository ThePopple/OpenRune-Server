package org.rsmod.content.events.leaguetasks.shops

import org.rsmod.api.script.onPlayerShopBuyPrepare
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** A shop's own stock never runs out. What players sold to it does, or one item could be copied. */
class LeagueShopsScript : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onPlayerShopBuyPrepare {
            if (shop.inv.type.stock.any { it.obj == stock.id && it.count > 0 }) {
                depletesStock = false
            }
        }
    }
}

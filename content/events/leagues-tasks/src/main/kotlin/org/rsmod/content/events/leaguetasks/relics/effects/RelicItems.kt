package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import org.rsmod.api.invtx.invAdd
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player

private const val BANK = "inv.bank"

/** Gives a relic's item unless the player already has one in their inventory, worn or bank. */
internal fun Player.grantRelicItem(item: String) {
    if (item in inv || item in worn || item in invMap.getOrPut(BANK)) {
        return
    }
    if (invAdd(inv, item).success) {
        return
    }
    val type = checkNotNull(ServerCacheManager.getItem(item))
    if (bankFits(type, 1)) {
        bankAdd(type, 1)
    }
}

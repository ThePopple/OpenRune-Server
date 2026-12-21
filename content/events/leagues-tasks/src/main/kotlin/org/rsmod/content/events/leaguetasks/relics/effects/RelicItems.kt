package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import org.rsmod.api.config.refs.params
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.player.events.interact.HeldObjEvents
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player

private const val BANK = "inv.bank"

/**
 * Gives a relic's item, to the bank if the inventory is full, unless the player already has it or
 * one of its [otherForms]. Returns whether they have it now.
 */
internal fun Player.grantRelicItem(item: String, vararg otherForms: String): Boolean {
    if (ownsItem(item) || otherForms.any(::ownsItem)) {
        return true
    }
    if (invAdd(inv, item).success) {
        return true
    }
    val type = checkNotNull(ServerCacheManager.getItem(item))
    if (!bankFits(type, 1)) {
        return false
    }
    bankAdd(type, 1)
    return true
}

internal fun Player.ownsItem(item: String): Boolean =
    item in inv || item in worn || item in invMap.getOrPut(BANK)

internal suspend fun ProtectedAccess.destroyRelicItem(event: HeldObjEvents.Op5) {
    val item = event.type.gameval
    val header = event.type.param(params.destroy_note_title)
    val text = event.type.param(params.destroy_note_desc)
    if (!confirmDestroy(item, event.obj.count, header, text)) {
        return
    }
    invDel(event.inventory, item, count = event.obj.count, slot = event.slot)
}

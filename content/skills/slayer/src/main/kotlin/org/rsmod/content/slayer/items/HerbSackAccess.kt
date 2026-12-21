package org.rsmod.content.slayer.items

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.invtx.invDel
import org.rsmod.api.player.events.skilling.SkillingProductStore
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.game.entity.Player

/** Puts whole pickups of grimy herbs into the sack, as an open sack does. */
class HerbSackStore(
    private val sack: HerbSack,
    private val player: Player,
    private val capacity: Int,
) : SkillingProductStore {
    override fun fits(item: String, count: Int): Boolean {
        val herb = sack.herb(item.asRSCM()) ?: return false
        return sack.room(player, herb, capacity) >= count
    }

    override fun store(item: String, count: Int) {
        sack.add(player, checkNotNull(sack.herb(item.asRSCM())), count)
    }
}

fun ProtectedAccess.checkHerbs(sack: HerbSack, label: String) {
    val held = sack.herbs.filter { sack.count(player, it) > 0 }
    if (held.isEmpty()) {
        mes("The $label is empty.")
        return
    }
    mes("You look in your $label and see:")
    for (herb in held) {
        val name = ServerCacheManager.getItem(herb.obj)?.name ?: "unknown"
        mes("${sack.count(player, herb)} x $name")
    }
}

fun ProtectedAccess.fillHerbs(sack: HerbSack, label: String, capacity: Int) {
    var filled = 0
    for (herb in sack.herbs) {
        val have = inv.objs.count { it?.id == herb.obj }
        val room = minOf(have, sack.room(player, herb, capacity))
        if (room <= 0) {
            continue
        }
        val taken = player.invDel(inv, herb.obj, room, strict = false).completed()
        sack.add(player, herb, taken)
        filled += taken
    }
    mes(
        if (filled > 0) "You add the herbs to your $label."
        else "You have no herbs the $label can hold."
    )
}

fun ProtectedAccess.withdrawHerbs(sack: HerbSack, label: String) {
    if (sack.total(player) == 0) {
        mes("The $label is empty.")
        return
    }
    for (herb in sack.herbs) {
        val held = sack.count(player, herb)
        if (held <= 0) {
            continue
        }
        val fits = minOf(held, inv.freeSpace())
        val added = if (fits > 0) player.invAdd(inv, herb.obj, fits).completed() else 0
        sack.remove(player, herb, added)
        if (added < held) {
            mes("You don't have enough inventory space.")
            return
        }
    }
}

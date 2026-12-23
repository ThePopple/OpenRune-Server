package org.rsmod.content.areas.city.ardougne.npcs

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess

private const val COINS = "obj.coins"

/** Sells every [obj] held for [price] coins each; returns how many went, 0 changing nothing. */
fun ProtectedAccess.sellAllForCoins(obj: String, price: Int): Int {
    val count = invTotal(inv, obj)
    if (count == 0) {
        return 0
    }
    val sale =
        player.invTransaction(inv) {
            val target = select(inv)
            delete(target, obj.asRSCM(RSCMType.OBJ), count)
            add(target, COINS.asRSCM(RSCMType.OBJ), count * price)
        }
    return if (sale.success) count else 0
}

/** Swaps [price] coins for one [obj], or changes nothing. */
fun ProtectedAccess.buyForCoins(obj: String, price: Int): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            delete(target, COINS.asRSCM(RSCMType.OBJ), price)
            add(target, obj.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success

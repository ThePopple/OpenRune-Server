package org.rsmod.content.events.leaguetasks.tutorial

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.statBase
import org.rsmod.game.entity.Player

internal const val MAX_CAPE_PRICE = 2_277_000
private const val COINS = "obj.coins"
private const val MAX_CAPE = "obj.skillcape_max"
private const val MAX_HOOD = "obj.skillcape_max_hood"
private const val MAX_LEVEL = 99

internal enum class MaxCapeSale {
    NotMaxed,
    TooFewCoins,
    TooLittleSpace,
    Sold,
}

/** Sailing is not trainable here, so the cache marks it unreleased and it is not needed. */
internal fun Player.isMaxed(): Boolean =
    ServerCacheManager.getStats().values.none {
        !it.unreleased && statBase(it.gameval) < MAX_LEVEL
    }

internal fun ProtectedAccess.buyMaxCape(): MaxCapeSale {
    if (!player.isMaxed()) {
        return MaxCapeSale.NotMaxed
    }
    if (inv.count(COINS) < MAX_CAPE_PRICE) {
        return MaxCapeSale.TooFewCoins
    }
    val sale =
        player.invTransaction(inv) {
            val target = select(inv)
            delete(target, COINS.asRSCM(RSCMType.OBJ), MAX_CAPE_PRICE)
            add(target, MAX_CAPE.asRSCM(RSCMType.OBJ), count = 1)
            add(target, MAX_HOOD.asRSCM(RSCMType.OBJ), count = 1)
        }
    return if (sale.success) MaxCapeSale.Sold else MaxCapeSale.TooLittleSpace
}

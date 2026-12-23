package org.rsmod.api.obj.charges

import dev.openrune.ServerCacheManager
import kotlin.math.max
import org.rsmod.game.inv.InvObj
import org.rsmod.utils.bits.getBits

public object RevenantEther {
    public const val OBJ: String = "obj.wild_cave_shard"
    public const val CHARGES_VAROBJ: String = "varobj.tumeken_charges"
    public const val ACTIVATION_DEPOSIT: Int = 1_000
    public const val MAX_STORED: Int = 17_000

    public fun stored(weapon: InvObj?): Int {
        val varobj = ServerCacheManager.getVarObj(CHARGES_VAROBJ) ?: error("Missing $CHARGES_VAROBJ")
        return weapon?.vars?.getBits(varobj.bits) ?: 0
    }

    /** Ether that attacks can use up: the activation deposit is not part of it. */
    public fun usable(weapon: InvObj?): Int = max(0, stored(weapon) - ACTIVATION_DEPOSIT)
}

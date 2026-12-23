package org.rsmod.content.areas.wilderness

import dev.openrune.util.Wearpos
import jakarta.inject.Inject
import org.rsmod.api.death.NpcDropReceiveHook
import org.rsmod.api.obj.charges.ObjChargeManager
import org.rsmod.api.obj.charges.RevenantEther
import org.rsmod.api.player.hands
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.Inventory
import org.rsmod.game.inv.isType

public class EtherBracelet @Inject constructor(private val charges: ObjChargeManager) {
    public fun stored(bracelet: InvObj?): Int = charges.getCharges(bracelet, CHARGES_VAROBJ)

    /** Sets the ether stored in the bracelet at [slot], switching it to its matching form. */
    public fun store(inventory: Inventory, slot: Int, ether: Int) {
        val bracelet = inventory[slot] ?: return
        val form = if (ether > 0) CHARGED else UNCHARGED
        inventory[slot] = InvObj(form, vars = bracelet.vars)
        charges.setValue(inventory, slot, CHARGES_VAROBJ, ether)
    }

    public fun absorb(player: Player, count: Int): Boolean {
        val bracelet = player.hands
        val absorbing = player.vars[ABSORPTION_VARP] == 1 && isBracelet(bracelet)
        val total = stored(bracelet) + count
        if (!absorbing || total > MAX_ETHER) {
            return false
        }
        store(player.worn, Wearpos.Hands.slot, total)
        return true
    }

    /** Uses one ether to block a revenant's attack, or returns `false` without a charged bracelet. */
    public fun block(player: Player): Boolean {
        val bracelet = player.hands
        val stored = stored(bracelet)
        if (!bracelet.isType(CHARGED) || stored == 0) {
            return false
        }
        store(player.worn, Wearpos.Hands.slot, stored - 1)
        return true
    }

    public fun isBracelet(obj: InvObj?): Boolean = obj.isType(CHARGED) || obj.isType(UNCHARGED)

    public companion object {
        public const val CHARGED: String = "obj.wild_cave_bracelet_charged"
        public const val UNCHARGED: String = "obj.wild_cave_bracelet_uncharged"
        public const val ABSORPTION_VARP: String = "varp.revenant_ether_absorption"
        public const val MAX_ETHER: Int = 16_000
        private const val CHARGES_VAROBJ = "varobj.charges_16383"
    }
}

public class EtherAbsorptionHook @Inject constructor(private val bracelet: EtherBracelet) :
    NpcDropReceiveHook {
    override fun tryReceive(receiver: Player, obj: String, count: Int): Boolean =
        obj == RevenantEther.OBJ && bracelet.absorb(receiver, count)
}

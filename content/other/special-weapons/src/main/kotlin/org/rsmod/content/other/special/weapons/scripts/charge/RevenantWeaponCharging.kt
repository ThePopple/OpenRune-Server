package org.rsmod.content.other.special.weapons.scripts.charge

import dev.openrune.util.Wearpos
import jakarta.inject.Inject
import kotlin.math.max
import kotlin.math.min
import org.rsmod.api.obj.charges.ObjChargeManager
import org.rsmod.api.obj.charges.RevenantEther
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.righthand
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.utils.format.formatAmount
import org.rsmod.content.other.special.weapons.magic.RevenantSceptre
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.Inventory
import org.rsmod.game.inv.isType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class RevenantWeaponCharging
@Inject
constructor(private val charges: ObjChargeManager, private val objRepo: ObjRepository) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for (weapon in WEAPONS) {
            bind(weapon)
        }
        for (sceptre in RevenantSceptre.ALL) {
            bindSwap(sceptre)
        }
    }

    private fun ScriptContext.bind(weapon: RevenantWeapon) {
        for (obj in weapon.all) {
            onOpHeldU(obj, ETHER) { charge(weapon, inv, it.firstSlot) }
        }
        for (obj in weapon.unchargedForms) {
            onOpHeld3(obj) { dismantle(weapon, it.inventory, it.slot) }
        }
        for (obj in weapon.chargedForms) {
            onOpHeld3(obj) { checkCharges(weapon, it.inventory[it.slot]) }
            onOpHeld5(obj) { uncharge(weapon, it.inventory, it.slot) }
            onOpWorn2(obj) { checkCharges(weapon, player.righthand) }
        }
    }

    private fun ScriptContext.bindSwap(sceptre: RevenantSceptre) {
        for (obj in sceptre.all) {
            onOpHeld4(obj) { swap(sceptre, it.inventory, it.slot) }
        }
        for (obj in sceptre.chargedForms) {
            onOpWorn3(obj) { swap(sceptre, player.worn, Wearpos.RightHand.slot) }
        }
    }

    private fun ProtectedAccess.checkCharges(weapon: RevenantWeapon, obj: InvObj?) {
        val usable = RevenantEther.usable(obj)
        mes("Your ${weapon.noun} has ${usable.formatAmount} charges left powering it.")
    }

    private fun isForm(weapon: RevenantWeapon, obj: InvObj?): Boolean =
        obj != null && weapon.all.any { obj.isType(it) }

    private suspend fun ProtectedAccess.charge(
        weapon: RevenantWeapon,
        inventory: Inventory,
        invSlot: Int,
    ) {
        val item = inventory[invSlot]
        if (!isForm(weapon, item)) {
            return
        }

        val current = charges.getCharges(item, ETHER_VAROBJ)
        val room = RevenantEther.MAX_STORED - current
        if (room <= 0) {
            mes("Your ${weapon.noun} cannot hold any more revenant ether.")
            return
        }

        val held = invTotal(inv, ETHER)
        val needed = max(0, RevenantEther.ACTIVATION_DEPOSIT - current)
        if (held < needed || held == 0) {
            mes("You need at least ${needed.formatAmount} revenant ether to activate this weapon.")
            return
        }

        val max = min(room, held)
        val requested =
            min(countDialog("How many ether would you like to add? (0 - ${max.formatAmount})"), max)
        if (requested <= 0) {
            return
        }

        applyCharge(weapon, inventory, invSlot, requested)
    }

    fun ProtectedAccess.applyCharge(
        weapon: RevenantWeapon,
        inventory: Inventory,
        invSlot: Int,
        requested: Int,
    ) {
        val item = inventory[invSlot]
        if (!isForm(weapon, item)) {
            return
        }
        val current = charges.getCharges(item, ETHER_VAROBJ)
        val total = current + requested
        val needed = max(0, RevenantEther.ACTIVATION_DEPOSIT - current)
        val withinLimits =
            requested in max(1, needed)..min(RevenantEther.MAX_STORED - current, invTotal(inv, ETHER))
        if (!withinLimits) {
            return
        }
        if (invDel(inv, ETHER, requested).failure) {
            return
        }

        val activating = current < RevenantEther.ACTIVATION_DEPOSIT
        charges.setValue(inventory, invSlot, ETHER_VAROBJ, total)
        if (activating) {
            val inactive = inventory[invSlot]!!
            val obj = weapon.all.first { inactive.isType(it) }
            inventory[invSlot] = InvObj(weapon.chargedFor(obj), vars = inactive.vars)
            mes("You use ${RevenantEther.ACTIVATION_DEPOSIT.formatAmount} ether to activate the weapon.")
            val extra = total - RevenantEther.ACTIVATION_DEPOSIT
            mes("You add a further ${extra.formatAmount} revenant ether to your weapon, giving it a total of ${extra.formatAmount} charges.")
        } else {
            val usable = total - RevenantEther.ACTIVATION_DEPOSIT
            mes("You add ${requested.formatAmount} revenant ether to your weapon, giving it a total of ${usable.formatAmount} charges.")
        }
    }

    private suspend fun ProtectedAccess.uncharge(
        weapon: RevenantWeapon,
        inventory: Inventory,
        invSlot: Int,
    ) {
        if (inventory[invSlot] == null) {
            return
        }
        val confirmed =
            choice2("Yes.", true, "No.", false, title = "Remove all ether from the ${weapon.noun}?")
        if (!confirmed) {
            return
        }
        applyUncharge(weapon, inventory, invSlot)
    }

    fun ProtectedAccess.applyUncharge(
        weapon: RevenantWeapon,
        inventory: Inventory,
        invSlot: Int,
    ) {
        val item = inventory[invSlot]
        if (item == null || weapon.chargedForms.none { item.isType(it) }) {
            return
        }
        val ether = charges.getCharges(item, ETHER_VAROBJ)
        val obj = weapon.chargedForms.first { item.isType(it) }
        inventory[invSlot] = InvObj(weapon.unchargedFor(obj), vars = item.vars)
        charges.setValue(inventory, invSlot, ETHER_VAROBJ, 0)
        invAddOrDrop(objRepo, ETHER, ether)
        mes("You uncharge your ${weapon.noun} and receive ${ether.formatAmount} revenant ether.")
    }

    private fun ProtectedAccess.swap(
        sceptre: RevenantSceptre,
        inventory: Inventory,
        invSlot: Int,
    ) {
        val staff = inventory[invSlot]
        if (!isForm(sceptre, staff)) {
            return
        }
        val obj = sceptre.all.first { staff!!.isType(it) }
        inventory[invSlot] = InvObj(sceptre.swapTarget(obj), vars = staff!!.vars)
    }

    private suspend fun ProtectedAccess.dismantle(
        weapon: RevenantWeapon,
        inventory: Inventory,
        invSlot: Int,
    ) {
        if (inventory[invSlot] == null) {
            return
        }
        val confirmed = choice2("Yes.", true, "No.", false, title = "Dismantle the ${weapon.noun}?")
        if (!confirmed) {
            return
        }
        applyDismantle(weapon, inventory, invSlot)
    }

    fun ProtectedAccess.applyDismantle(
        weapon: RevenantWeapon,
        inventory: Inventory,
        invSlot: Int,
    ) {
        val item = inventory[invSlot]
        if (item == null || weapon.unchargedForms.none { item.isType(it) }) {
            return
        }
        if (invDel(inventory, weapon.unchargedForms.first { item.isType(it) }, 1, slot = invSlot).failure) {
            return
        }
        val upgrade = weapon.upgrade
        if (upgrade != null) {
            invAddOrDrop(objRepo, upgrade.base)
            invAddOrDrop(objRepo, upgrade.part)
            mes("You separate the ${upgrade.partName} from the ${weapon.noun}.")
        } else {
            invAddOrDrop(objRepo, ETHER, DISMANTLE_ETHER)
            mes("You dismantle the ${weapon.noun} and receive ${DISMANTLE_ETHER.formatAmount} revenant ether.")
        }
    }

    private companion object {
        const val ETHER = RevenantEther.OBJ
        const val ETHER_VAROBJ = RevenantEther.CHARGES_VAROBJ
        const val DISMANTLE_ETHER = 7_500

        val WEAPONS: List<RevenantWeapon> =
            RevenantSceptre.ALL +
                listOf(
                    RevenantWeapon.CRAWS_BOW,
                    RevenantWeapon.WEBWEAVER_BOW,
                    RevenantWeapon.VIGGORAS_CHAINMACE,
                    RevenantWeapon.URSINE_CHAINMACE,
                )
    }
}

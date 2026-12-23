package org.rsmod.content.other.special.weapons.scripts.charge

import jakarta.inject.Inject
import kotlin.math.min
import org.rsmod.api.obj.charges.ObjChargeManager
import org.rsmod.api.obj.charges.ObjChargeManager.Companion.isFailure
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.righthand
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.utils.format.formatAmount
import org.rsmod.content.other.special.weapons.melee.SCYTHES
import org.rsmod.content.other.special.weapons.melee.SCYTHE_CHARGES
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.isType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Leagues charge with blood runes alone, anywhere. Other modes need vials and the Vyre well. */
class ScytheOfViturCharging
@Inject
constructor(private val charges: ObjChargeManager, private val objRepo: ObjRepository) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for (scythe in SCYTHES) {
            onOpHeld4(scythe.uncharged) { chargeHeld(it.slot) }
            onOpHeld3(scythe.charged) { checkCharges(inv[it.slot]) }
            onOpHeld4(scythe.charged) { uncharge(it.slot) }
            onOpWorn2(scythe.charged) { checkCharges(player.righthand) }
            onOpHeldU(scythe.uncharged, BLOOD_RUNE) { chargeHeld(it.firstSlot) }
            onOpHeldU(scythe.charged, BLOOD_RUNE) { chargeHeld(it.firstSlot) }
            for (well in WELLS) {
                onOpLocU(well, scythe.uncharged) { charge(it.invSlot) }
                onOpLocU(well, scythe.charged) { useChargedOnWell(it.invSlot) }
            }
        }
        onOpLoc1("loc.tob_surface_blood_well") { chargeCarried() }
        for (well in WELLS) {
            onOpLoc2(well) { chargeCarried() }
            onOpLoc3(well) { mes(WELL_COST) }
        }
    }

    private fun ProtectedAccess.checkCharges(scythe: InvObj?) {
        val count = charges.getCharges(scythe, SCYTHE_CHARGES)
        mes("Your scythe has ${count.formatAmount} charges.")
    }

    private suspend fun ProtectedAccess.chargeHeld(slot: Int) {
        if (!player.worldType.isLeague) {
            mes("You can only charge the scythe at the Vyre well in Ver Sinhaza.")
            return
        }
        charge(slot)
    }

    private suspend fun ProtectedAccess.chargeCarried() {
        val slot = inv.indices.firstOrNull { isScythe(inv[it]) }
        if (slot == null) {
            mes("You need to be carrying a Scythe of Vitur to charge it here.")
            return
        }
        charge(slot)
    }

    private suspend fun ProtectedAccess.useChargedOnWell(slot: Int) {
        val add =
            choice2("Add charges.", true, "Remove the charges.", false, title = "Scythe of Vitur")
        if (add) {
            charge(slot)
        } else {
            applyUncharge(slot, refund = true)
        }
    }

    private suspend fun ProtectedAccess.charge(slot: Int) {
        val scythe = inv[slot]
        if (!isScythe(scythe)) {
            return
        }
        val step = chargeStep()
        val room = (MAX_CHARGES - charges.getCharges(scythe, SCYTHE_CHARGES)) / step * step
        if (room <= 0) {
            mes("The scythe cannot hold any more charges.")
            return
        }
        val max = min(room, affordable())
        if (max <= 0) {
            mes(if (player.worldType.isLeague) LEAGUE_COST else WELL_COST)
            return
        }
        val asked = countDialog("How many charges do you wish to add? (0 - ${max.formatAmount})")
        if (applyCharge(slot, min(asked, max) / step * step)) {
            val total = charges.getCharges(inv[slot], SCYTHE_CHARGES)
            mesbox("You charge the scythe. It currently has ${total.formatAmount} charges.")
        }
    }

    fun ProtectedAccess.applyCharge(slot: Int, requested: Int): Boolean {
        val scythe = inv[slot]
        if (!isScythe(scythe)) {
            return false
        }
        val current = charges.getCharges(scythe, SCYTHE_CHARGES)
        if (requested <= 0 || requested > min(MAX_CHARGES - current, affordable())) {
            return false
        }
        if (requested % chargeStep() != 0 || !takeMaterials(requested)) {
            return false
        }
        if (current == 0 && SCYTHES.any { scythe.isType(it.charged) }) {
            charges.setValue(inv, slot, SCYTHE_CHARGES, requested)
        } else {
            val result = charges.addCharges(inv, slot, requested, SCYTHE_CHARGES, MAX_CHARGES)
            check(!result.isFailure()) { "Scythe did not take $requested charges on $current." }
        }
        return true
    }

    private suspend fun ProtectedAccess.uncharge(slot: Int) {
        val confirmed =
            choice2(
                "Yes, lose the charges.",
                true,
                "No.",
                false,
                title = "Uncharge the scythe? Only the Vyre well returns what you used.",
            )
        if (confirmed) {
            applyUncharge(slot, refund = false)
        }
    }

    fun ProtectedAccess.applyUncharge(slot: Int, refund: Boolean) {
        val scythe = inv[slot]
        if (SCYTHES.none { scythe.isType(it.charged) }) {
            return
        }
        val removed = charges.removeAllCharges(inv, slot, SCYTHE_CHARGES)
        val sets = removed / CHARGES_PER_VIAL
        if (refund && sets > 0) {
            invAddOrDrop(objRepo, BLOOD_RUNE, sets * CHARGES_PER_VIAL * RUNES_PER_CHARGE)
            if (!player.worldType.isLeague) {
                invAddOrDrop(objRepo, NOTED_VIAL, sets)
            }
        }
        mes("You uncharge the scythe.")
    }

    private fun ProtectedAccess.takeMaterials(requested: Int): Boolean {
        val runes = requested * RUNES_PER_CHARGE
        val removed =
            if (player.worldType.isLeague) {
                invDel(inv, BLOOD_RUNE, runes)
            } else {
                invDel(inv, BLOOD_RUNE, runes, VIAL, requested / CHARGES_PER_VIAL)
            }
        return removed.success
    }

    private fun ProtectedAccess.affordable(): Int {
        val byRunes = invTotal(inv, BLOOD_RUNE) / RUNES_PER_CHARGE
        if (player.worldType.isLeague) {
            return byRunes
        }
        return min(byRunes / CHARGES_PER_VIAL, invTotal(inv, VIAL)) * CHARGES_PER_VIAL
    }

    private fun ProtectedAccess.chargeStep(): Int =
        if (player.worldType.isLeague) 1 else CHARGES_PER_VIAL

    private fun isScythe(obj: InvObj?): Boolean =
        SCYTHES.any { obj.isType(it.charged) || obj.isType(it.uncharged) }

    private companion object {
        val WELLS = listOf("loc.tob_surface_blood_well", "loc.tob_surface_blood_well_empty")
        const val BLOOD_RUNE = "obj.bloodrune"
        const val VIAL = "obj.vial_blood"
        const val NOTED_VIAL = "obj.cert_vial_blood"
        const val MAX_CHARGES = 20_000
        const val CHARGES_PER_VIAL = 100
        const val RUNES_PER_CHARGE = 2
        const val WELL_COST = "It takes a vial of blood and 200 blood runes to add 100 charges."
        const val LEAGUE_COST = "It takes 2 blood runes to add a charge."
    }
}

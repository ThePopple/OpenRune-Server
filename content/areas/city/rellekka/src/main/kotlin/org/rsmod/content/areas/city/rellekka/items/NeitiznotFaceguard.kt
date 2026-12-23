package org.rsmod.content.areas.city.rellekka.items

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.boolVarBit
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeldU
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

internal const val BASILISK_JAW = "obj.basilisk_jaw"
private const val HELM_OF_NEITIZNOT = "obj.fris_kingly_helm"
private const val FACEGUARD = "obj.neitiznot_faceguard"

internal var Player.faceguardUnlocked by boolVarBit("varbit.vikingexile_helm_unlock")

class NeitiznotFaceguard : PluginScript() {
    override fun ScriptContext.startup() {
        onOpHeld4(BASILISK_JAW) { inspectJaw() }
        onOpHeldU(BASILISK_JAW, HELM_OF_NEITIZNOT) { attach() }
        onOpHeld4(FACEGUARD) { dismantle() }
    }

    private suspend fun ProtectedAccess.inspectJaw() {
        objbox(
            BASILISK_JAW,
            if (player.faceguardUnlocked) {
                "It's the jaw of a Basilisk Knight. It looks like it could be attached to a Helm " +
                    "of Neitiznot."
            } else {
                "It's the jaw of a Basilisk Knight. Perhaps Olaf the Bard knows a good story " +
                    "about it."
            },
        )
    }

    private suspend fun ProtectedAccess.attach() {
        if (!player.faceguardUnlocked) {
            inspectJaw()
            return
        }
        if (!choice2("Yes.", true, "No.", false, title = "Attach the jaw to the helmet?")) {
            return
        }
        if (attachBasiliskJaw()) {
            objbox(FACEGUARD, "You attach the Basilisk Jaw to the Helm of Neitiznot.")
        }
    }

    private suspend fun ProtectedAccess.dismantle() {
        if (!choice2("Yes.", true, "No.", false, title = "Remove the jaw from the helmet?")) {
            return
        }
        if (!detachBasiliskJaw()) {
            mes("You don't have enough inventory space to do that.")
            return
        }
        doubleobjbox(
            HELM_OF_NEITIZNOT,
            BASILISK_JAW,
            "You remove the Basilisk Jaw from the Neitiznot Faceguard.",
        )
    }
}

fun ProtectedAccess.attachBasiliskJaw(): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            delete(target, BASILISK_JAW.asRSCM(RSCMType.OBJ), count = 1)
            delete(target, HELM_OF_NEITIZNOT.asRSCM(RSCMType.OBJ), count = 1)
            add(target, FACEGUARD.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success

fun ProtectedAccess.detachBasiliskJaw(): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            delete(target, FACEGUARD.asRSCM(RSCMType.OBJ), count = 1)
            add(target, HELM_OF_NEITIZNOT.asRSCM(RSCMType.OBJ), count = 1)
            add(target, BASILISK_JAW.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success

package org.rsmod.content.raids.toa.raid.loot

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeldU
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val PHALANX = "obj.osmumtens_fang_ornament_kit"
private const val FANG = "obj.osmumtens_fang"
private const val ORNAMENT_FANG = "obj.osmumtens_fang_ornament"

class CursedPhalanxScript : PluginScript() {
    override fun ScriptContext.startup() {
        onOpHeld1(PHALANX) {
            objbox(
                PHALANX,
                "A magical piece of bone, turned strong and hard over the course of time. It " +
                    "looks like it could fit Osmumten's Fang.",
            )
        }
        onOpHeld2(PHALANX) { attach() }
        onOpHeldU(PHALANX, FANG) { attach() }
        onOpHeld3(ORNAMENT_FANG) {
            if (!detachCursedPhalanx()) {
                mes("You don't have enough inventory space to do that.")
            }
        }
    }

    private suspend fun ProtectedAccess.attach() {
        if (!attachCursedPhalanx()) {
            mesbox("The Phalanx only looks compatible with Osmumten's Fang.")
            return
        }
        objbox(
            ORNAMENT_FANG,
            "You carefully attach the phalanx to the fang. Its bony structure expands, " +
                "completely overtaking the weapon.",
        )
    }
}

fun ProtectedAccess.attachCursedPhalanx(): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            delete(target, PHALANX.asRSCM(RSCMType.OBJ), count = 1)
            delete(target, FANG.asRSCM(RSCMType.OBJ), count = 1)
            add(target, ORNAMENT_FANG.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success

fun ProtectedAccess.detachCursedPhalanx(): Boolean =
    player
        .invTransaction(inv) {
            val target = select(inv)
            delete(target, ORNAMENT_FANG.asRSCM(RSCMType.OBJ), count = 1)
            add(target, FANG.asRSCM(RSCMType.OBJ), count = 1)
            add(target, PHALANX.asRSCM(RSCMType.OBJ), count = 1)
        }
        .success

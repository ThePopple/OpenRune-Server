package org.rsmod.content.other.special.weapons.scripts

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.stat
import org.rsmod.api.script.onOpHeldU
import org.rsmod.content.other.special.weapons.scripts.charge.RevenantWeapon
import org.rsmod.game.inv.isType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class RevenantWeaponUpgrades : PluginScript() {
    override fun ScriptContext.startup() {
        bind(RevenantWeapon.WEBWEAVER_BOW, "stat.fletching", "Fletching")
        bind(RevenantWeapon.URSINE_CHAINMACE, "stat.smithing", "Smithing")
    }

    private fun ScriptContext.bind(weapon: RevenantWeapon, stat: String, statName: String) {
        val upgrade = weapon.upgrade ?: return
        onOpHeldU(upgrade.part, upgrade.base) {
            if (player.stat(stat) < LEVEL) {
                mes("You need a $statName level of $LEVEL to do that.")
            } else if (combine(weapon)) {
                objbox(
                    weapon.uncharged,
                    "You attach the ${upgrade.partName} to the ${weapon.noun}.",
                )
            }
        }
    }

    fun ProtectedAccess.combine(weapon: RevenantWeapon): Boolean {
        val upgrade = weapon.upgrade ?: return false
        val baseSlot = inv.indexOfFirst { it.isType(upgrade.base) }
        if (baseSlot == -1) {
            return false
        }
        return player
            .invTransaction(inv) {
                val held = select(inv)
                delete {
                    this.from = held
                    this.obj = upgrade.part.asRSCM(RSCMType.OBJ)
                    this.strictCount = 1
                }
                delete {
                    this.from = held
                    this.obj = upgrade.base.asRSCM(RSCMType.OBJ)
                    this.strictCount = 1
                    this.strictSlot = baseSlot
                }
                insert {
                    this.into = held
                    this.obj = weapon.uncharged.asRSCM(RSCMType.OBJ)
                    this.strictCount = 1
                    this.strictSlot = baseSlot
                }
            }
            .success
    }

    private companion object {
        const val LEVEL = 85
    }
}

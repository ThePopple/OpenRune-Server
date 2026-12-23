package org.rsmod.content.other.special.weapons.magic

import jakarta.inject.Inject
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.CombatChargeManager
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.righthand
import org.rsmod.api.spells.attack.SpellCastHook
import org.rsmod.game.inv.isType

class RevenantSceptreSpellHook @Inject constructor(private val charges: CombatChargeManager) :
    SpellCastHook {
    override fun onCast(access: ProtectedAccess, attack: CombatAttack.Spell) {
        val weapon = access.player.righthand
        if (CHARGED.any { weapon.isType(it) }) {
            charges.useRevenantEther(access.player)
        }
    }

    private companion object {
        val CHARGED: List<String> = RevenantSceptre.ALL.flatMap { it.chargedForms }
    }
}

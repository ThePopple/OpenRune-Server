package org.rsmod.content.other.special.weapons.melee

import jakarta.inject.Inject
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.CombatChargeManager
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.weapons.MeleeWeapon
import org.rsmod.api.weapons.WeaponAttackManager
import org.rsmod.api.weapons.WeaponMap
import org.rsmod.api.weapons.WeaponRepository
import org.rsmod.content.other.special.weapons.scripts.charge.RevenantWeapon
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.PathingEntity
import org.rsmod.game.entity.Player

class RevenantChainmaceWeapons @Inject constructor(private val charges: CombatChargeManager) :
    WeaponMap {
    override fun WeaponRepository.register(manager: WeaponAttackManager) {
        val chainmace = RevenantChainmace(manager, charges)
        register(RevenantWeapon.VIGGORAS_CHAINMACE.charged, chainmace)
        register(RevenantWeapon.URSINE_CHAINMACE.charged, chainmace)
    }

    private class RevenantChainmace(
        private val manager: WeaponAttackManager,
        private val charges: CombatChargeManager,
    ) : MeleeWeapon {
        override suspend fun ProtectedAccess.attack(
            target: Npc,
            attack: CombatAttack.Melee,
        ): Boolean {
            strike(target, attack)
            return true
        }

        override suspend fun ProtectedAccess.attack(
            target: Player,
            attack: CombatAttack.Melee,
        ): Boolean {
            strike(target, attack)
            return true
        }

        private fun ProtectedAccess.strike(target: PathingEntity, attack: CombatAttack.Melee) {
            val damage = manager.rollMeleeDamage(this, target, attack, 1.0, 1.0)
            manager.giveCombatXp(this, target, attack, damage)
            manager.playWeaponFx(this, attack)
            manager.queueMeleeHit(this, target, damage)
            charges.useRevenantEther(player)
            manager.continueCombat(this, target)
        }
    }
}

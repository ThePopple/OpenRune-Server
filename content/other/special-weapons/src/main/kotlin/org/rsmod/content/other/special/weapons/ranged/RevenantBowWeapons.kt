package org.rsmod.content.other.special.weapons.ranged

import jakarta.inject.Inject
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.CombatChargeManager
import org.rsmod.api.config.constants
import org.rsmod.api.obj.charges.RevenantEther
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.righthand
import org.rsmod.api.weapons.RangedWeapon
import org.rsmod.api.weapons.WeaponAttackManager
import org.rsmod.api.weapons.WeaponMap
import org.rsmod.api.weapons.WeaponRepository
import org.rsmod.content.other.special.weapons.scripts.charge.RevenantWeapon
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.PathingEntity
import org.rsmod.game.entity.Player

class RevenantBowWeapons @Inject constructor(private val charges: CombatChargeManager) : WeaponMap {
    override fun WeaponRepository.register(manager: WeaponAttackManager) {
        val craws =
            RevenantBow(
                manager,
                charges,
                "spotanim.wild_cave_bow_arrow_launch",
                "spotanim.wild_cave_bow_arrow_travel",
            )
        val webweaver =
            RevenantBow(
                manager,
                charges,
                "spotanim.wild_cave_bow_arrow_launch02",
                "spotanim.wild_cave_bow_arrow_travel02",
            )
        register(RevenantWeapon.CRAWS_BOW.charged, craws)
        register(RevenantWeapon.CRAWS_BOW.uncharged, craws)
        register(RevenantWeapon.WEBWEAVER_BOW.charged, webweaver)
        register(RevenantWeapon.WEBWEAVER_BOW.uncharged, webweaver)
    }

    private class RevenantBow(
        private val manager: WeaponAttackManager,
        private val charges: CombatChargeManager,
        private val launch: String,
        private val travel: String,
    ) : RangedWeapon {
        override suspend fun ProtectedAccess.attack(
            target: Npc,
            attack: CombatAttack.Ranged,
        ): Boolean {
            shoot(target, attack)
            return true
        }

        override suspend fun ProtectedAccess.attack(
            target: Player,
            attack: CombatAttack.Ranged,
        ): Boolean {
            shoot(target, attack)
            return true
        }

        private fun ProtectedAccess.shoot(target: PathingEntity, attack: CombatAttack.Ranged) {
            if (RevenantEther.usable(player.righthand) == 0) {
                mes("There is not enough revenant ether left powering your bow.")
                manager.stopCombat(this)
                return
            }
            manager.playWeaponFx(this, attack)
            spotanim(launch, height = 96, slot = constants.spotanim_slot_combat)
            val (serverDelay, clientDelay) =
                manager.spawnProjectile(this, target, travel, "projanim.arrow").durations

            val damage = manager.rollRangedDamage(this, target, attack)
            manager.giveCombatXp(this, target, attack, damage)
            manager.queueRangedHit(this, target, null, damage, clientDelay, serverDelay)
            charges.useRevenantEther(player)
            manager.continueCombat(this, target)
        }
    }
}

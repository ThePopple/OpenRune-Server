package org.rsmod.content.other.special.weapons.melee

import jakarta.inject.Inject
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.CombatChargeManager
import org.rsmod.api.obj.charges.ObjChargeManager.Companion.isFailure
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.repo.world.WorldRepository
import org.rsmod.api.weapons.MeleeWeapon
import org.rsmod.api.weapons.WeaponAttackManager
import org.rsmod.api.weapons.WeaponMap
import org.rsmod.api.weapons.WeaponRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.PathingEntity
import org.rsmod.game.entity.Player
import org.rsmod.game.map.CardinalDirection
import org.rsmod.game.map.Direction
import org.rsmod.game.map.translate

class ScytheOfViturWeapons
@Inject
constructor(private val charges: CombatChargeManager, private val worldRepo: WorldRepository) :
    WeaponMap {
    override fun WeaponRepository.register(manager: WeaponAttackManager) {
        for (scythe in SCYTHES) {
            register(scythe.charged, ScytheOfVitur(manager, worldRepo, charges))
            register(scythe.uncharged, ScytheOfVitur(manager, worldRepo, charges = null))
        }
    }

    private class ScytheOfVitur(
        private val manager: WeaponAttackManager,
        private val worldRepo: WorldRepository,
        private val charges: CombatChargeManager?,
    ) : MeleeWeapon {
        override suspend fun ProtectedAccess.attack(
            target: Npc,
            attack: CombatAttack.Melee,
        ): Boolean {
            manager.playWeaponFx(this, attack)
            playSpecGfx(target)

            val extraHits = (target.size - 1).coerceIn(0, 2)
            val multipliers = listOf(1.0, 0.5, 0.25).take(1 + extraHits)

            var totalDamage = 0
            for (multiplier in multipliers) {
                val damage =
                    manager.rollMeleeDamage(
                        source = this,
                        target = target,
                        attack = attack,
                        accuracyMultiplier = 1.0,
                        maxHitMultiplier = multiplier,
                    )
                totalDamage += damage
                manager.queueMeleeHit(this, target, damage)
            }

            spendCharge(totalDamage)
            manager.giveCombatXp(this, target, attack, totalDamage)
            manager.continueCombat(this, target)
            return true
        }

        override suspend fun ProtectedAccess.attack(
            target: Player,
            attack: CombatAttack.Melee,
        ): Boolean {
            manager.playWeaponFx(this, attack)
            playSpecGfx(target)
            val damage =
                manager.rollMeleeDamage(
                    source = this,
                    target = target,
                    attack = attack,
                    accuracyMultiplier = 1.0,
                    maxHitMultiplier = 1.0,
                )
            spendCharge(damage)
            manager.giveCombatXp(this, target, attack, damage)
            manager.queueMeleeHit(this, target, damage)
            manager.continueCombat(this, target)
            return true
        }

        private fun ProtectedAccess.spendCharge(damage: Int) {
            if (charges == null || damage <= 0) {
                return
            }
            val result = charges.attemptDetractWeapon(player, SCYTHE_CHARGES)
            if (result.isFailure() || result.fullyUncharged) {
                mes("<col=ff0000>Your scythe has run out of charges.</col>")
            }
        }

        private fun ProtectedAccess.playSpecGfx(target: PathingEntity) {
            val direction = Direction.cardinalBetween(player.bounds(), target.bounds())
            val selfCentre = player.coords.translate(player.size / 2, player.size / 2)
            val anchor = selfCentre.translate(direction.toDirection())
            spotanimMap(
                repo = worldRepo,
                internal = "spotanim.dragon_halberd_special_${direction.suffix()}_red",
                coord = anchor,
                height = 96,
                delay = 20,
            )
        }
    }
}

internal class ScythePair(val charged: String, val uncharged: String)

internal const val SCYTHE_CHARGES = "varobj.tumeken_charges"

internal val SCYTHES =
    listOf(
        ScythePair("obj.scythe_of_vitur", "obj.scythe_of_vitur_uncharged"),
        ScythePair("obj.scythe_of_vitur_or", "obj.scythe_of_vitur_uncharged_or"),
        ScythePair("obj.scythe_of_vitur_bl", "obj.scythe_of_vitur_uncharged_bl"),
    )

private fun CardinalDirection.toDirection(): Direction =
    when (this) {
        CardinalDirection.North -> Direction.North
        CardinalDirection.South -> Direction.South
        CardinalDirection.East -> Direction.East
        CardinalDirection.West -> Direction.West
    }

private fun CardinalDirection.suffix(): String =
    when (this) {
        CardinalDirection.North -> "north"
        CardinalDirection.South -> "south"
        CardinalDirection.East -> "east"
        CardinalDirection.West -> "west"
    }

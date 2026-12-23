package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.righthand
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onPlayerAttackRange
import org.rsmod.api.script.onPlayerDamageRoll
import org.rsmod.api.weapons.RangedWeapon
import org.rsmod.api.weapons.WeaponAttackManager
import org.rsmod.api.weapons.WeaponMap
import org.rsmod.api.weapons.WeaponRepository
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.PathingEntity
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val SAGES_AXE = "obj.league_executioner_weapon"

class ExecutionerScript @Inject constructor() : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        val axe = SAGES_AXE.asRSCM(RSCMType.OBJ)
        val unaffected = UNAFFECTED.mapTo(mutableSetOf()) { it.asRSCM(RSCMType.NPC) }

        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(SAGES_AXE)
            }
        }

        onPlayerAttackRange {
            if (weapon?.id == axe) {
                range += EXTRA_RANGE
            }
        }

        onPlayerDamageRoll {
            val npc = target as? Npc ?: return@onPlayerDamageRoll
            if (player.righthand?.id != axe || npc.visType.id in unaffected) {
                return@onPlayerDamageRoll
            }
            if (npc.hitpoints * EXECUTE_DIVISOR < npc.baseHitpointsLvl) {
                damage = npc.hitpoints
            }
        }

        onOpHeld5(SAGES_AXE) { destroyRelicItem(it) }
    }

    private companion object {
        const val RELIC = "Executioner"
        const val EXECUTE_DIVISOR = 5

        /** The cache gives the axe the 5 tiles it had in an earlier league. */
        const val EXTRA_RANGE = 1

        val UNAFFECTED = listOf("npc.yama", "npc.gemstone_crab")
    }
}

/** Thrown like other ranged weapons, but the axe is never used up. */
class SagesAxeWeapon @Inject constructor() : WeaponMap {
    override fun WeaponRepository.register(manager: WeaponAttackManager) {
        register(SAGES_AXE, SagesAxe(manager))
    }

    private class SagesAxe(private val manager: WeaponAttackManager) : RangedWeapon {
        override suspend fun ProtectedAccess.attack(
            target: Npc,
            attack: CombatAttack.Ranged,
        ): Boolean {
            throwAxe(target, attack)
            return true
        }

        override suspend fun ProtectedAccess.attack(
            target: Player,
            attack: CombatAttack.Ranged,
        ): Boolean {
            throwAxe(target, attack)
            return true
        }

        private fun ProtectedAccess.throwAxe(target: PathingEntity, attack: CombatAttack.Ranged) {
            anim("seq.relics_executioner_attack")
            spotanim("spotanim.relics_executioner_attack_spotanim")
            manager.soundArea(player, "synth.leagues4_executioner_attack_01")
            val projectile =
                manager.spawnProjectile(
                    this,
                    target,
                    "spotanim.relics_executioner_projanim_01",
                    "projanim.thrown",
                )
            val (serverDelay, clientDelay) = projectile.durations
            val damage = manager.rollRangedDamage(this, target, attack)
            manager.giveCombatXp(this, target, attack, damage)
            manager.queueRangedHit(this, target, null, damage, clientDelay, serverDelay)
            manager.continueCombat(this, target)
        }
    }
}

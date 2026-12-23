package org.rsmod.content.skills.magic.spell.attacks.standard

import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.MagicRuneManager.Companion.isFailure
import org.rsmod.api.npc.stat.statDrain
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.statDrain
import org.rsmod.api.player.stat.statSub
import org.rsmod.api.spells.attack.SpellAttack
import org.rsmod.api.spells.attack.SpellAttackManager
import org.rsmod.api.spells.attack.SpellAttackMap
import org.rsmod.api.spells.attack.SpellAttackRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.PathingEntity
import org.rsmod.game.entity.Player

class GodSpells : SpellAttackMap {
    override fun SpellAttackRepository.register(manager: SpellAttackManager) {
        for (spell in GodSpell.entries) {
            register(spell.obj, GodSpellAttack(manager, spell))
        }
    }

    // UNVERIFIED: the hit spotanim heights and the delay before the hit lands.
    private enum class GodSpell(
        val obj: String,
        val hitSpot: String,
        val hitSpotHeight: Int,
        val hitSound: String,
        val splashSound: String,
    ) {
        ClawsOfGuthix(
            obj = "obj.60_claws_of_guthix",
            hitSpot = "spotanim.gunthix_claw",
            hitSpotHeight = 124,
            hitSound = "synth.claws_of_guthix",
            splashSound = "synth.claws_of_guthix_fail",
        ),
        FlamesOfZamorak(
            obj = "obj.60_flames_of_zamorak",
            hitSpot = "spotanim.zamorak_flame",
            hitSpotHeight = 0,
            hitSound = "synth.flames_of_zamorak",
            splashSound = "synth.flames_of_zamorak_fail",
        ),
        SaradominStrike(
            obj = "obj.60_saradomin_strike",
            hitSpot = "spotanim.saradomin_lightning",
            hitSpotHeight = 124,
            hitSound = "synth.saradomin_strike",
            splashSound = "synth.saradomin_strike_fail",
        ),
    }

    private class GodSpellAttack(
        private val manager: SpellAttackManager,
        private val spell: GodSpell,
    ) : SpellAttack {
        override suspend fun ProtectedAccess.attack(target: Npc, attack: CombatAttack.Spell) {
            cast(target, attack)
        }

        override suspend fun ProtectedAccess.attack(target: Player, attack: CombatAttack.Spell) {
            cast(target, attack)
        }

        private fun ProtectedAccess.cast(target: PathingEntity, attack: CombatAttack.Spell) {
            val castResult = manager.attemptCast(this, attack)
            if (castResult.isFailure()) {
                return
            }
            anim("seq.human_casting")

            val spellObj = attack.spell.obj
            if (manager.rollSplash(this, target, attack, castResult)) {
                manager.playSplashFx(
                    source = this,
                    target = target,
                    clientDelay = CLIENT_DELAY,
                    castSound = spell.splashSound,
                    soundRadius = SOUND_RADIUS,
                )
                manager.queueSplashHit(this, target, spellObj, CLIENT_DELAY)
                manager.continueCombatIfAutocast(this, target)
                return
            }

            val damage = manager.rollMaxHit(this, target, attack, castResult, MAX_HIT)
            manager.playHitFx(
                source = this,
                target = target,
                clientDelay = CLIENT_DELAY,
                castSound = null,
                soundRadius = SOUND_RADIUS,
                hitSpot = spell.hitSpot,
                hitSpotHeight = spell.hitSpotHeight,
                hitSound = spell.hitSound,
            )
            manager.giveCombatXp(this, target, attack, damage)
            manager.queueMagicHit(this, target, spellObj, damage, CLIENT_DELAY)
            weaken(target)
            manager.continueCombatIfAutocast(this, target)
        }

        private fun weaken(target: PathingEntity) {
            when (spell) {
                GodSpell.ClawsOfGuthix -> target.drain("stat.defence")
                GodSpell.FlamesOfZamorak -> target.drain("stat.magic")
                GodSpell.SaradominStrike -> (target as? Player)?.statSub("stat.prayer", 1, 0)
            }
        }

        private fun PathingEntity.drain(stat: String) =
            when (this) {
                is Npc -> statDrain(stat, DRAIN_CONSTANT, DRAIN_PERCENT)
                is Player -> statDrain(stat, DRAIN_CONSTANT, DRAIN_PERCENT)
            }
    }

    private companion object {
        const val MAX_HIT = 20
        const val CLIENT_DELAY = 60
        const val SOUND_RADIUS = 8
        const val DRAIN_CONSTANT = 1
        const val DRAIN_PERCENT = 5
    }
}

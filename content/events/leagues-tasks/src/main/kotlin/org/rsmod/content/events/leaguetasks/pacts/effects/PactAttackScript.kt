package org.rsmod.content.events.leaguetasks.pacts.effects

import jakarta.inject.Inject
import kotlin.math.max
import kotlin.math.min
import org.rsmod.api.combat.weapon.styles.AttackStyles
import org.rsmod.api.config.constants
import org.rsmod.api.config.refs.params
import org.rsmod.api.player.bonus.CombatPacts
import org.rsmod.api.player.bonus.WornBonuses
import org.rsmod.api.player.events.AttackKind
import org.rsmod.api.player.events.PlayerAttackEvents.AttackPrepare
import org.rsmod.api.player.events.PlayerAttackEvents.AttackRange
import org.rsmod.api.player.events.PlayerAttackEvents.DamageRoll
import org.rsmod.api.player.righthand
import org.rsmod.api.player.stat.baseHitpointsLvl
import org.rsmod.api.player.stat.defenceLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onPlayerAttackPrepare
import org.rsmod.api.script.onPlayerAttackRange
import org.rsmod.api.script.onPlayerDamageRoll
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.HitType
import org.rsmod.game.type.getOrNull
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Demonic Pacts that change the attack itself: its accuracy, speed, reach and damage range. */
class PactAttackScript
@Inject
constructor(
    private val random: GameRandom,
    private val bonuses: WornBonuses,
    private val styles: AttackStyles,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onPlayerAttackRange { extendMeleeRange() }
        onPlayerAttackPrepare {
            changeAccuracy()
            changeSpeed()
            changeSaving()
        }
        onPlayerDamageRoll {
            if (!missed) {
                when (type) {
                    HitType.Melee -> changeMelee()
                    HitType.Ranged -> changeRanged()
                    HitType.Magic -> changeMagic()
                    else -> Unit
                }
            }
        }
    }

    private fun AttackRange.extendMeleeRange() {
        val weapon = weapon ?: return
        val style = styles.get(player)
        if (style != null && (style.isRanged || style.isMagic)) {
            return
        }
        val vars = player.vars
        val multiplier = vars["varbit.talent_melee_range_multiplier"]
        if (multiplier > 1 && CombatPacts.isTwoHanded(weapon)) {
            range *= multiplier
        }
        if (vars["varbit.talent_melee_range_conditional_boost"] > 0 && range >= LONG_REACH_FROM) {
            range = max(range, LONG_REACH)
        }
    }

    private fun AttackPrepare.changeAccuracy() {
        val vars = player.vars
        val styleNodes =
            vars["varbit.talent_percentage_melee_damage"] +
                vars["varbit.talent_percentage_ranged_damage"] +
                vars["varbit.talent_percentage_magic_damage"]
        val percent = vars["varbit.talent_all_style_accuracy"] + styleNodes * STYLE_NODE_ACCURACY
        accuracyMultiplier *= 1.0 + percent / 100.0

        val crossbow = kind == AttackKind.Ranged && weapon?.let(CombatPacts::isCrossbow) == true
        if (crossbow && vars["varbit.talent_crossbow_double_accuracy_roll"] > 0) {
            accuracyRolls++
        }
        if (vars["varbit.talent_max_accuracy_roll_from_range"] > 0) {
            val chance = MAX_ACCURACY_CHANCE * (1 + player.distanceTo(target))
            neverMiss = neverMiss || rolls(chance)
        }
        val penetration =
            vars["varbit.talent_prayer_pen_all"] +
                when (kind) {
                    AttackKind.Melee -> vars["varbit.talent_prayer_pen_melee"]
                    AttackKind.Ranged -> vars["varbit.talent_prayer_pen_ranged"]
                    AttackKind.Spell,
                    AttackKind.Staff -> vars["varbit.talent_prayer_pen_magic"]
                    AttackKind.Instant -> 0
                }
        prayerPenetration = min(100, prayerPenetration + penetration)
    }

    private fun AttackPrepare.changeSpeed() {
        val vars = player.vars
        val weapon = weapon
        when (kind) {
            AttackKind.Spell -> {
                val faster = cycles - vars["varbit.talent_magic_attack_speed_traditional"]
                cycles = min(cycles, max(MIN_SPELL_CYCLES, faster))
            }
            AttackKind.Staff -> {
                val faster = cycles - vars["varbit.talent_magic_attack_speed_powered"]
                cycles = max(1, faster)
            }
            AttackKind.Ranged -> {
                if (hasSlowCrossbow(player)) {
                    cycles += SLOW_CROSSBOW_CYCLES
                }
                val fastBow = vars["varbit.talent_bow_fast_hits"] > 0
                if (weapon != null && fastBow && CombatPacts.isBow(player, weapon)) {
                    cycles--
                }
            }
            AttackKind.Melee -> {
                val fastLight = vars["varbit.talent_light_weapon_faster"] > 0
                if (weapon != null && fastLight && !CombatPacts.isHeavy(weapon)) {
                    cycles--
                }
                val halberd = weapon?.isCategoryType("category.halberd") == true
                if (halberd && vars["varbit.talent_melee_range_conditional_boost"] > 0) {
                    cycles = min(cycles, LONG_REACH_HALBERD_CYCLES)
                }
            }
            AttackKind.Instant -> Unit
        }
    }

    private fun AttackPrepare.changeSaving() {
        saveChance += player.vars["varbit.talent_regen_ammo_chance"]
        specialSaveChance += player.vars["varbit.talent_spec_for_free"]
    }

    private fun DamageRoll.changeMelee() {
        val vars = player.vars
        val distance = player.distanceTo(target)
        val perStep = vars["varbit.talent_percentage_melee_maxhit_distance"]
        val percent =
            vars["varbit.talent_percentage_melee_damage"] +
                perStep * (1 + distance / MAX_HIT_DISTANCE_STEP)
        maxHit = addPercent(maxHit, percent)

        val minPerTile = vars["varbit.talent_distance_melee_minhit"]
        minHit += minPerTile * max(1, distance)
    }

    private fun DamageRoll.changeRanged() {
        val vars = player.vars
        maxHit = addPercent(maxHit, vars["varbit.talent_percentage_ranged_damage"])
        if (hasSlowCrossbow(player)) {
            maxHit = addPercent(maxHit, SLOW_CROSSBOW_DAMAGE)
        }
        val weapon = getOrNull(player.righthand) ?: return
        if (vars["varbit.talent_crossbow_max_hit"] > 0 && CombatPacts.isCrossbow(weapon)) {
            damage = maxHit
        }
    }

    private fun DamageRoll.changeMagic() {
        val vars = player.vars
        if (spell == null) {
            val weapon = getOrNull(player.righthand) ?: return
            val fastStaff = vars["varbit.talent_magic_attack_speed_powered"] > 0
            if (fastStaff && !CombatPacts.isTwoHanded(weapon)) {
                maxHit = max(0, maxHit - FAST_STAFF_MAX_HIT_PENALTY)
            }
            return
        }
        when (player.pactElement(spell)) {
            PactElement.Air -> {
                val prayers = vars["varbit.prayer_allactive"].countOneBits()
                val perPrayer = vars["varbit.talent_air_spell_damage_active_prayers"]
                maxHit = addPercent(maxHit, perPrayer * prayers)
                if (rolls(airMaxHitChance())) {
                    damage = maxHit
                }
            }
            PactElement.Water ->
                if (vars["varbit.talent_water_spell_damage_high_hp"] > 0) {
                    val base = max(1, player.baseHitpointsLvl)
                    val percent = WATER_FULL_HEALTH_DAMAGE * min(player.hitpoints, base) / base
                    maxHit = addPercent(maxHit, percent)
                }
            PactElement.Earth -> {
                val defencePerDamage = vars["varbit.talent_earth_scale_defence_stat"]
                if (defencePerDamage > 0) {
                    val extra = player.defenceLvl / defencePerDamage
                    minHit += extra
                    maxHit += extra
                }
            }
            PactElement.Fire,
            null -> Unit
        }
    }

    private fun DamageRoll.airMaxHitChance(): Int {
        if (player.vars["varbit.talent_air_spell_max_hit_prayer_bonus"] == 0) {
            return 0
        }
        val chance = max(0, bonuses.prayerBonus(player))
        val weak = (target as? Npc)?.isWeakToAir() == true
        return if (weak) chance * 2 else chance
    }

    private fun rolls(percent: Int): Boolean =
        percent > 0 && random.of(maxExclusive = 100) < percent

    private companion object {
        const val STYLE_NODE_ACCURACY = 10
        const val MAX_ACCURACY_CHANCE = 5
        const val MIN_SPELL_CYCLES = 2
        const val SLOW_CROSSBOW_CYCLES = 2
        const val SLOW_CROSSBOW_DAMAGE = 70
        const val FAST_STAFF_MAX_HIT_PENALTY = 8
        const val WATER_FULL_HEALTH_DAMAGE = 20
        const val MAX_HIT_DISTANCE_STEP = 3
        const val LONG_REACH_FROM = 4
        const val LONG_REACH = 7
        const val LONG_REACH_HALBERD_CYCLES = 5

        fun addPercent(value: Int, percent: Int): Int =
            (value * (100L + percent) / 100).toInt()

        fun Npc.isWeakToAir(): Boolean =
            visType.param(params.elemental_weakness_percent) > 0 &&
                visType.param(params.elemental_weakness_type) == constants.elemental_weakness_wind

        fun hasSlowCrossbow(player: Player): Boolean {
            if (player.vars["varbit.talent_crossbow_slow_big_hits"] == 0) {
                return false
            }
            return getOrNull(player.righthand)?.let(CombatPacts::isCrossbow) == true
        }
    }
}

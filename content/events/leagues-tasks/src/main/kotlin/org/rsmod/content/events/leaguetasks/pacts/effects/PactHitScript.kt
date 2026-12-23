package org.rsmod.content.events.leaguetasks.pacts.effects

import jakarta.inject.Inject
import kotlin.math.max
import kotlin.math.min
import org.rsmod.api.player.bonus.CombatPacts
import org.rsmod.api.player.events.AttackKind
import org.rsmod.api.player.events.PlayerAttackEvents.AttackPrepare
import org.rsmod.api.player.events.PlayerAttackEvents.AttackResult
import org.rsmod.api.player.events.PlayerAttackEvents.DamageRoll
import org.rsmod.api.player.events.PlayerHitEvents
import org.rsmod.api.player.righthand
import org.rsmod.api.player.stat.baseHitpointsLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.player.stat.statSub
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerAttackPrepare
import org.rsmod.api.script.onPlayerAttackResult
import org.rsmod.api.script.onPlayerDamageRoll
import org.rsmod.api.specials.energy.SpecialAttackEnergy
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.HitType
import org.rsmod.game.queue.WorldQueueList
import org.rsmod.game.type.getOrNull
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Demonic Pacts that build up between hits, or give something back for landing one. */
class PactHitScript
@Inject
constructor(
    private val random: GameRandom,
    private val energy: SpecialAttackEnergy,
    private val worldQueues: WorldQueueList,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private var Player.nextSpellDamage by intVarBit("varbit.league_pact_next_spell_damage")
    private var Player.burnedDamage by intVarBit("varbit.league_pact_burned_health_damage")
    private var Player.lastMaxHitStyle by
        intVarBit("varbit.talent_max_hit_style_swap_last_maxhit_style")
    private var Player.bowMinStacks by intVarBit("varbit.talent_bow_min_hit_stacks")
    private var Player.bowMaxStacks by intVarBit("varbit.talent_bow_max_hit_stacks")

    override fun ScriptContext.startup() {
        onPlayerAttackPrepare { burnHealth() }
        onPlayerDamageRoll {
            if (!missed) {
                spendOverheal()
                addBowStacks()
                addSpellDamage()
                addStyleSwap()
            }
        }
        onPlayerAttackResult {
            player.burnedDamage = 0
            restoreEnergy()
            healFromMelee()
            healFromWater()
            weakenWithEarth()
            buildBowStacks()
            rememberMaxHit()
        }
        onEvent<PlayerHitEvents.Impact> {
            if (hit.damage > 0) {
                player.bowMinStacks /= 2
                player.bowMaxStacks /= 2
            }
        }
    }

    private fun AttackPrepare.burnHealth() {
        player.burnedDamage = 0
        val fire = player.pactElement(spell) == PactElement.Fire
        if (!fire || player.vars["varbit.talent_fire_hp_consume_for_damage"] == 0) {
            return
        }
        val burned = min(player.baseHitpointsLvl * BURN_HEALTH_PERCENT / 100, player.hitpoints - 1)
        if (burned > 0) {
            player.statSub("stat.hitpoints", burned, percent = 0)
            player.burnedDamage = burned * 2
        }
    }

    private fun DamageRoll.spendOverheal() {
        if (type != HitType.Melee || player.vars["varbit.talent_overheal_consumption_boost"] == 0) {
            return
        }
        if (player.hitpoints >= player.baseHitpointsLvl + OVERHEAL_COST) {
            player.statSub("stat.hitpoints", OVERHEAL_COST, percent = 0)
            minHit += OVERHEAL_COST
        }
    }

    private fun DamageRoll.addBowStacks() {
        if (type != HitType.Ranged || !player.hasBow()) {
            return
        }
        val cap = maxHit * BOW_STACK_PERCENT / 100
        if (player.vars["varbit.talent_bow_min_hit_stacking_increase"] > 0) {
            minHit += min(cap, player.bowMinStacks)
        }
        if (player.vars["varbit.talent_bow_max_hit_stacking_increase"] > 0) {
            maxHit += min(cap, player.bowMaxStacks)
        }
    }

    private fun DamageRoll.addSpellDamage() {
        if (spell == null) {
            return
        }
        val extra = player.nextSpellDamage + player.burnedDamage
        minHit += extra
        maxHit += extra
        damage = damage?.plus(extra)
        player.nextSpellDamage = 0
    }

    private fun DamageRoll.addStyleSwap() {
        val style = type.pactStyle()
        val last = player.lastMaxHitStyle
        if (style == 0 || last == 0 || last == style) {
            return
        }
        player.lastMaxHitStyle = 0
        minHit += minHit * STYLE_SWAP_PERCENT / 100
        maxHit += maxHit * STYLE_SWAP_PERCENT / 100
        damage = damage?.let { it + it * STYLE_SWAP_PERCENT / 100 }
    }

    private fun AttackResult.restoreEnergy() {
        val perHit = player.vars["varbit.talent_hit_restore_spec_energy"]
        if (kind == AttackKind.Melee && perHit > 0) {
            val hits = rolls.count { it.damage > 0 }
            energy.addSpecialEnergy(player, hits * perHit * ENERGY_PER_PERCENT)
        }
        val target = target ?: return
        val fromDistance = player.vars["varbit.talent_restore_sa_energy_from_distance"] > 0
        if (fromDistance && player.distanceTo(target) >= ENERGY_DISTANCE) {
            energy.addSpecialEnergy(player, DISTANCE_ENERGY_PERCENT * ENERGY_PER_PERCENT)
        }
    }

    private fun AttackResult.healFromMelee() {
        val target = target ?: return
        val chance = player.vars["varbit.talent_melee_distance_healing_chance"]
        if (kind == AttackKind.Melee && random.of(maxExclusive = 100) < chance) {
            player.pactHeal(player.distanceTo(target))
        }
    }

    private fun AttackResult.healFromWater() {
        val water = player.pactElement(spell) == PactElement.Water
        if (!water || player.vars["varbit.talent_water_spell_bouce_heal"] == 0) {
            return
        }
        for (landed in hits) {
            val amount = landed.hit.damage * WATER_HEAL_PERCENT / 100
            worldQueues.add(max(1, landed.delay)) { player.pactHeal(amount) }
        }
    }

    private fun AttackResult.weakenWithEarth() {
        val earth = player.pactElement(spell) == PactElement.Earth
        if (!earth || player.vars["varbit.talent_earth_reduce_defence"] == 0) {
            return
        }
        for (npc in rolls.filter { it.success }.mapNotNull { it.target as? Npc }.distinct()) {
            npc.defenceLvl = max(0, npc.defenceLvl - EARTH_DRAIN)
            npc.vars[MAGIC_DEFENCE_DRAIN] = npc.vars[MAGIC_DEFENCE_DRAIN] + EARTH_DRAIN
        }
    }

    private fun AttackResult.buildBowStacks() {
        if (kind != AttackKind.Ranged || !player.hasBow()) {
            return
        }
        val hits = rolls.count { it.damage > 0 }
        if (hits == 0) {
            return
        }
        if (player.vars["varbit.talent_bow_min_hit_stacking_increase"] > 0) {
            player.bowMinStacks = min(MAX_BOW_STACKS, player.bowMinStacks + hits)
        }
        if (player.vars["varbit.talent_bow_max_hit_stacking_increase"] > 0) {
            player.bowMaxStacks = min(MAX_BOW_STACKS, player.bowMaxStacks + hits)
        }
    }

    private fun AttackResult.rememberMaxHit() {
        val target = target ?: return
        if (player.vars["varbit.talent_max_hit_style_swap"] == 0) {
            return
        }
        if (player.distanceTo(target) < STYLE_SWAP_DISTANCE) {
            return
        }
        val max = rolls.firstOrNull { it.success && it.damage > 0 && it.damage >= it.maxHit }
        if (max != null) {
            player.lastMaxHitStyle = max.type.pactStyle()
        }
    }

    private fun Player.hasBow(): Boolean =
        getOrNull(righthand)?.let { CombatPacts.isBow(this, it) } == true

    private fun HitType.pactStyle(): Int =
        when (this) {
            HitType.Melee -> 1
            HitType.Ranged -> 2
            HitType.Magic -> 3
            else -> 0
        }

    private companion object {
        const val MAGIC_DEFENCE_DRAIN = "varn.magic_defence_drain"
        const val BURN_HEALTH_PERCENT = 6
        const val OVERHEAL_COST = 5
        const val BOW_STACK_PERCENT = 15
        const val MAX_BOW_STACKS = 127
        const val STYLE_SWAP_PERCENT = 25
        const val STYLE_SWAP_DISTANCE = 3
        const val ENERGY_PER_PERCENT = 10
        const val ENERGY_DISTANCE = 2
        const val DISTANCE_ENERGY_PERCENT = 2
        const val WATER_HEAL_PERCENT = 60
        const val EARTH_DRAIN = 2
    }
}

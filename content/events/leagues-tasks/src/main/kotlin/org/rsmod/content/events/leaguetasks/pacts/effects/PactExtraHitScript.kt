package org.rsmod.content.events.leaguetasks.pacts.effects

import dev.openrune.types.aconverted.SpotanimType
import dev.openrune.util.Wearpos
import jakarta.inject.Inject
import kotlin.math.max
import kotlin.math.min
import org.rsmod.api.combat.commons.styles.MeleeAttackStyle
import org.rsmod.api.combat.commons.styles.RangedAttackStyle
import org.rsmod.api.combat.commons.types.MeleeAttackType
import org.rsmod.api.combat.commons.types.RangedAttackType
import org.rsmod.api.combat.manager.PlayerAttackManager
import org.rsmod.api.combat.weapon.styles.AttackStyles
import org.rsmod.api.combat.weapon.types.AttackTypes
import org.rsmod.api.mechanics.burn.Burn
import org.rsmod.api.player.bonus.CombatPacts
import org.rsmod.api.player.events.AttackKind
import org.rsmod.api.player.events.PlayerAttackEvents.AttackResult
import org.rsmod.api.player.events.ResourceKind
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onPlayerAttackResult
import org.rsmod.content.events.leaguetasks.LeagueNearbyTargets
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.HitOrigin
import org.rsmod.game.hit.HitType
import org.rsmod.game.hit.withHitOrigin
import org.rsmod.game.inv.InvObj
import org.rsmod.game.type.getOrNull
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Demonic Pacts that add hits after an attack. None of them work against players. The attack's
 * record is already closed here, so these hits never start another [AttackResult].
 */
class PactExtraHitScript
@Inject
constructor(
    private val random: GameRandom,
    private val manager: PlayerAttackManager,
    private val styles: AttackStyles,
    private val types: AttackTypes,
    private val nearby: LeagueNearbyTargets,
    private val burn: Burn,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onPlayerAttackResult {
            val npc = target as? Npc ?: return@onPlayerAttackResult
            if (special) {
                return@onPlayerAttackResult
            }
            player.withHitOrigin(PactHit) {
                when (kind) {
                    AttackKind.Melee -> afterMelee(npc)
                    AttackKind.Ranged -> afterRanged(npc)
                    AttackKind.Spell -> afterSpell(npc)
                    else -> Unit
                }
            }
        }
    }

    private fun AttackResult.afterMelee(npc: Npc) {
        val weapon = weapon ?: return
        if (CombatPacts.isHeavy(weapon)) {
            blindbag(npc)
        } else if (player.vars["varbit.talent_light_weapon_doublehit"] > 0) {
            lightDoubleHit(npc)
        }
        val echoes = player.vars["varbit.talent_2h_melee_echos"] > 0
        if (echoes && CombatPacts.isTwoHanded(weapon) && rolls.any { it.success }) {
            if (rolls(TWO_HANDED_ECHO_CHANCE)) {
                echo(npc, HitType.Melee, everyWeapon = true)
            }
        }
    }

    private fun AttackResult.lightDoubleHit(npc: Npc) {
        val type = types.get(player)?.let(MeleeAttackType::from)
        val style =
            styles.get(player)?.let(MeleeAttackStyle::from)
        val base = manager.calculateMeleeMaxHit(player, npc, type, style, multiplier = 1.0)
        val maxHit = max(1, base * LIGHT_EXTRA_HIT_PERCENT / 100)
        val hit = manager.rollMeleeAccuracy(player, npc, type, style, type, multiplier = 1.0)
        val damage = if (hit) random.of(1..maxHit) else 0
        manager.queueMeleeHit(player, npc, damage)
    }

    private fun AttackResult.blindbag(npc: Npc) {
        val base = player.vars["varbit.talent_free_random_weapon_attack_chance"]
        if (base == 0) {
            return
        }
        val bag = player.inv.filterNotNull().filter { player.isHeavyMelee(it) }.distinctBy { it.id }
        if (bag.isEmpty()) {
            return
        }
        val uniqueBonus = min(MAX_BLINDBAG_BONUS, bag.size * BLINDBAG_BONUS_PER_WEAPON)
        val extraChance =
            if (player.vars["varbit.talent_unique_blindbag_chance"] > 0) uniqueBonus else 0
        val perWeaponDamage = player.vars["varbit.talent_unique_blindbag_damage"]
        val extraDamage = min(MAX_BLINDBAG_BONUS, bag.size * perWeaponDamage)
        var attacks = 0
        while (attacks < MAX_BLINDBAG_ATTACKS && rolls(base + extraChance)) {
            attacks++
            val weapon = bag[random.of(maxExclusive = bag.size)]
            player.withWeapon(weapon) { blindbagHit(npc, 1.0 + extraDamage / 100.0) }
        }
    }

    private fun AttackResult.blindbagHit(npc: Npc, multiplier: Double) {
        val type = types.get(player)?.let(MeleeAttackType::from)
        val style =
            styles.get(player)?.let(MeleeAttackStyle::from)
        val hit = manager.rollMeleeAccuracy(player, npc, type, style, type, multiplier = 1.0)
        val damage =
            if (hit) manager.rollMeleeMaxHit(player, npc, type, style, multiplier) else 0
        manager.queueMeleeHit(player, npc, damage)
    }

    private fun AttackResult.afterRanged(npc: Npc) {
        val weapon = weapon ?: return
        if (resources.any { it.saved && it.kind == ResourceKind.Ammo }) {
            val crossbow = CombatPacts.isCrossbow(weapon)
            val chance =
                player.vars["varbit.talent_ranged_regen_echo_chance"] +
                    if (crossbow) player.vars["varbit.talent_crossbow_echo_reproc_chance"] else 0
            if (rolls(chance)) {
                echo(npc, HitType.Ranged, everyWeapon = false)
                chainEchoes(npc, chance / 2)
            }
        }
        val multi = player.vars["varbit.talent_thrown_weapon_multi"] > 0
        if (multi && CombatPacts.isThrown(player, weapon)) {
            val other = nearby.find(player, npc, NEARBY_RADIUS).firstOrNull { it != npc } ?: return
            val (hit, damage) = rollEchoDamage(other, HitType.Ranged, neverMiss = false)
            queueRanged(other, if (hit) damage else 0)
        }
    }

    private fun AttackResult.chainEchoes(npc: Npc, chance: Int) {
        if (player.vars["varbit.talent_ranged_echo_cyclical"] == 0) {
            return
        }
        var echoes = 0
        while (echoes < MAX_CHAINED_ECHOES && rolls(chance)) {
            echoes++
            echo(npc, HitType.Ranged, everyWeapon = false)
        }
    }

    private fun AttackResult.echo(npc: Npc, rollType: HitType, everyWeapon: Boolean) {
        val weapon = weapon ?: return
        val vars = player.vars
        val bow = everyWeapon || CombatPacts.isBow(player, weapon)
        val thrown = everyWeapon || CombatPacts.isThrown(player, weapon)
        val neverMiss = bow && vars["varbit.talent_bow_echo_pass_accuracy"] > 0
        val (hit, damage) = rollEchoDamage(npc, rollType, neverMiss)
        val maxed = thrown && rolls(vars["varbit.talent_thrown_maxhit_echoes"])
        queueRanged(npc, if (hit) if (maxed) echoMaxHit(npc, rollType) else damage else 0)
    }

    private fun AttackResult.rollEchoDamage(
        npc: Npc,
        rollType: HitType,
        neverMiss: Boolean,
    ): Pair<Boolean, Int> {
        val type = types.get(player)
        val style = styles.get(player)
        if (rollType == HitType.Melee) {
            val meleeType = type?.let(MeleeAttackType::from)
            val meleeStyle = style?.let(MeleeAttackStyle::from)
            val hit =
                neverMiss ||
                    manager.rollMeleeAccuracy(player, npc, meleeType, meleeStyle, meleeType, 1.0)
            val damage =
                if (hit) manager.rollMeleeMaxHit(player, npc, meleeType, meleeStyle, 1.0) else 0
            return hit to damage
        }
        val rangedType = type?.let(RangedAttackType::from)
        val rangedStyle = style?.let(RangedAttackStyle::from)
        val hit =
            neverMiss ||
                manager.rollRangedAccuracy(player, npc, rangedType, rangedStyle, rangedType, 1.0)
        val damage =
            if (hit) manager.rollRangedMaxHit(player, npc, rangedType, rangedStyle, 1.0, 0) else 0
        return hit to damage
    }

    private fun AttackResult.echoMaxHit(npc: Npc, rollType: HitType): Int {
        val type = types.get(player)
        val style = styles.get(player)
        return if (rollType == HitType.Melee) {
            manager.calculateMeleeMaxHit(
                source = player,
                target = npc,
                attackType = type?.let(MeleeAttackType::from),
                attackStyle = style?.let(MeleeAttackStyle::from),
                multiplier = 1.0,
            )
        } else {
            manager.calculateRangedMaxHit(
                source = player,
                target = npc,
                attackType = type?.let(RangedAttackType::from),
                attackStyle =
                    style?.let(RangedAttackStyle::from),
                multiplier = 1.0,
                boltSpecDamage = 0,
            )
        }
    }

    private fun AttackResult.queueRanged(npc: Npc, damage: Int) {
        val fired = projectile
        if (fired == null) {
            manager.queueRangedHit(player, npc, null, damage, clientDelay = 0, hitDelay = 1)
            return
        }
        val flight = manager.spawnProjectile(player, npc, SpotanimType(fired.spotanim), fired.projanim)
        val (serverDelay, clientDelay) = flight.durations
        manager.queueRangedHit(player, npc, null, damage, clientDelay, serverDelay)
    }

    /** A bounce repeats the damage of the hit it came from. */
    private fun AttackResult.afterSpell(npc: Npc) {
        val fire = player.pactElement(spell) == PactElement.Fire
        if (!fire || player.vars["varbit.talent_fire_spell_burn_bounce"] == 0) {
            return
        }
        val landed = hits.firstOrNull { it.target == npc && it.hit.damage > 0 } ?: return
        val struck = hits.mapTo(HashSet()) { it.target }
        burn.inflict(npc)
        val bounces =
            nearby.find(player, npc, NEARBY_RADIUS).filter { it !in struck }.take(MAX_FIRE_BOUNCES)
        for (other in bounces) {
            burn.inflict(other)
            manager.queueMagicHit(
                source = player,
                target = other,
                spell = spell,
                damage = landed.hit.damage,
                clientDelay = 0,
                hitDelay = landed.delay + 1,
            )
        }
    }

    private fun Player.isHeavyMelee(obj: InvObj): Boolean {
        val type = getOrNull(obj) ?: return false
        if (type.wearpos1 != Wearpos.RightHand.slot || !CombatPacts.isHeavy(type)) {
            return false
        }
        return withWeapon(obj) { styles.get(this)?.let { !it.isRanged && !it.isMagic } == true }
    }

    /**
     * Rolls as if [weapon] were worn. It writes the backing array, not the inventory, so nothing is
     * sent to the client, and no item moves: the real weapon is back before this returns.
     */
    private inline fun <T> Player.withWeapon(weapon: InvObj, action: () -> T): T {
        val slot = Wearpos.RightHand.slot
        val worn = worn.objs
        val actual = worn[slot]
        worn[slot] = weapon
        try {
            return action()
        } finally {
            worn[slot] = actual
        }
    }

    private fun rolls(percent: Int): Boolean =
        percent > 0 && random.of(maxExclusive = 100) < percent

    private object PactHit : HitOrigin

    private companion object {
        const val TWO_HANDED_ECHO_CHANCE = 5
        const val LIGHT_EXTRA_HIT_PERCENT = 40
        const val MAX_BLINDBAG_BONUS = 10
        const val BLINDBAG_BONUS_PER_WEAPON = 2
        const val MAX_BLINDBAG_ATTACKS = 10
        const val MAX_CHAINED_ECHOES = 4
        const val NEARBY_RADIUS = 3
        const val MAX_FIRE_BOUNCES = 2
    }
}

package org.rsmod.api.player.bonus

import dev.openrune.types.ItemServerType
import dev.openrune.util.Wearpos
import kotlin.math.abs
import kotlin.math.max
import org.rsmod.api.player.lefthand
import org.rsmod.api.player.righthand
import org.rsmod.api.player.stat.baseHitpointsLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.player.stat.strengthLvl
import org.rsmod.api.player.worn.EquipmentChecks
import org.rsmod.game.entity.Player
import org.rsmod.game.type.getOrNull

/**
 * The Demonic Pacts (`dbtable.talent_tree`) that change worn bonuses and prayers, plus how pacts
 * sort weapons. Unlocked nodes add up in `varbit.talent_*`, so all of it is inert at 0. The rest of
 * the pacts run on attack events in the leagues module.
 */
public object CombatPacts {
    private const val HEAVY_WEAPON_GRAMS = 1000
    private const val OFFHAND_STRENGTH = 5
    private const val OFFHAND_MAGIC_DAMAGE = 20
    private const val THROWN_MELEE_STRENGTH_PERCENT = 80
    private const val RANGED_PRAYER_BONUS = 1.3

    internal class Worn(
        val meleeStrength: Int,
        val rangedStrength: Int,
        val magicDamage: Int,
        val rangedAccuracy: Int,
    )

    internal fun worn(player: Player, meleeStrength: Int, prayerBonus: Int): Worn {
        val vars = player.vars
        val weapon = getOrNull(player.righthand)

        var melee = 0
        var ranged = 0
        var magic = vars["varbit.talent_percentage_magic_damage"] * 10

        if (vars["varbit.talent_offhand_stat_boost"] > 0 && player.lefthand != null) {
            melee += OFFHAND_STRENGTH
            ranged += OFFHAND_STRENGTH
            magic += OFFHAND_MAGIC_DAMAGE
        }

        if (vars["varbit.talent_melee_strength_prayer_bonus"] > 0) {
            melee += max(0, prayerBonus) / 2
        }

        val lightOrOneHanded = weapon != null && (!isHeavy(weapon) || !isTwoHanded(weapon))
        if (vars["varbit.talent_multi_hit_str_increase"] > 0 && lightOrOneHanded) {
            melee += player.strengthLvl / 5
        }

        if (vars["varbit.talent_ranged_strength_hp_difference"] > 0) {
            ranged += abs(player.baseHitpointsLvl - player.hitpoints) / 10
        }

        val thrown = isThrown(player, weapon)
        if (thrown && vars["varbit.talent_thrown_weapon_melee_str_scale"] > 0) {
            ranged += (meleeStrength + melee) * THROWN_MELEE_STRENGTH_PERCENT / 100
        }

        val accuracy = if (thrown) vars["varbit.talent_thrown_weapon_accuracy"] else 0
        return Worn(melee, ranged, magic, accuracy)
    }

    /** Scales the part of a ranged prayer's multiplier above 1. */
    public fun modifyRangedPrayer(buffed: Boolean, multiplier: Double): Double =
        if (buffed) 1.0 + (multiplier - 1.0) * RANGED_PRAYER_BONUS else multiplier

    public fun isHeavy(weapon: ItemServerType): Boolean = weapon.weight >= HEAVY_WEAPON_GRAMS

    public fun isTwoHanded(weapon: ItemServerType): Boolean =
        weapon.wearpos2 == Wearpos.LeftHand.slot || weapon.wearpos3 == Wearpos.LeftHand.slot

    public fun isCrossbow(weapon: ItemServerType): Boolean =
        weapon.isCategoryType("category.crossbow") || weapon.isCategoryType("category.ballista")

    public fun isShield(offhand: ItemServerType): Boolean =
        offhand.isCategoryType("category.shield") ||
            offhand.isCategoryType("category.crystal_shield")

    /** The Eclipse atlatl is in the bow category but counts as a thrown weapon for pacts. */
    public fun isBow(player: Player, weapon: ItemServerType): Boolean =
        !EquipmentChecks.isEclipseAtlatl(player.righthand) &&
            (weapon.isCategoryType("category.bow") || weapon.isCategoryType("category.chargebow"))

    public fun isThrown(player: Player, weapon: ItemServerType?): Boolean =
        weapon != null &&
            (weapon.isCategoryType("category.throwing_weapon") ||
                EquipmentChecks.isEclipseAtlatl(player.righthand))
}

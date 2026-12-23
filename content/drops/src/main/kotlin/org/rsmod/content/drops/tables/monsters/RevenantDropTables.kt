package org.rsmod.content.drops.tables.monsters

import dtx.core.RollResult
import dtx.core.Rollable
import dtx.core.singleRollable
import dtx.rs.RSDropTable
import dtx.rs.npcs
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random
import org.rsmod.api.droptable.DropRollItem
import org.rsmod.api.droptable.RegisterDropTable
import org.rsmod.api.droptable.rsPlayerGuaranteedTable
import org.rsmod.api.droptable.rsPlayerTertiaryTable
import org.rsmod.api.droptable.rsPlayerWeightedTable
import org.rsmod.api.table.slayer.SlayerTaskRow
import org.rsmod.content.drops.shouldDropLootingBag
import org.rsmod.content.drops.tables.shared.isSkulled
import org.rsmod.content.drops.tables.shared.revenantArtefacts
import org.rsmod.content.drops.tables.shared.revenantBlightedSupplies
import org.rsmod.content.drops.tables.shared.revenantSupplies
import org.rsmod.content.drops.tables.shared.revenantUniques
import org.rsmod.content.drops.wildernessSlayerRolls
import org.rsmod.game.entity.Player

@field:RegisterDropTable
@JvmField
public val revenantImpDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Imp Drops", "npc.wild_cave_imp", 7, "obj.champions_challenge_imp")

@field:RegisterDropTable
@JvmField
public val revenantGoblinDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable(
        "Revenant Goblin Drops",
        "npc.wild_cave_goblin",
        15,
        "obj.champions_challenge_goblin",
    )

@field:RegisterDropTable
@JvmField
public val revenantPyrefiendDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Pyrefiend Drops", "npc.wild_cave_pyrefiend", 52)

@field:RegisterDropTable
@JvmField
public val revenantHobgoblinDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable(
        "Revenant Hobgoblin Drops",
        "npc.wild_cave_hobgoblin",
        60,
        "obj.champions_challenge_hobgoblin",
    )

@field:RegisterDropTable
@JvmField
public val revenantCyclopsDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Cyclops Drops", "npc.wild_cave_cyclops", 82)

@field:RegisterDropTable
@JvmField
public val revenantHellhoundDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Hellhound Drops", "npc.wild_cave_hellhound", 90)

@field:RegisterDropTable
@JvmField
public val revenantDemonDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Demon Drops", "npc.wild_cave_demon", 98)

@field:RegisterDropTable
@JvmField
public val revenantOrkDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Ork Drops", "npc.wild_cave_ork", 105)

@field:RegisterDropTable
@JvmField
public val revenantDarkBeastDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Dark Beast Drops", "npc.wild_cave_darkbeast", 120)

@field:RegisterDropTable
@JvmField
public val revenantKnightDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Knight Drops", "npc.wild_cave_knight", 126)

@field:RegisterDropTable
@JvmField
public val revenantDragonDropTable: RSDropTable<Player, DropRollItem> =
    revenantDropTable("Revenant Dragon Drops", "npc.wild_cave_dragon", 135)

/** Slots of a revenant's main roll: one artefact slot, then supplies, then coins for the rest. */
internal data class RevenantSlots(val total: Int, val supplies: Int, val coins: Int)

internal fun revenantSlots(combatLevel: Int): RevenantSlots {
    val total = 2200 / wholeRoot(combatLevel)
    val valuable = min(total, 15 + (combatLevel + 60) * (combatLevel + 60) / 200)
    return RevenantSlots(total, supplies = valuable - 1, coins = total - valuable)
}

internal data class RevenantUniqueRate(val numerator: Int, val denominator: Int)

internal fun revenantUniqueRate(combatLevel: Int, skulled: Boolean, onTask: Boolean) =
    RevenantUniqueRate(
        numerator = if (onTask) 15 else 3,
        denominator = revenantSlots(combatLevel).total * if (skulled) 44 else 80,
    )

private fun wholeRoot(combatLevel: Int): Int = sqrt(combatLevel.toDouble()).toInt()

private fun revenantDropTable(
    name: String,
    npc: String,
    combatLevel: Int,
    championScroll: String? = null,
): RSDropTable<Player, DropRollItem> {
    val slots = revenantSlots(combatLevel)
    val etherRolls = (1..wholeRoot(combatLevel) + 1).map { it * 2 }
    return RSDropTable(
        tableIdentifier = name,
        npcs = npcs(npc),
        guaranteed = rsPlayerGuaranteedTable {
            add(
                DropRollItem(
                    "obj.wild_cave_shard",
                    etherRolls.first()..etherRolls.last(),
                    countChoices = etherRolls,
                )
            )
        },
        mainTable = rsPlayerWeightedTable(total = slots.total) {
            name(name)
            1 weight revenantArtefacts
            slots.supplies weight revenantSupplies
            if (slots.coins > 0) {
                slots.coins weight "obj.coins" count 1..1 + 25 * wholeRoot(combatLevel)
            }
            1 outOf 1 separate revenantUniqueRoll(combatLevel)
            100 outOf 250 - combatLevel separate revenantBlightedSupplies
        },
        tertiaries = rsPlayerTertiaryTable {
            1 outOf lootingBagDenominator(combatLevel) weight "obj.looting_bag" count 1 condition {
                it.shouldDropLootingBag()
            }
            if (championScroll != null) {
                1 outOf 5000 weight championScroll count 1
            }
            wildernessSlayerRolls()
        },
    )
}

private fun lootingBagDenominator(combatLevel: Int): Int =
    when {
        combatLevel < 10 -> 15
        combatLevel > 50 -> 3
        else -> 150 / combatLevel
    }

private fun revenantUniqueRoll(combatLevel: Int): Rollable<Player, DropRollItem> = singleRollable {
    selectResult { player, args ->
        val rate = revenantUniqueRate(combatLevel, player.isSkulled, player.isOnRevenantTask)
        if (Random.nextInt(rate.denominator) < rate.numerator) {
            revenantUniques.roll(player, args)
        } else {
            RollResult.Nothing()
        }
    }
}

private val Player.isOnRevenantTask: Boolean
    get() = vars["varp.slayer_count"] > 0 && vars["varp.slayer_target"] == revenantTaskId

private val revenantTaskId: Int by lazy { SlayerTaskRow.getRow("dbrow.slayer_target_revenants").id }

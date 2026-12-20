package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Singleton
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.table.FiremakingLogsRow
import org.rsmod.api.table.cooking.CookingFoodsRow
import org.rsmod.api.table.fishing.FishingSpotRow
import org.rsmod.api.table.smithing.SmithingBarsRow
import org.rsmod.game.entity.Player

/**
 * Barbarian Gathering's knapsack: up to [TYPES] kinds of gathered resource, [CAPACITY] in all. The
 * stacks live in permanent varbits because the cache's knapsack inventory is temporary.
 */
@Singleton
class Knapsack {
    data class Stack(val slot: Int, val obj: Int, val count: Int)

    private val storable: Set<Int> by lazy {
        val rawFish = FishingSpotRow.all().mapTo(mutableSetOf()) { it.fish.id }
        buildSet {
            addAll(rawFish)
            CookingFoodsRow.all().filter { it.input.id in rawFish }.mapTo(this) { it.output.id }
            FiremakingLogsRow.all().mapTo(this) { it.input.id }
            for (bar in SmithingBarsRow.all()) {
                add(bar.output.id)
                bar.input.mapTo(this) { it.id }
            }
            EXTRA_STORABLE.mapTo(this) { it.asRSCM(RSCMType.OBJ) }
        }
    }

    fun canStore(obj: Int): Boolean = obj in storable

    fun stacks(player: Player): List<Stack> =
        SLOTS.indices.mapNotNull { slot ->
            val count = player.vars[SLOTS[slot].count]
            if (count > 0) Stack(slot, player.vars[SLOTS[slot].obj], count) else null
        }

    fun total(player: Player): Int = stacks(player).sumOf { it.count }

    /** How many of [obj] fit, up to [count]: 0 when it is not storable or every slot is taken. */
    fun room(player: Player, obj: Int, count: Int): Int {
        if (count <= 0 || !canStore(obj)) {
            return 0
        }
        val stacks = stacks(player)
        if (stacks.none { it.obj == obj } && stacks.size >= TYPES) {
            return 0
        }
        return minOf(count, CAPACITY - stacks.sumOf { it.count }).coerceAtLeast(0)
    }

    /** Stores [count] of [obj]. Callers must first check [room] covers the whole [count]. */
    fun add(player: Player, obj: Int, count: Int) {
        require(room(player, obj, count) == count) { "No room for $count of obj $obj." }
        val slot =
            stacks(player).firstOrNull { it.obj == obj }?.slot
                ?: SLOTS.indices.first { player.vars[SLOTS[it].count] == 0 }
        VarPlayerIntMapSetter.set(player, SLOTS[slot].obj, obj)
        VarPlayerIntMapSetter.set(player, SLOTS[slot].count, player.vars[SLOTS[slot].count] + count)
    }

    /** Takes up to [count] from [slot] and returns how many were taken. */
    fun remove(player: Player, slot: Int, count: Int): Int {
        val held = player.vars[SLOTS[slot].count]
        val taken = minOf(held, count).coerceAtLeast(0)
        VarPlayerIntMapSetter.set(player, SLOTS[slot].count, held - taken)
        if (held - taken == 0) {
            VarPlayerIntMapSetter.set(player, SLOTS[slot].obj, 0)
        }
        return taken
    }

    private class Slot(val obj: String, val count: String)

    companion object {
        const val CAPACITY = 140
        const val TYPES = 3

        private val EXTRA_STORABLE = listOf("obj.clay", "obj.blankrune_high")

        private val SLOTS =
            listOf(
                Slot("varbit.league_knapsack_obj_1", "varbit.league_knapsack_count_1"),
                Slot("varbit.league_knapsack_obj_2", "varbit.league_knapsack_count_2"),
                Slot("varbit.league_knapsack_obj_3", "varbit.league_knapsack_count_3"),
            )
    }
}

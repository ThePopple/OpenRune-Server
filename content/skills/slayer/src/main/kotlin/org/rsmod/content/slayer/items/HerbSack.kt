package org.rsmod.content.slayer.items

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Singleton
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.table.herblore.HerbloreCleaningRow
import org.rsmod.game.entity.Player

/** The grimy herbs shared by the herb sacks and the forager's pouch, held in permanent varbits. */
@Singleton
class HerbSack {
    data class Herb(val obj: Int, val varbit: String, val cleaning: HerbloreCleaningRow) {
        val level: Int = cleaning.statReq.firstOrNull()?.t1 ?: 1
    }

    val herbs: List<Herb> by lazy {
        val rows = HerbloreCleaningRow.all().associateBy { it.input.id }
        HERBS.map { (obj, varbit) ->
            val id = obj.asRSCM(RSCMType.OBJ)
            Herb(id, varbit, checkNotNull(rows[id]) { "No cleaning row for $obj." })
        }
    }

    private val byObj: Map<Int, Herb> by lazy { herbs.associateBy { it.obj } }

    fun herb(obj: Int): Herb? = byObj[obj]

    fun count(player: Player, herb: Herb): Int = player.vars[herb.varbit]

    fun room(player: Player, herb: Herb, capacity: Int = LARGE_CAPACITY): Int =
        (capacity - count(player, herb)).coerceAtLeast(0)

    fun total(player: Player): Int = herbs.sumOf { count(player, it) }

    /** Stores [count] of [herb]. Callers must first check [room] covers the whole [count]. */
    fun add(player: Player, herb: Herb, count: Int) {
        require(count in 0..room(player, herb)) { "No room for $count of obj ${herb.obj}." }
        VarPlayerIntMapSetter.set(player, herb.varbit, count(player, herb) + count)
    }

    /** Takes up to [count] of [herb] and returns how many were taken. */
    fun remove(player: Player, herb: Herb, count: Int): Int {
        val held = count(player, herb)
        val taken = minOf(held, count).coerceAtLeast(0)
        VarPlayerIntMapSetter.set(player, herb.varbit, held - taken)
        return taken
    }

    fun clear(player: Player) {
        for (herb in herbs) {
            VarPlayerIntMapSetter.set(player, herb.varbit, 0)
        }
    }

    companion object {
        const val CAPACITY = 30
        const val LARGE_CAPACITY = 100

        private val HERBS =
            listOf(
                "obj.unidentified_guam" to "varbit.herb_sack_guam",
                "obj.unidentified_marentill" to "varbit.herb_sack_marentill",
                "obj.unidentified_tarromin" to "varbit.herb_sack_tarromin",
                "obj.unidentified_harralander" to "varbit.herb_sack_harralander",
                "obj.unidentified_ranarr" to "varbit.herb_sack_ranarr",
                "obj.unidentified_toadflax" to "varbit.herb_sack_toadflax",
                "obj.unidentified_irit" to "varbit.herb_sack_irit",
                "obj.unidentified_avantoe" to "varbit.herb_sack_avantoe",
                "obj.unidentified_kwuarm" to "varbit.herb_sack_kwuarm",
                "obj.unidentified_huasca" to "varbit.herb_sack_huasca",
                "obj.unidentified_snapdragon" to "varbit.herb_sack_snapdragon",
                "obj.unidentified_cadantine" to "varbit.herb_sack_cadantine",
                "obj.unidentified_lantadyme" to "varbit.herb_sack_lantadyme",
                "obj.unidentified_dwarf_weed" to "varbit.herb_sack_dwarf_weed",
                "obj.unidentified_torstol" to "varbit.herb_sack_torstol",
            )
    }
}

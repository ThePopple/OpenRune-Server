package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Singleton
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.table.herblore.HerbloreCleaningRow
import org.rsmod.game.entity.Player

/** Friendly Forager's pouch: up to [CAPACITY] of each grimy herb, held in permanent varbits. */
@Singleton
class ForagerPouch {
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

    fun room(player: Player, herb: Herb): Int = CAPACITY - count(player, herb)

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

    companion object {
        const val CAPACITY = 100

        private val HERBS =
            listOf(
                "obj.unidentified_guam" to "varbit.league_forager_pouch_guam",
                "obj.unidentified_marentill" to "varbit.league_forager_pouch_marentill",
                "obj.unidentified_tarromin" to "varbit.league_forager_pouch_tarromin",
                "obj.unidentified_harralander" to "varbit.league_forager_pouch_harralander",
                "obj.unidentified_ranarr" to "varbit.league_forager_pouch_ranarr",
                "obj.unidentified_toadflax" to "varbit.league_forager_pouch_toadflax",
                "obj.unidentified_irit" to "varbit.league_forager_pouch_irit",
                "obj.unidentified_avantoe" to "varbit.league_forager_pouch_avantoe",
                "obj.unidentified_kwuarm" to "varbit.league_forager_pouch_kwuarm",
                "obj.unidentified_huasca" to "varbit.league_forager_pouch_huasca",
                "obj.unidentified_snapdragon" to "varbit.league_forager_pouch_snapdragon",
                "obj.unidentified_cadantine" to "varbit.league_forager_pouch_cadantine",
                "obj.unidentified_lantadyme" to "varbit.league_forager_pouch_lantadyme",
                "obj.unidentified_dwarf_weed" to "varbit.league_forager_pouch_dwarf_weed",
                "obj.unidentified_torstol" to "varbit.league_forager_pouch_torstol",
            )
    }
}

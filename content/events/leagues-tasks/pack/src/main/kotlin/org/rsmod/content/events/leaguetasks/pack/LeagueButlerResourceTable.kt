package org.rsmod.content.events.leaguetasks.pack

import dev.openrune.definition.dbtables.DBTableBuilder
import dev.openrune.definition.dbtables.dbTable
import dev.openrune.definition.util.VarType

/** What the Butler's Bell butler brings back, by the action id in `dbtable.butlers_bell_actions`. */
object LeagueButlerResourceTable {
    const val ACTION = 0
    const val RAW = 1
    const val PROCESSED = 2
    const val WEIGHT = 3

    private const val WOOD = 1
    private const val ORE = 2
    private const val FISH = 3
    private const val HERBS = 4
    private const val FLAX = 5

    fun resources() =
        dbTable("dbtable.league_butler_resource", serverOnly = true) {
            column("action", ACTION, VarType.INT)
            column("raw", RAW, VarType.OBJ)
            column("processed", PROCESSED, VarType.OBJ)
            column("weight", WEIGHT, VarType.INT)

            val rows = ResourceRows(this)
            rows.resource(WOOD, "obj.logs", "obj.woodplank", 20)
            rows.resource(WOOD, "obj.oak_logs", "obj.plank_oak", 30)
            rows.resource(WOOD, "obj.teak_logs", "obj.plank_teak", 40)
            rows.resource(WOOD, "obj.mahogany_logs", "obj.plank_mahogany", 10)

            rows.resource(ORE, "obj.clay", "obj.softclay", 6)
            rows.resource(ORE, "obj.iron_ore", "obj.steel_bar", 50)
            rows.resource(ORE, "obj.mithril_ore", "obj.mithril_bar", 30)
            rows.resource(ORE, "obj.adamantite_ore", "obj.adamantite_bar", 10)
            rows.resource(ORE, "obj.runite_ore", "obj.runite_bar", 4)

            rows.resource(FISH, "obj.raw_salmon", "obj.salmon", 260)
            rows.resource(FISH, "obj.raw_tuna", "obj.tuna", 210)
            rows.resource(FISH, "obj.raw_lobster", "obj.lobster", 180)
            rows.resource(FISH, "obj.raw_swordfish", "obj.swordfish", 135)
            rows.resource(FISH, "obj.raw_monkfish", "obj.monkfish", 95)
            rows.resource(FISH, "obj.raw_shark", "obj.shark", 80)
            rows.resource(FISH, "obj.raw_mantaray", "obj.mantaray", 25)
            rows.resource(FISH, "obj.raw_anglerfish", "obj.anglerfish", 15)

            rows.resource(HERBS, "obj.unidentified_tarromin", "obj.tarrominvial", 217)
            rows.resource(HERBS, "obj.unidentified_harralander", "obj.harralandervial", 196)
            rows.resource(HERBS, "obj.unidentified_ranarr", "obj.ranarrvial", 65)
            rows.resource(HERBS, "obj.unidentified_irit", "obj.iritvial", 130)
            rows.resource(HERBS, "obj.unidentified_avantoe", "obj.avantoevial", 130)
            rows.resource(HERBS, "obj.unidentified_kwuarm", "obj.kwuarmvial", 65)
            rows.resource(HERBS, "obj.unidentified_cadantine", "obj.cadantinevial", 65)
            rows.resource(HERBS, "obj.unidentified_lantadyme", "obj.lantadymevial", 65)
            rows.resource(HERBS, "obj.unidentified_dwarf_weed", "obj.dwarfweedvial", 67)

            rows.resource(FLAX, "obj.flax", "obj.bow_string", 1)
        }

    private class ResourceRows(private val table: DBTableBuilder) {
        private var next = FIRST_ROW

        fun resource(action: Int, raw: String, processed: String, weight: Int) {
            check(next <= LAST_ROW) { "dbtable.league_butler_resource ran out of row ids at $LAST_ROW." }
            table.row(next++) {
                column(ACTION, action)
                columnRSCM(RAW, raw)
                columnRSCM(PROCESSED, processed)
                column(WEIGHT, weight)
            }
        }

        private companion object {
            const val FIRST_ROW = 43200
            const val LAST_ROW = 43299
        }
    }
}

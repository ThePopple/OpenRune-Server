package org.rsmod.content.other.treasuretrails

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.types.dbcol.DbHelper
import org.rsmod.api.table.cluehelper.CluehelperTargetCoordRow
import org.rsmod.api.table.cluehelper.CluehelperTargetKeyRow
import org.rsmod.api.table.cluehelper.CluehelperTargetKillRow
import org.rsmod.api.table.cluehelper.CluehelperTargetLocRow
import org.rsmod.api.table.cluehelper.CluehelperTargetMapzoneRow
import org.rsmod.api.table.cluehelper.CluehelperTargetNpcRow
import org.rsmod.game.entity.Player
import org.rsmod.map.CoordGrid

sealed interface ClueTarget {
    data class TalkTo(val row: CluehelperTargetNpcRow) : ClueTarget

    data class Search(val row: CluehelperTargetLocRow) : ClueTarget

    data class Dig(val row: CluehelperTargetCoordRow) : ClueTarget

    data class StandIn(val row: CluehelperTargetMapzoneRow) : ClueTarget

    data class KillForKey(val row: CluehelperTargetKillRow) : ClueTarget

    data class OpenWithKey(val row: CluehelperTargetKeyRow) : ClueTarget

    /** Where a player has to go next, which is the key's holder until [player] has the key. */
    fun coords(player: Player): CoordGrid? =
        when (this) {
            is TalkTo -> row.coord
            is Search -> row.coord
            is Dig -> row.coord
            is StandIn -> centre(row.coordSw, row.coordNe)
            is KillForKey -> row.coord
            is OpenWithKey -> if (row.key.symbol() in player.inv) row.locCoord else row.keyCoord
        }

    /** Every place the step sends a player to: both the key's holder and the lock for a key step. */
    fun places(): List<CoordGrid> =
        when (this) {
            is TalkTo -> listOfNotNull(row.coord)
            is Search -> listOfNotNull(row.coord)
            is Dig -> listOfNotNull(row.coord)
            is StandIn -> listOfNotNull(centre(row.coordSw, row.coordNe))
            is KillForKey -> listOfNotNull(row.coord)
            is OpenWithKey -> listOfNotNull(row.keyCoord, row.locCoord)
        }

    private fun centre(southWest: CoordGrid?, northEast: CoordGrid?): CoordGrid? {
        val sw = southWest ?: return northEast
        val ne = northEast ?: return sw
        return sw.translate((ne.x - sw.x) / 2, (ne.z - sw.z) / 2)
    }

    companion object {
        fun of(rowId: Int): ClueTarget =
            when (val table = dbTableOf(rowId)) {
                "dbtable.cluehelper_target_npc" -> TalkTo(CluehelperTargetNpcRow.getRow(rowId))
                "dbtable.cluehelper_target_loc" -> Search(CluehelperTargetLocRow.getRow(rowId))
                "dbtable.cluehelper_target_coord" -> Dig(CluehelperTargetCoordRow.getRow(rowId))
                "dbtable.cluehelper_target_mapzone" ->
                    StandIn(CluehelperTargetMapzoneRow.getRow(rowId))
                "dbtable.cluehelper_target_kill" ->
                    KillForKey(CluehelperTargetKillRow.getRow(rowId))
                "dbtable.cluehelper_target_key" ->
                    OpenWithKey(CluehelperTargetKeyRow.getRow(rowId))
                else -> error("Row $rowId in $table is not a clue target.")
            }
    }
}

internal fun dbTableOf(rowId: Int): String =
    RSCM.getReverseMapping(RSCMType.DBTABLE, DbHelper.row(rowId).tableId)

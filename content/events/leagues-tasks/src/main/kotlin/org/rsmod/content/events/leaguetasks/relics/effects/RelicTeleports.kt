package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.enums.LeagueEnums.league_relic_teleport_coords
import org.rsmod.api.player.hook.ItemTeleportCaster
import org.rsmod.api.player.hook.TeleportStyle
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.table.LeagueRelicTeleportItemRow
import org.rsmod.content.events.leaguetasks.regions.LeagueRegions
import org.rsmod.map.CoordGrid

/** [id] is the dbrow stored as the item's last destination. */
internal data class RelicDestination(
    val id: Int,
    val name: String,
    val coords: CoordGrid,
    val type: TeleportType = TeleportType.WildernessLevelExempt,
)

internal class RelicDestinationList(val title: String, val destinations: List<RelicDestination>)

class RelicTeleports
@Inject
constructor(private val regions: LeagueRegions, private val caster: ItemTeleportCaster) {
    private val coords: Map<Int, CoordGrid> by lazy {
        league_relic_teleport_coords.filterValuesNotNull().backing.mapKeys { it.key.id }
    }

    internal fun list(row: String): RelicDestinationList {
        val table = LeagueRelicTeleportItemRow.getRow(row)
        val destinations =
            table.location.mapNotNull { location ->
                coords[location.rowId]?.let { RelicDestination(location.rowId, location.name, it) }
            }
        return RelicDestinationList(table.title, destinations)
    }

    internal suspend fun ProtectedAccess.chooseList(
        title: String,
        lists: List<RelicDestinationList>,
    ): RelicDestinationList? = lists.getOrNull(menu(title, hotkeys = true, lists.map { it.title } + CANCEL))

    internal suspend fun ProtectedAccess.choose(list: RelicDestinationList): RelicDestination? {
        val names =
            list.destinations.map {
                if (isUnlocked(it)) it.name else "<col=$LOCKED_COLOUR>${it.name}</col>"
            }
        return list.destinations.getOrNull(menu(list.title, hotkeys = true, names + CANCEL))
    }

    internal suspend fun ProtectedAccess.teleport(
        destination: RelicDestination,
        style: TeleportStyle,
        commit: ProtectedAccess.() -> Boolean,
    ) {
        if (actionDelay > mapClock) {
            return
        }
        ifClose()
        val centre = destination.coords
        val landing = mapFindSquareNone(centre, 0, 0) ?: mapFindSquareNone(centre, 1, 2) ?: centre
        with(caster) { cast(destination.type, landing, style, commit) }
    }

    private fun ProtectedAccess.isUnlocked(destination: RelicDestination): Boolean =
        regions.lockedRegion(player, destination.coords) == null

    private companion object {
        const val CANCEL = "Cancel"
        const val LOCKED_COLOUR = "5f5f5f"
    }
}

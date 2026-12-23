package org.rsmod.content.events.leaguetasks.regions

import it.unimi.dsi.fastutil.shorts.ShortArrayList
import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerStepValidateEvent
import org.rsmod.api.player.events.PlayerTeleportValidateEvent
import org.rsmod.api.script.onEvent
import org.rsmod.api.table.RegionDataRow
import org.rsmod.game.area.AreaIndex
import org.rsmod.game.world.WorldType
import org.rsmod.map.CoordGrid
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class LeagueRegionLockScript
@Inject
constructor(private val regions: LeagueRegions, private val areaIndex: AreaIndex) : PluginScript() {
    private val fromAreas = ShortArrayList()
    private val destAreas = ShortArrayList()

    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<PlayerTeleportValidateEvent> {
            if (refusal != null) {
                return@onEvent
            }
            val locked = regions.lockedRegion(player, dest) ?: return@onEvent
            refusal = refusalFor(locked)
        }
        onEvent<PlayerStepValidateEvent> {
            if (refusal != null || !crossesAreas(from, dest)) {
                return@onEvent
            }
            val locked = regions.lockedRegion(player, dest) ?: return@onEvent
            if (regions.lockedRegion(player, from) == null) {
                refusal = refusalFor(locked)
            }
        }
    }

    private fun crossesAreas(from: CoordGrid, dest: CoordGrid): Boolean {
        fromAreas.clear()
        destAreas.clear()
        areaIndex.putAreas(from, fromAreas)
        areaIndex.putAreas(dest, destAreas)
        return fromAreas != destAreas
    }

    // UNVERIFIED: wording borrowed from the charter refusal.
    private fun refusalFor(region: RegionDataRow): String =
        "You haven't unlocked access to the <col=ff0000>${region.name}</col> area."
}

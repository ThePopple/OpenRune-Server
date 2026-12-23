package org.rsmod.content.travel.maptransports

import com.github.michaelbull.logging.InlineLogger
import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import org.rsmod.api.player.events.interact.LocUnimplementedEvents
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onApLoc1
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onProtectedEvent
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Serves the Shortest Path plugin's transport rows with a known start and end tile for every loc
 * op no other script answers. It listens on the unimplemented-op fallback, which the engine
 * only reaches once a loc has no id, content or category handler.
 *
 * The bundled rows are refreshed by the revision sync workflow or `downloadTransports`.
 */
class MapTransportScript
@Inject
constructor(private val table: MapTransportTable, private val levers: LeverTeleport) :
    PluginScript() {
    private val logger = InlineLogger()

    override fun ScriptContext.startup() {
        for ((key, transports) in table.byLocAndOp) {
            val (locId, op) = key
            when (op) {
                1 -> onProtectedEvent<LocUnimplementedEvents.Op1>(locId) { use(it.loc, transports) }
                2 -> onProtectedEvent<LocUnimplementedEvents.Op2>(locId) { use(it.loc, transports) }
                3 -> onProtectedEvent<LocUnimplementedEvents.Op3>(locId) { use(it.loc, transports) }
                4 -> onProtectedEvent<LocUnimplementedEvents.Op4>(locId) { use(it.loc, transports) }
                else -> onProtectedEvent<LocUnimplementedEvents.Op5>(locId) { use(it.loc, transports) }
            }
        }
        val gaps = table.rows.filter { it.loc in GAP_LOCS }
        for (loc in GAP_LOCS) {
            onApLoc1(loc) {
                if (isWithinApRange(it.loc, GAP_RANGE)) {
                    use(it.loc, gaps.filter { gap -> isNear(gap, it.loc) })
                }
            }
        }
        val tripwires = table.rows.filter { it.loc == TRIPWIRE }
        onOpLoc1(checkNotNull(ServerCacheManager.getObject(TRIPWIRE_SIDE))) {
            use(it.loc, tripwires.filter { wire -> isNear(wire, it.loc) })
        }
        logger.debug {
            "Map transports: ${table.rows.size} rows, ${table.byLocAndOp.size} loc ops served."
        }
    }

    private suspend fun ProtectedAccess.use(loc: BoundLocInfo, transports: List<MapTransport>) {
        val transport = MapTransports.pick(transports, player.coords) ?: return
        val lever = table.lever(transport)
        if (lever != null) {
            with(levers) { pull(loc, lever, transport.destination) }
        } else {
            with(table) { travel(transports) }
        }
    }

    private fun isNear(gap: MapTransport, loc: BoundLocInfo): Boolean =
        gap.origin.level == loc.coords.level &&
            gap.origin.chebyshevDistance(loc.coords) <= GAP_WIDTH

    private companion object {
        const val TRIPWIRE = "loc.regicide_trap_tripwire"

        // The wire's two end pieces have no gameval name.
        const val TRIPWIRE_SIDE = 3920
        const val GAP_RANGE = 3
        const val GAP_WIDTH = 5

        /** Stones and pillars out in water or a chasm, which nobody can stand next to. */
        val GAP_LOCS =
            listOf(
                "loc.shilo_river_steppingstone",
                "loc.wilderness_chaos_temple_shortcut",
                "loc.wilderness_lava_dragons_shortcut",
                "loc.wilderness_lava_maze_northern_shortcut",
                "loc.wild_cave_agility_jump",
                "loc.wild_cave_agility_falloff_edge_left",
            )
    }
}

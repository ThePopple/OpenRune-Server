package org.rsmod.content.travel.maptransports

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.api.player.events.PlayerTravelEvent
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess

/**
 * The Shortest Path transport rows keyed by loc id and op slot. Scripts that own a loc's op
 * themselves can still hand a click on a copy they don't handle to [travel].
 */
@Singleton
class MapTransportTable @Inject constructor() {
    val rows: List<MapTransport> = FILES.flatMap { file -> MapTransports.parse(read(file)) }

    val byLocAndOp: Map<Pair<Int, Int>, List<MapTransport>> = buildMap<Pair<Int, Int>, MutableList<MapTransport>> {
        for (row in rows) {
            val locId = row.loc.asRSCM(RSCMType.LOC)
            val type = ServerCacheManager.getObject(locId) ?: continue
            val op =
                (1..5).firstOrNull {
                    type.actions.getOpOrNull(it - 1).equals(row.option, ignoreCase = true)
                } ?: continue
            getOrPut(locId to op) { mutableListOf() } += row
        }
    }

    suspend fun ProtectedAccess.travel(locId: Int, op: Int): Boolean {
        val transports = byLocAndOp[locId to op] ?: return false
        travel(transports)
        return true
    }

    suspend fun ProtectedAccess.travel(transports: List<MapTransport>) {
        val transport = MapTransports.pick(transports, player.coords) ?: return
        for ((stat, level) in transport.skills) {
            if (statBase(stat) < level) {
                val name = stat.removePrefix("stat.").replaceFirstChar { it.uppercase() }
                mes("You need a $name level of $level to do that.")
                return
            }
        }
        val item = transport.item?.first
        val count = transport.item?.second ?: 0
        val refusal = REFUSALS[item]
        if (item != null && refusal != null && invTotal(inv, item) < count) {
            mes(refusal)
            return
        }
        arriveDelay()
        telejump(transport.destination, TeleportType.Shortcut)
        if (coords != transport.destination) {
            return
        }
        if (item == TRADING_STICKS) {
            invDel(inv, item, count)
        }
        publish(PlayerTravelEvent(player, loc = transport.loc.asRSCM(RSCMType.LOC)))
    }

    private fun read(file: String): String =
        MapTransportTable::class.java.classLoader.getResourceAsStream("transports/$file")
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

    private companion object {
        const val TRADING_STICKS = "obj.village_trade_sticks"

        /** The item requirements that are enforced; the rest of the column is not. */
        // UNVERIFIED: wording.
        val REFUSALS =
            mapOf(
                "obj.dusty_key" to "The gate is locked.",
                TRADING_STICKS to "You need to pay 100 trading sticks to enter the grove.",
            )

        val FILES =
            listOf(
                "transports.tsv",
                "agility_shortcuts.tsv",
                "teleportation_levers.tsv",
                "teleportation_portals.tsv",
            )
    }
}

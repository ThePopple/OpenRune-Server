package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.hook.TeleportStyle
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.script.onOpWorn4
import org.rsmod.api.script.onOpWorn5
import org.rsmod.api.table.FairyringRow
import org.rsmod.api.table.SpiritTreeDestinationsRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class FairyMushroomScript @Inject constructor(private val teleports: RelicTeleports) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val rings by lazy {
        val rows =
            FairyringRow.all()
                .filter { it.desc != null && it.destCoord.x >= MIN_VALID_COORD }
                .sortedBy { it.code }
        RelicDestinationList(
            "Fairy rings",
            rows.map { RelicDestination(it.rowId, it.title, it.destCoord) },
        )
    }

    private val trees by lazy {
        val rows = SpiritTreeDestinationsRow.all().filter { it.house != true }.sortedBy { it.rowId }
        RelicDestinationList(
            "Spirit trees",
            rows.map { RelicDestination(it.rowId, it.title, it.coords, TeleportType.Standard) },
        )
    }

    private val leprechauns by lazy {
        teleports.list("dbrow.league_fairys_flight_leprechaun_coords")
    }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(MUSHROOM)
            }
        }
        onOpHeld2(MUSHROOM) {
            val lists = listOf(rings, trees, leprechauns)
            with(teleports) { chooseList("Fairy mushroom", lists) }?.let { open(it) }
        }
        onOpHeld3(MUSHROOM) { lastDestination() }
        onOpHeld5(MUSHROOM) { destroyRelicItem(it) }
        onOpWorn2(MUSHROOM) { open(rings) }
        onOpWorn3(MUSHROOM) { open(trees) }
        onOpWorn4(MUSHROOM) { open(leprechauns) }
        onOpWorn5(MUSHROOM) { lastDestination() }
    }

    private suspend fun ProtectedAccess.open(list: RelicDestinationList) {
        val destination = with(teleports) { choose(list) } ?: return
        travel(destination)
    }

    private suspend fun ProtectedAccess.lastDestination() {
        val last = vars[LAST_DESTINATION]
        val known = rings.destinations + trees.destinations + leprechauns.destinations
        val destination = known.firstOrNull { it.id == last }
        if (destination == null) {
            mes("You haven't teleported anywhere with this yet.")
            return
        }
        travel(destination)
    }

    private suspend fun ProtectedAccess.travel(destination: RelicDestination) {
        with(teleports) {
            teleport(destination, STYLE) {
                vars[LAST_DESTINATION] = destination.id
                MUSHROOM in inv || MUSHROOM in player.worn
            }
        }
    }

    private val FairyringRow.title: String
        get() = "${code.replace(" ", "")}: ${desc?.replace("<br>", " ")?.trim()}"

    private companion object {
        const val RELIC = "Nature's Accord"
        const val MUSHROOM = "obj.league_trailblazer_fairys_flight_teleport"
        const val LAST_DESTINATION = "varp.league_fairys_flight_last_destination"
        const val MIN_VALID_COORD = 64
        val STYLE =
            TeleportStyle(
                startAnim = "seq.human_fairy_vanish",
                endAnim = "seq.human_fairy_appear",
                spotanim = "spotanim.fairy_flower_ring",
                spotanimHeight = 0,
                sound = "synth.ft_fairy_teleport",
            )
    }
}

package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.hook.TeleportStyle
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpHeldSubOp
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.script.onOpWornSubOp
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** The banker's briefcase, evil eye and map of alacrity. */
class RelicTeleportItemsScript @Inject constructor(private val teleports: RelicTeleports) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            ITEMS.firstOrNull { it.relic == relic.name }?.let { player.grantRelicItem(it.obj) }
        }
        for (item in ITEMS) {
            val lists = item.rows.map { teleports.list(it) }
            onOpHeld1(item.obj) { open(item, lists) }
            onOpHeldSubOp(item.obj) { open(item, lists, it.subop) }
            onOpHeld3(item.obj) { lastDestination(item, lists) }
            onOpHeld5(item.obj) { destroyRelicItem(it) }
            if (item.wearable) {
                onOpWorn2(item.obj) { open(item, lists) }
                onOpWornSubOp(item.obj) { open(item, lists, it.subop) }
                onOpWorn3(item.obj) { lastDestination(item, lists) }
            }
        }
    }

    private suspend fun ProtectedAccess.open(
        item: TeleportItem,
        lists: List<RelicDestinationList>,
        region: Int? = null,
    ) {
        with(teleports) {
            val list =
                if (region == null) chooseList(item.relic, lists) else lists.getOrNull(region - 1)
            val destination = list?.let { choose(it) } ?: return
            travel(item, destination)
        }
    }

    private suspend fun ProtectedAccess.lastDestination(
        item: TeleportItem,
        lists: List<RelicDestinationList>,
    ) {
        val last = vars[item.lastVarp]
        val destination = lists.firstNotNullOfOrNull { list ->
            list.destinations.firstOrNull { it.id == last }
        }
        if (destination == null) {
            mes("You haven't teleported anywhere with this yet.")
            return
        }
        travel(item, destination)
    }

    private suspend fun ProtectedAccess.travel(item: TeleportItem, destination: RelicDestination) {
        with(teleports) {
            teleport(destination, item.style) {
                vars[item.lastVarp] = destination.id
                item.obj in inv || item.obj in player.worn
            }
        }
    }

    private class TeleportItem(
        val relic: String,
        val obj: String,
        val lastVarp: String,
        val style: TeleportStyle,
        val wearable: Boolean,
        val rows: List<String>,
    )

    private companion object {
        val ITEMS =
            listOf(
                TeleportItem(
                    relic = "Bank Heist",
                    obj = "obj.league_bank_heist_teleport",
                    lastVarp = "varp.league_bank_heist_last_destination",
                    style =
                        TeleportStyle(
                            startAnim = "seq.bank_heist01",
                            endAnim = null,
                            spotanim = "spotanim.leagues_6_bank_heist",
                            spotanimHeight = 0,
                            sound = "synth.l6_teleport_bank_heist_chest_spawn_01",
                        ),
                    wearable = true,
                    rows =
                        listOf(
                            "dbrow.league_bank_heist_coords_asgarnia",
                            "dbrow.league_bank_heist_coords_desert",
                            "dbrow.league_bank_heist_coords_fremennik",
                            "dbrow.league_bank_heist_coords_kandarin",
                            "dbrow.league_bank_heist_coords_karamja",
                            "dbrow.league_bank_heist_coords_kourend",
                            "dbrow.league_bank_heist_coords_morytania",
                            "dbrow.league_bank_heist_coords_tirannwn",
                            "dbrow.league_bank_heist_coords_varlamore",
                            "dbrow.league_bank_heist_coords_wilderness",
                        ),
                ),
                TeleportItem(
                    relic = "Evil Eye",
                    obj = "obj.league_evil_eye_necklace",
                    lastVarp = "varp.league_default_teleport_last_destination",
                    style =
                        TeleportStyle(
                            startAnim = "seq.evil_eye_cast01",
                            endAnim = null,
                            spotanim = "spotanim.leagues_6_evil_eye",
                            spotanimHeight = 0,
                            sound = "synth.teleport_all",
                        ),
                    wearable = true,
                    rows =
                        listOf(
                            "dbrow.league_evil_eye_coords_asgarnia",
                            "dbrow.league_evil_eye_coords_desert",
                            "dbrow.league_evil_eye_coords_fremennik",
                            "dbrow.league_evil_eye_coords_kandarin",
                            "dbrow.league_evil_eye_coords_karamja",
                            "dbrow.league_evil_eye_coords_kourend",
                            "dbrow.league_evil_eye_coords_morytania",
                            "dbrow.league_evil_eye_coords_tirannwn",
                            "dbrow.league_evil_eye_coords_varlamore",
                            "dbrow.league_evil_eye_coords_wilderness",
                        ),
                ),
                TeleportItem(
                    relic = "Map of Alacrity",
                    obj = "obj.league_agility_map",
                    lastVarp = "varp.league_default_teleport_last_destination",
                    style = TeleportStyle.Standard,
                    wearable = false,
                    rows =
                        listOf(
                            "dbrow.league_agility_map_coords_asgarnia",
                            "dbrow.league_agility_map_coords_desert",
                            "dbrow.league_agility_map_coords_fremennik",
                            "dbrow.league_agility_map_coords_kandarin",
                            "dbrow.league_agility_map_coords_karamja",
                            "dbrow.league_agility_map_coords_kourend",
                            "dbrow.league_agility_map_coords_morytania",
                            "dbrow.league_agility_map_coords_tirannwn",
                            "dbrow.league_agility_map_coords_varlamore",
                            "dbrow.league_agility_map_coords_wilderness",
                        ),
                ),
            )
    }
}

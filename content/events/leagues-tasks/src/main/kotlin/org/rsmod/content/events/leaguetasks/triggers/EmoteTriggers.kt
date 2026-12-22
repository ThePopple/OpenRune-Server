package org.rsmod.content.events.leaguetasks.triggers

import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerEmoteEvent
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.api.script.onEvent
import org.rsmod.content.events.leaguetasks.LeagueNearbyLocs
import org.rsmod.content.events.leaguetasks.LeagueTaskProgress
import org.rsmod.content.events.leaguetasks.LeagueTaskRequirement
import org.rsmod.content.events.leaguetasks.LeagueTaskTrigger
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.map.zone.ZoneKey
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class EmoteTriggers
@Inject
constructor(
    private val progress: LeagueTaskProgress,
    private val npcRepo: NpcRepository,
    private val nearbyLocs: LeagueNearbyLocs,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val rowsByEmote =
        progress.perLeague { it.rowsBy(LeagueTaskTrigger.Emote) { row -> listOfNotNull(row.emote) } }

    override fun ScriptContext.startup() {
        onEvent<PlayerEmoteEvent> {
            val rows = rowsByEmote[player]?.get(emote) ?: return@onEvent
            progress.record(player, rows.filter { player.isNear(it) })
        }
    }

    private fun Player.isNear(row: LeagueTaskRequirement): Boolean {
        if (row.npcs.isEmpty() && row.locs.isEmpty()) {
            return true
        }
        val zone = ZoneKey.from(coords)
        val nearNpc =
            row.npcs.isNotEmpty() &&
                npcRepo.findAll(zone, zoneRadius = 1).any { npc ->
                    (npc.type.id in row.npcs || npc.visType.id in row.npcs) &&
                        isWithinDistance(npc, NEAR_DISTANCE)
                }
        if (nearNpc) {
            return true
        }
        return row.locs.isNotEmpty() &&
            nearbyLocs.find(this, NEAR_DISTANCE).any { it.id in row.locs }
    }

    private companion object {
        const val NEAR_DISTANCE = 5
    }
}

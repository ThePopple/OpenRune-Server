package org.rsmod.content.events.leaguetasks.regions

import dev.openrune.types.NpcServerType
import dev.openrune.types.SlayerTaskKey
import dev.openrune.types.enums.enum
import jakarta.inject.Inject
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.area.checker.isInWilderness
import org.rsmod.api.config.SlayerTaskCredit
import org.rsmod.api.player.events.PlayerSlayerEvents
import org.rsmod.api.script.onGameStartup
import org.rsmod.api.script.onPlayerSlayerAssignPrepare
import org.rsmod.content.slayer.core.SlayerTaskManager
import org.rsmod.game.entity.NpcList
import org.rsmod.game.entity.Player
import org.rsmod.game.interact.InteractionOp
import org.rsmod.game.world.WorldType
import org.rsmod.map.CoordGrid
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Slayer masters only assign what the player can reach, going by where each task's monsters are
 * spawned. Bosses without a telling spawn are listed in `enum.league_slayer_boss_regions`.
 */
class LeagueSlayerTasksScript
@Inject
constructor(
    private val regions: LeagueRegions,
    private val areas: AreaChecker,
    private val npcs: NpcList,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val bossRegions: Map<Int, Int> =
        enum<Int, Int>("league_slayer_boss_regions").filterValuesNotNull().backing.mapKeys {
            SlayerTaskKey.of(SlayerTaskKey.BOSS_TASK_ID, it.key)
        }
    private var spawnsByTask: Map<Int, List<Spawn>> = emptyMap()

    override fun ScriptContext.startup() {
        onGameStartup { spawnsByTask = readSpawns() }
        onPlayerSlayerAssignPrepare { assignable = assignable && isReachable() }
    }

    private fun readSpawns(): Map<Int, List<Spawn>> {
        val spawns = mutableMapOf<Int, MutableList<Spawn>>()
        for (npc in npcs) {
            if (!npc.type.isFightable()) {
                continue
            }
            val tasks = SlayerTaskCredit.keys(npc.type)
            if (tasks.isEmpty()) {
                continue
            }
            val coords = npc.spawnCoords
            val shared = areas.inArea("area.league_shared_slayer", coords)
            val spawn = Spawn(coords, regions.regionsAt(coords), shared)
            tasks.forEach { spawns.getOrPut(it, ::mutableListOf) += spawn }
        }
        return spawns
    }

    private fun NpcServerType.isFightable(): Boolean =
        hasOp(InteractionOp.Op2.slot) || gameval in HIDING_MONSTERS

    private fun PlayerSlayerEvents.AssignPrepare.isReachable(): Boolean {
        bossRegions[taskKey]?.let {
            return regions.isUnlocked(player, it)
        }
        val wildernessOnly = SlayerTaskManager.isWildernessMaster(master)
        val area = areaId
        return spawnsByTask[taskKey].orEmpty().any {
            it.isOpen(player) &&
                (area == null || areas.inArea(area, it.coords)) &&
                (!wildernessOnly || it.coords.isInWilderness(areas))
        }
    }

    private fun Spawn.isOpen(player: Player): Boolean =
        shared || regionIds.any { regions.isUnlocked(player, it) }

    private class Spawn(val coords: CoordGrid, val regionIds: Set<Int>, val shared: Boolean)

    private companion object {
        /** Cannot be attacked until a player disturbs them. */
        val HIDING_MONSTERS =
            setOf(
                "npc.giant_rockcrab_hidden",
                "npc.giant_rockcrab_hidden_deeper",
                "npc.horror_rockcrab_inactive",
                "npc.horror_rockcrab_small_inactive",
                "npc.kourend_rockcrab_inactive",
                "npc.swampcrab_inactive",
                "npc.zeah_sandcrab_inactive",
                "npc.zeah_sandcrab_small_inactive",
                "npc.swamp_wallbeast",
            )
    }
}

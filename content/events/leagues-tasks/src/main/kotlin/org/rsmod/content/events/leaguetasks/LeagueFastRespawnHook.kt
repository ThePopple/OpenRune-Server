package org.rsmod.content.events.leaguetasks

import dev.openrune.types.NpcServerType
import dev.openrune.types.enums.enum
import jakarta.inject.Inject
import org.rsmod.api.death.NpcDeathKillContext
import org.rsmod.api.death.WorldTypeKillHook
import org.rsmod.game.MapClock
import org.rsmod.game.world.WorldType

class LeagueFastRespawnHook @Inject constructor(private val mapClock: MapClock) :
    WorldTypeKillHook(WorldType.entries.filter { it.isLeague }) {
    private val percents: Map<Int, Int> =
        enum<NpcServerType, Int>("league_fast_respawns").filterValuesNotNull().backing.entries
            .associate { it.key.id to it.value }

    override fun onScopedKill(context: NpcDeathKillContext) {
        val percent = percents[context.npc.type.id] ?: return
        val remaining = context.npc.lifecycleRespawnCycle - mapClock.cycle
        if (remaining > 0) {
            context.npc.lifecycleRespawnCycle =
                mapClock.cycle + (remaining * percent / 100).coerceAtLeast(1)
        }
    }
}

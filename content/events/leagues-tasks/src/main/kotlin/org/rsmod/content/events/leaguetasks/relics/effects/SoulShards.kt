package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.types.ItemServerType
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.api.death.NpcDeathDropContext
import org.rsmod.api.death.NpcDeathDropHook
import org.rsmod.api.enums.LeagueEnums.league_soul_shard_ashes
import org.rsmod.api.table.prayer.PrayerBlessedBoneRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics

internal const val SOUL_HARVEST = "Soul Harvest"
internal const val SOUL_SHARD = "obj.league_soul_shard"

/** Drops soul shards in place of a creature's bones or ashes. */
@Singleton
class SoulShardDropHook
@Inject
constructor(private val relics: LeagueRelics, private val toggles: LeagueRelicToggles) :
    NpcDeathDropHook {
    private val shards: Map<Int, Int> by lazy {
        val bones = PrayerBlessedBoneRow.all().associate { it.input.id to it.shardCount }
        val ashes =
            league_soul_shard_ashes.filterValuesNotNull().associate { (ash, bone) ->
                ash.id to bones.getValue(bone.id)
            }
        bones + ashes
    }

    fun worth(item: ItemServerType): Int? = shards[item.id]

    override fun tryConsume(context: NpcDeathDropContext): Boolean {
        val player = context.hero
        if (!player.worldType.isLeague || !relics.has(player, SOUL_HARVEST)) {
            return false
        }
        val count = worth(context.dropType)
        if (count == null || !toggles.isOn(player, BONES_TOGGLE)) {
            return false
        }
        context.objRepo.add(SOUL_SHARD, context.dropCoords, context.duration, player, count)
        return true
    }

    private companion object {
        const val BONES_TOGGLE = "dbrow.league_relic_soul_harvest_toggle_bones"
    }
}

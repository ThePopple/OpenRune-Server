package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.basePrayerLvl
import org.rsmod.api.player.stat.skillCycles
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpLocU
import org.rsmod.api.script.onPlayerQueueWithArgs
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.skills.farming.FarmingCheckHealthEvent
import org.rsmod.content.skills.farming.FarmingHarvestEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: harvests outside farming patches, see docs/leagues/demonic-pacts/league-relics.md
class SoulHarvestScript
@Inject
constructor(private val relics: LeagueRelics, private val objRepo: ObjRepository) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<FarmingHarvestEvent> { harvest(player, baseXp) }
        onEvent<FarmingCheckHealthEvent> { harvest(player, crop.checkXp + crop.plantXp) }
        for (bowl in BOWLS) {
            onOpLocU(bowl, SOUL_SHARD) { sacrifice(it.loc) }
        }
        onPlayerQueueWithArgs<BoundLocInfo>(LIBATION_QUEUE) { sacrifice(it.args) }
    }

    private fun harvest(player: Player, baseXp: Double) {
        val shards = (baseXp / XP_PER_SHARD).toInt()
        if (shards == 0 || !relics.has(player, SOUL_HARVEST)) {
            return
        }
        if (player.invAdd(player.inv, SOUL_SHARD, shards).failure) {
            objRepo.add(SOUL_SHARD, player.coords, DROP_DURATION, player, shards)
        }
    }

    private fun ProtectedAccess.sacrifice(bowl: BoundLocInfo) {
        if (!isWithinDistance(bowl, 1)) {
            return
        }
        if (player.basePrayerLvl < PRAYER_LEVEL) {
            mes("You need a Prayer level of $PRAYER_LEVEL to use the libation bowl.")
            return
        }
        if (inv.count(SOUL_SHARD) < SHARDS_PER_OFFERING) {
            mes("You need $SHARDS_PER_OFFERING soul shards to make an offering.")
            return
        }
        if (invDel(inv, SOUL_SHARD, SHARDS_PER_OFFERING).failure) {
            return
        }
        anim(OFFER_SEQ)
        statAdvance("stat.prayer", OFFERING_XP)
        if (inv.count(SOUL_SHARD) >= SHARDS_PER_OFFERING) {
            weakQueue(LIBATION_QUEUE, player.skillCycles("stat.prayer", OFFERING_CYCLES), bowl)
        }
    }

    private companion object {
        const val LIBATION_QUEUE = "queue.league_soul_shard_libation"
        const val OFFER_SEQ = "seq.human_pray_blessed_bone_shards_01"
        const val PRAYER_LEVEL = 30
        const val SHARDS_PER_OFFERING = 100
        const val OFFERING_XP = 550.0
        const val OFFERING_CYCLES = 4
        const val XP_PER_SHARD = 4
        const val DROP_DURATION = 200

        val BOWLS = listOf("loc.varlamore_libation_bowl", "loc.varlamore_libation_bowl_full")
    }
}

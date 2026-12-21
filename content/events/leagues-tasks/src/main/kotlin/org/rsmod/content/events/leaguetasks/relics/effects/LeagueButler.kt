package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import kotlin.math.min
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.player.stat.statAdvance
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.random.GameRandom
import org.rsmod.api.table.ButlersBellActionsRow
import org.rsmod.api.table.LeagueButlerResourceRow
import org.rsmod.content.interfaces.bank.bankAppend
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.Inventory

/** The Butler's Bell worker. He is paid for whole minutes, so logging out never stops him. */
class LeagueButler @Inject constructor(private val random: GameRandom) {
    private var Player.action by intVarBit("varbit.butlers_bell_action")
    private var Player.processing by intVarBit("varbit.butlers_bell_processing")
    private var Player.collectionMinute by intVarp("varp.butler_collection_minute")

    fun job(player: Player): Job? =
        ButlersBellActionsRow.all()
            .firstOrNull { it.actionId == player.action }
            ?.let { Job(it, player.processing > 0) }

    fun collection(player: Player): Inventory =
        player.invMap.getOrPut("inv.butlers_bell_collection")

    fun assign(player: Player, job: Job?, minute: Int = nowMinute()) {
        player.action = job?.row?.actionId ?: 0
        player.processing = if (job?.processed == true) 1 else 0
        player.collectionMinute = minute
    }

    /** Hands over everything made in the whole minutes since the last call. */
    fun work(player: Player, minute: Int = nowMinute()) {
        val job = job(player) ?: return
        val minutes = minute - player.collectionMinute
        if (minutes <= 0) {
            return
        }
        player.collectionMinute = minute

        val made = min(minutes.toLong() * job.perMinute, Int.MAX_VALUE.toLong()).toInt()
        val collection = collection(player)
        for ((item, count) in roll(job, made)) {
            player.invAdd(
                inv = collection,
                type = item,
                count = count,
                strict = false,
                ignoreVirtualStorage = true,
            )
        }
        if (job.processed) {
            val xp = made.toDouble() * job.row.processedXp
            player.statAdvance(job.row.xpSkillGameval, xp)
        }
    }

    /** Banks what fits and returns whether that was everything. */
    fun bankAll(player: Player): Boolean {
        val collection = collection(player)
        for (slot in collection.indices) {
            if (collection[slot] != null) {
                player.bankAppend(collection, slot)
            }
        }
        return collection.isEmpty()
    }

    private fun roll(job: Job, count: Int): Map<String, Int> {
        val resources = LeagueButlerResourceRow.all().filter { it.action == job.row.actionId }
        val counts = IntArray(resources.size)
        if (resources.size == 1) {
            counts[0] = count
        } else {
            val total = resources.sumOf { it.weight }
            repeat(count) {
                var roll = random.of(maxExclusive = total)
                val index = resources.indexOfFirst {
                    roll -= it.weight
                    roll < 0
                }
                counts[index]++
            }
        }
        return resources.indices
            .filter { counts[it] > 0 }
            .associate { index ->
                val resource = resources[index]
                (if (job.processed) resource.processed else resource.raw).gameval to counts[index]
            }
    }

    data class Job(val row: ButlersBellActionsRow, val processed: Boolean) {
        val noun: String
            get() = if (processed) row.processedNoun else row.rawNoun

        val perMinute: Int
            get() = if (processed) row.gatherBaseRate / 2 else row.gatherBaseRate
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000

        fun nowMinute(): Int = (System.currentTimeMillis() / MILLIS_PER_MINUTE).toInt()
    }
}

package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.types.NpcMode
import jakarta.inject.Inject
import org.rsmod.api.npc.owner.assignSpawnOwner
import org.rsmod.api.npc.owner.isSpawnOwnedBy
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stopInvTransmit
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onIfClose
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.api.script.onPlayerSoftTimer
import org.rsmod.api.table.ButlersBellActionsRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.events.leaguetasks.relics.effects.LeagueButler.Job
import org.rsmod.game.entity.Npc
import org.rsmod.game.world.WorldType
import org.rsmod.map.zone.ZoneKey
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class ButlersBellScript
@Inject
constructor(
    private val relics: LeagueRelics,
    private val butler: LeagueButler,
    private val npcRepo: NpcRepository,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(BELL)
                player.softTimer(TIMER, CHECK_CYCLES)
            }
        }
        onPlayerLogin {
            if (relics.has(player, RELIC)) {
                butler.work(player)
                player.softTimer(TIMER, CHECK_CYCLES)
            }
        }
        onPlayerSoftTimer(TIMER) { butler.work(player) }

        onOpHeld1(BELL) { ring() }
        onOpHeld3(BELL) { showCollection() }
        onOpHeld5(BELL) { destroyRelicItem(it) }
        onIfClose(DISPLAY) { player.stopInvTransmit(butler.collection(player)) }

        onOpNpc1(BUTLER) { talk(it.npc) }
        onOpNpc3(BUTLER) {
            if (serves(it.npc)) {
                collect()
            }
        }
    }

    private suspend fun ProtectedAccess.ring() {
        if (!relics.has(player, RELIC)) {
            mes("Nobody answers the bell.")
            return
        }
        talk(summoned() ?: summon())
    }

    private fun ProtectedAccess.summoned(): Npc? =
        npcRepo.findAll(ZoneKey.from(coords), zoneRadius = 1).firstOrNull {
            it.isSpawnOwnedBy(player) && it.type.gameval == BUTLER
        }

    private fun ProtectedAccess.summon(): Npc {
        val type = checkNotNull(ServerCacheManager.getNpc(BUTLER.asRSCM()))
        val npc = Npc(type, mapFindSquareLineOfWalk(coords, 1, 1) ?: coords)
        npc.mode = NpcMode.None
        npcRepo.add(npc, SUMMON_CYCLES)
        npc.respawns = false
        npc.assignSpawnOwner(player, mapClock)
        npc.facePlayer(player)
        return npc
    }

    private fun ProtectedAccess.serves(npc: Npc): Boolean {
        val owned = npc.isSpawnOwnedBy(player)
        if (!owned) {
            mes("He is not your butler.")
        }
        return owned
    }

    private suspend fun ProtectedAccess.talk(npc: Npc) {
        if (!serves(npc)) {
            return
        }
        butler.work(player)
        startDialogue(npc) {
            chatNpc(happy, "You rang?")
            val choice =
                choice4(
                    "I'd like to change your duties.",
                    DUTIES,
                    "I'd like to collect what you have for me.",
                    COLLECT,
                    "What are you working on?",
                    STATUS,
                    "Nothing, thank you.",
                    NOTHING,
                )
            when (choice) {
                DUTIES -> {
                    val job = access.chooseJob()
                    butler.work(player)
                    if (!butler.bankAll(player)) {
                        chatNpc(sad, "Your bank is full. I need somewhere to put all of this first.")
                        return@startDialogue
                    }
                    butler.assign(player, job)
                    chatNpc(happy, if (job == null) "As you wish." else "${job.describe()} it is.")
                }
                COLLECT -> access.collect()
                STATUS -> chatNpc(neutral, status())
                else -> chatNpc(happy, "Very good.")
            }
        }
    }

    private suspend fun ProtectedAccess.chooseJob(): Job? {
        val jobs =
            ButlersBellActionsRow.all().flatMap { listOf(Job(it, false), Job(it, true)) }
        val choices = jobs.map { "${it.describe()} (${it.perMinute} per minute)" }
        val picked = menu("What should the butler do?", hotkeys = true, choices + "Stop working")
        return jobs.getOrNull(picked)
    }

    private fun ProtectedAccess.collect() {
        butler.work(player)
        if (butler.collection(player).isEmpty()) {
            mes("The butler has nothing for you yet.")
            return
        }
        if (butler.bankAll(player)) {
            mes("The butler takes everything he has gathered to your bank.")
        } else {
            mes("The butler could not fit everything he has gathered in your bank.")
        }
    }

    private fun ProtectedAccess.showCollection() {
        butler.work(player)
        mes(status())
        val collection = butler.collection(player)
        if (!collection.isEmpty()) {
            invTransmit(collection)
            ifOpenMainModal(DISPLAY)
        }
    }

    private fun ProtectedAccess.status(): String {
        val job = butler.job(player) ?: return "The butler has no duties."
        return "Current duty: ${job.describe().lowercase()}, ${job.perMinute} per minute."
    }

    private fun Job.describe(): String =
        if (processed) "${row.rawNoun} into ${row.processedNoun.lowercase()}" else row.rawNoun

    private companion object {
        const val RELIC = "Butler's Bell"
        const val BELL = "obj.league_butlers_bell"
        const val BUTLER = "npc.league_butler"
        const val DISPLAY = "interface.butlers_bell_collection_display"
        const val TIMER = "timer.league_butler"
        const val CHECK_CYCLES = 100
        const val SUMMON_CYCLES = 100

        const val DUTIES = 1
        const val COLLECT = 2
        const val STATUS = 3
        const val NOTHING = 4
    }
}

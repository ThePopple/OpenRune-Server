package org.rsmod.content.events.demonicpacts.tasks

import jakarta.inject.Inject
import org.rsmod.api.config.refs.params
import org.rsmod.api.player.events.LootSource
import org.rsmod.api.player.events.PlayerLootEvents
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onPlayerLootReceived
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class RevenantLeagueTasks @Inject constructor(private val tasks: LeagueTasks) : PluginScript() {
    override val worldTypes = listOf(WorldType.DEMONIC_PACTS_LEAGUE)

    private val weaponsTask = task("league_task_obtain_every_revenant_weapon")

    override fun ScriptContext.startup() {
        tasks.claim(weaponsTask)
        onPlayerLootReceived { recordWeapons() }
    }

    private fun PlayerLootEvents.Received.recordWeapons() {
        val npc = (source as? LootSource.Npc)?.npc ?: return
        if (npc.type.param(params.revenant) == 0) {
            return
        }
        val obtained = items.mapNotNull { WEAPONS[it.item] }
        if (obtained.isEmpty()) {
            return
        }
        for (varbit in obtained) {
            VarPlayerIntMapSetter.set(player, varbit, 1)
        }
        if (WEAPONS.values.all { player.vars[it] == 1 }) {
            tasks.complete(player, weaponsTask)
        }
    }

    private companion object {
        val WEAPONS =
            mapOf(
                "obj.wild_cave_bow_uncharged" to "varbit.league_revenant_bow_owned",
                "obj.wild_cave_chainmace_uncharged" to "varbit.league_revenant_chainmace_owned",
                "obj.wild_cave_sceptre_uncharged" to "varbit.league_revenant_sceptre_owned",
            )
    }
}

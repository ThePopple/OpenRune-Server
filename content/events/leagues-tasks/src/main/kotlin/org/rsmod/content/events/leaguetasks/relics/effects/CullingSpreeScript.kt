package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.death.NpcDeathKillContext
import org.rsmod.api.death.NpcDeathKillHook
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.random.GameRandom
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.slayer.superior.SlayerSuperiorManager
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val CULLING_SPREE = "Culling Spree"

class CullingSpreeScript @Inject constructor(private val relics: LeagueRelics) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onPlayerLogin { player.applyPerks() }
        onEvent<LeagueRelicUnlockedEvent> { player.applyPerks() }
    }

    private fun Player.applyPerks() {
        val active = if (relics.has(this, CULLING_SPREE)) 1 else 0
        for (perk in PERKS) {
            VarPlayerIntMapSetter.set(this, perk, active)
        }
    }

    private companion object {
        val PERKS =
            listOf(
                "varbit.slayer_perk_helm",
                "varbit.slayer_perk_free_rewards",
                "varbit.slayer_perk_task_choice",
            )
    }
}

/** Superiors drop elite clues and may be replaced by another as they die. */
class CullingSpreeKillHook
@Inject
constructor(
    private val relics: LeagueRelics,
    private val superiors: SlayerSuperiorManager,
    private val npcRepo: NpcRepository,
    private val objRepo: ObjRepository,
    private val random: GameRandom,
) : NpcDeathKillHook {
    override fun onKill(context: NpcDeathKillContext) {
        val player = context.hero
        if (!player.worldType.isLeague || !superiors.isSuperior(context.npc)) {
            return
        }
        if (!relics.has(player, CULLING_SPREE)) {
            return
        }
        repeat(random.of(MIN_CLUES, MAX_CLUES)) {
            objRepo.add(ELITE_CLUE, context.dropCoords, CLUE_DURATION, player)
        }
        if (random.of(100) < RESPAWN_PERCENT) {
            superiors.respawnSuperior(player, context.npc, npcRepo)
        }
    }

    private companion object {
        const val ELITE_CLUE = "obj.league_clue_box_elite"
        const val MIN_CLUES = 1
        const val MAX_CLUES = 3
        const val CLUE_DURATION = 200
        const val RESPAWN_PERCENT = 50
    }
}

package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.droptable.ClueCasketRewardsEvent
import org.rsmod.api.droptable.ClueCasketRollsEvent
import org.rsmod.api.droptable.ClueItemCheckEvent
import org.rsmod.api.droptable.ClueReward
import org.rsmod.api.droptable.ClueScrollDrops
import org.rsmod.api.droptable.ClueTier
import org.rsmod.api.droptable.ClueTrailLengthEvent
import org.rsmod.api.droptable.ClueVesselRollEvent
import org.rsmod.api.droptable.DropRateBoosts
import org.rsmod.api.player.hook.ItemTeleportCaster
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld5
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.other.treasuretrails.ClueSteps
import org.rsmod.content.other.treasuretrails.TrailFlow
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: impling jar clue rate, see docs/leagues/demonic-pacts/league-relics.md
class ConnivingCluesScript
@Inject
constructor(
    private val relics: LeagueRelics,
    private val random: GameRandom,
    private val teleports: ItemTeleportCaster,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        DropRateBoosts.clueScrollWorstDenominator = { if (active(it)) CREATURE_RATE else null }
        onEvent<ClueTrailLengthEvent> { if (active(player)) length = minimum }
        onEvent<ClueCasketRollsEvent> { if (active(player)) rolls = maximum }
        onEvent<ClueVesselRollEvent> { if (active(player)) denominator /= VESSEL_MULTIPLIER }
        onEvent<ClueItemCheckEvent> { if (active(player)) required = false }
        onEvent<ClueCasketRewardsEvent> { if (active(player)) addExtras() }
        onOpHeld1(CONTRACT) { teleportToClue(it.slot) }
        onOpHeld3(CONTRACT) { mes("Good for one teleport to the current step of your clue.") }
        onOpHeld5(CONTRACT) { destroyRelicItem(it) }
    }

    private fun active(player: Player): Boolean = relics.has(player, RELIC)

    private fun ClueCasketRewardsEvent.addExtras() {
        if (random.randomBoolean(CONTRACT_CHANCE)) {
            val count = random.of(tier.contracts())
            if (count > 0) {
                extras += ClueReward(CONTRACT, count)
            }
        }
        if (random.randomBoolean(BOX_CHANCE)) {
            ClueScrollDrops.resolve(player, tier)?.let { extras += ClueReward(it, 1) }
        }
    }

    private suspend fun ProtectedAccess.teleportToClue(slot: Int) {
        val targets =
            TrailFlow.heldTrails(player).mapNotNull { trail ->
                ClueSteps.target(player, trail.step)?.coords(player)
            }
        val target = targets.firstOrNull()
        if (target == null) {
            mes("You have no clue that the contract can take you to.")
            return
        }
        val landing = mapFindSquareNone(target, 0, 0) ?: mapFindSquareNone(target, 1, 2) ?: target
        with(teleports) {
            cast(TeleportType.Standard, landing) {
                invDel(inv, CONTRACT, count = 1, slot = slot).success
            }
        }
    }

    private fun ClueTier.contracts(): IntRange =
        when (this) {
            ClueTier.Beginner -> 0..2
            ClueTier.Easy -> 1..4
            ClueTier.Medium -> 1..5
            ClueTier.Hard -> 1..7
            ClueTier.Elite -> 1..9
            ClueTier.Master -> 1..10
        }

    private companion object {
        const val RELIC = "Conniving Clues"
        const val CONTRACT = "obj.league_clue_contract"
        const val CREATURE_RATE = 15
        const val VESSEL_MULTIPLIER = 10
        const val CONTRACT_CHANCE = 3
        const val BOX_CHANCE = 4
    }
}

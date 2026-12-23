package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.events.skilling.SkillingProductStore
import org.rsmod.api.player.stat.statAdvance
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerSkillAttempt
import org.rsmod.api.script.onPlayerSkillRollModify
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.InvObj
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class BarbarianGatheringScript
@Inject
constructor(
    private val relics: LeagueRelics,
    private val knapsack: Knapsack,
    private val random: GameRandom,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(KNAPSACK_OPEN, KNAPSACK_CLOSED)
            }
        }

        onPlayerSkillAttempt {
            val hands = BARE_HANDS[stat] ?: return@onPlayerSkillAttempt
            if (!relics.has(player, RELIC)) {
                return@onPlayerSkillAttempt
            }
            if (tool == null) {
                tool = InvObj(hands)
            }
            if (stat == FISHING) {
                needsBait = false
            }
        }

        onPlayerSkillRollModify {
            if (!success && stat in BARE_HANDS && relics.has(player, RELIC)) {
                success = random.randomBoolean()
            }
        }

        onEvent<SkillingActionCompleteEvent> {
            val product = context as? SkillingActionContext.Product ?: return@onEvent
            if (!product.source.isGathering() || !relics.has(player, RELIC)) {
                return@onEvent
            }
            val bonus = product.experienceGranted * BONUS_XP_FRACTION
            if (bonus > 0.0) {
                player.statAdvance(STRENGTH, bonus)
                player.statAdvance(AGILITY, bonus)
            }
        }

        onEvent<SkillingProductPrepareEvent> {
            if (product.store == null && KNAPSACK_OPEN in product.player.inv) {
                product.store = KnapsackStore(product.player)
            }
        }
    }

    private fun SkillingProductSource.isGathering(): Boolean =
        this is SkillingProductSource.Woodcutting ||
            this is SkillingProductSource.Mining ||
            this is SkillingProductSource.Fishing

    private inner class KnapsackStore(private val player: Player) : SkillingProductStore {
        override fun fits(item: String, count: Int): Boolean =
            knapsack.room(player, item.asRSCM(RSCMType.OBJ), count) == count

        override fun store(item: String, count: Int) {
            knapsack.add(player, item.asRSCM(RSCMType.OBJ), count)
        }
    }

    private companion object {
        const val RELIC = "Barbarian Gathering"
        const val KNAPSACK_OPEN = "obj.barbarian_knapsack"
        const val KNAPSACK_CLOSED = "obj.barbarian_knapsack_closed"
        const val BANK = "inv.bank"
        const val FISHING = "stat.fishing"
        const val STRENGTH = "stat.strength"
        const val AGILITY = "stat.agility"
        const val BONUS_XP_FRACTION = 0.1

        val BARE_HANDS =
            mapOf(
                "stat.woodcutting" to "obj.crystal_axe",
                "stat.mining" to "obj.crystal_pickaxe",
                FISHING to "obj.crystal_harpoon",
            )
    }
}

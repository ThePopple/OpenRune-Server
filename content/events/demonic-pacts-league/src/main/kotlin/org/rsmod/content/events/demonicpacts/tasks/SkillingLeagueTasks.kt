package org.rsmod.content.events.demonicpacts.tasks

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onEvent
import org.rsmod.api.table.thieving.ThievingPickpocketRow
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class SkillingLeagueTasks @Inject constructor(private val tasks: LeagueTasks) : PluginScript() {
    override val worldTypes = listOf(WorldType.DEMONIC_PACTS_LEAGUE)

    private val pouchCoinsTask = task("league_task_obtain_800_coins_from_coin_pouches_at_once")
    private val pouchStackTask = task("league_task_open_28_coin_pouches_at_once")
    private val apronTask = task("league_task_cook_something_with_an_apron_on")
    private val cookStreakTask = task("league_task_successfully_cook_5_pieces_of_food")
    private val karambwanTask = task("league_task_cook_20_karambwans_in_a_row")
    private val citizenTask =
        task("league_task_successfully_pickpocket_a_citizen_10_times_in_a_row")
    private val essenceTasks =
        listOf(
            200 to task("league_task_craft_200_essence_into_runes"),
            2500 to task("league_task_craft_2500_essence_into_runes"),
        )

    private val aprons = objs("obj.white_apron", "obj.brown_apron", "obj.golden_apron")
    private val rawKarambwan = "obj.tbwt_raw_karambwan".asRSCM(RSCMType.OBJ)
    private val citizens = ThievingPickpocketRow.getRow("dbrow.thieving_pickpocket_citizen")

    override fun ScriptContext.startup() {
        tasks.claim(
            pouchCoinsTask,
            pouchStackTask,
            apronTask,
            cookStreakTask,
            karambwanTask,
            citizenTask,
            *essenceTasks.map { it.second }.toIntArray(),
        )
        onEvent<SkillingActionCompleteEvent> {
            val product = context as? SkillingActionContext.Product ?: return@onEvent
            if (product.isBonus) {
                return@onEvent
            }
            when (val source = product.source) {
                is SkillingProductSource.CoinPouchOpening -> player.onPouchesOpened(product)
                is SkillingProductSource.Cooking -> player.onCook(source)
                is SkillingProductSource.Pickpocketing -> player.onPickpocket(source)
                is SkillingProductSource.Runecrafting -> player.onRunecraft(product.inputCount)
                else -> Unit
            }
        }
        onEvent<PlayerActivityEvent> {
            if (activity == PlayerActivity.FailPickpocket) {
                VarPlayerIntMapSetter.set(player, CITIZEN_STREAK, 0)
            }
        }
    }

    private fun Player.onPouchesOpened(product: SkillingActionContext.Product) {
        if (product.count >= 800) {
            tasks.complete(this, pouchCoinsTask)
        }
        if (product.inputCount >= 28) {
            tasks.complete(this, pouchStackTask)
        }
    }

    private fun Player.onCook(source: SkillingProductSource.Cooking) {
        if (worn.any { it != null && it.id in aprons }) {
            tasks.complete(this, apronTask)
        }
        streak(COOK_STREAK, !source.burnt, 5, cookStreakTask)
        if (source.food.input.id == rawKarambwan) {
            streak(KARAMBWAN_STREAK, !source.burnt, 20, karambwanTask)
        }
    }

    private fun Player.onPickpocket(source: SkillingProductSource.Pickpocketing) {
        val type = source.npc.type
        if (type.category in citizens.categories || citizens.npcs.any { it.id == type.id }) {
            streak(CITIZEN_STREAK, true, 10, citizenTask)
        }
    }

    private fun Player.onRunecraft(essence: Int) {
        val cap = essenceTasks.last().first
        val crafted = (vars[ESSENCE_COUNTER] + essence).coerceAtMost(cap)
        VarPlayerIntMapSetter.set(this, ESSENCE_COUNTER, crafted)
        for ((needed, task) in essenceTasks) {
            if (crafted >= needed) {
                tasks.complete(this, task)
            }
        }
    }

    private fun Player.streak(varbit: String, success: Boolean, needed: Int, task: Int) {
        if (!success) {
            VarPlayerIntMapSetter.set(this, varbit, 0)
        } else if (advance(varbit, needed) >= needed) {
            tasks.complete(this, task)
        }
    }

    private companion object {
        const val COOK_STREAK = "varbit.league_counter_cook_streak"
        const val KARAMBWAN_STREAK = "varbit.league_karambwan_success"
        const val CITIZEN_STREAK = "varbit.league_task_pickpocket_successes_in_a_row"
        const val ESSENCE_COUNTER = "varbit.league_counter_craft_essence"
    }
}

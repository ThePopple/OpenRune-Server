package org.rsmod.content.events.demonicpacts.tasks

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.combat.commons.magic.Spellbook
import org.rsmod.api.droptable.ClueTier
import org.rsmod.api.player.bonus.WornBonuses
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.player.vars.PlayerVarChangedEvent
import org.rsmod.api.player.vars.PlayerVarWatch
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerEquip
import org.rsmod.api.script.onVarChanged
import org.rsmod.api.table.herblore.HerbloreCleaningRow
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class MiscLeagueTasks
@Inject
constructor(
    private val tasks: LeagueTasks,
    private val areas: AreaChecker,
    private val wornBonuses: WornBonuses,
) : PluginScript() {
    override val worldTypes = listOf(WorldType.DEMONIC_PACTS_LEAGUE)

    private val runTask = task("league_task_turn_off_your_run")
    private val steelTask = task("league_task_smith_steel_in_kourend_castle")
    private val degrimeTask = task("league_task_cast_degrime_spell_full_clean")
    private val prayerBonusTasks =
        listOf(
            15 to task("league_task_reach_a_prayer_bonus_of_15"),
            30 to task("league_task_reach_a_prayer_bonus_of_30"),
        )
    private val tzhaarDiamondTask = task("league_task_pickpocket_a_diamond_from_a_tzhaar")
    private val heroClueTask = task("league_task_pickpocket_clue_from_hero")
    private val gauntletTimeTask = task("league_task_corrupted_gauntlet_430")
    private val lunarTask = task("league_task_switch_to_the_lunar_spellbook")
    private val redwoodShaftsTask = task("league_task_fletch_250_redwood_logs_into_arrow_shafts")

    private val heroes = npcs("npc.hero", "npc.hero_f", "npc.hero_variant01")
    private val steelBar = "obj.steel_bar".asRSCM(RSCMType.OBJ)
    private val kourendCastle = "area.league_kourend_castle".asRSCM(RSCMType.AREA)
    private val redwoodLogs = "obj.redwood_logs".asRSCM(RSCMType.OBJ)
    private val arrowShaft = "obj.arrow_shaft".asRSCM(RSCMType.OBJ)
    private val runVarp = "varp.option_run".asRSCM(RSCMType.VARP)

    override fun ScriptContext.startup() {
        tasks.claim(
            runTask,
            steelTask,
            redwoodShaftsTask,
            degrimeTask,
            tzhaarDiamondTask,
            heroClueTask,
            gauntletTimeTask,
            lunarTask,
            *prayerBonusTasks.map { it.second }.toIntArray(),
        )

        onPlayerEquip {
            val bonus = wornBonuses.prayerBonus(player)
            for ((needed, task) in prayerBonusTasks) {
                if (bonus >= needed) {
                    tasks.complete(player, task)
                }
            }
        }

        onVarChanged("varp.gauntlet_best_time_hm") {
            if (value in 1 until GAUNTLET_TICKS) {
                tasks.complete(player, gauntletTimeTask)
            }
        }
        onVarChanged("varbit.spellbook") {
            if (value == Spellbook.Lunars.varValue) {
                tasks.complete(player, lunarTask)
            }
        }

        PlayerVarWatch.watch(runVarp)
        onEvent<PlayerVarChangedEvent> {
            if (varp == runVarp && previous == RUN && value != RUN) {
                tasks.complete(player, runTask)
            }
        }

        onEvent<SkillingActionCompleteEvent> {
            val cast = context as? SkillingActionContext.SpellCast
            if (cast != null && cast.spell.gameval == DEGRIME_SPELL) {
                if (player.cleanableHerbs() >= DEGRIME_FULL_CLEAN) {
                    tasks.complete(player, degrimeTask)
                }
                return@onEvent
            }
            val product = context as? SkillingActionContext.Product ?: return@onEvent
            when (val source = product.source) {
                is SkillingProductSource.Anvil ->
                    if (source.bar.output.id == steelBar && areas.inArea(kourendCastle, player.coords)) {
                        tasks.complete(player, steelTask)
                    }
                is SkillingProductSource.Fletching ->
                    if (
                        product.item.asRSCM(RSCMType.OBJ) == arrowShaft &&
                            source.inputs.any { it.id == redwoodLogs } &&
                            player.advance(REDWOOD_COUNTER, REDWOOD_LOGS) >= REDWOOD_LOGS
                    ) {
                        tasks.complete(player, redwoodShaftsTask)
                    }
                is SkillingProductSource.Pickpocketing -> {
                    if (product.item == UNCUT_DIAMOND) {
                        tasks.complete(player, tzhaarDiamondTask)
                    }
                    val items = product.byproducts + product.item
                    if (source.npc.type.id in heroes && ClueTier.Elite.boxObj in items) {
                        tasks.complete(player, heroClueTask)
                    }
                }
                else -> Unit
            }
        }
    }

    private fun Player.cleanableHerbs(): Int =
        HerbloreCleaningRow.all().sumOf { row ->
            val canClean = row.statReq.all { (stat, level) -> statBase(stat.internalName) >= level }
            if (canClean) inv.count(row.input.internalName) else 0
        }

    private companion object {
        const val RUN = 1

        /** 4:30, which the time has to beat. */
        const val GAUNTLET_TICKS = 450
        const val UNCUT_DIAMOND = "obj.uncut_diamond"
        const val DEGRIME_FULL_CLEAN = 26
        const val DEGRIME_SPELL = "obj.placeholder_skillpethunter_black"
        const val REDWOOD_LOGS = 250
        const val REDWOOD_COUNTER = "varbit.league_redwood_logs_made_into_arrow_shafts"
    }
}

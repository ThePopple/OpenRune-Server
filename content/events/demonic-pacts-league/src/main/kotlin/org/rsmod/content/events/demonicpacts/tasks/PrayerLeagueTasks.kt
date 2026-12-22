package org.rsmod.content.events.demonicpacts.tasks

import jakarta.inject.Inject
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.prayer.PrayerSkillAction
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onVarChanged
import org.rsmod.content.events.leaguetasks.LeagueNearbyLocs
import org.rsmod.content.events.leaguetasks.LeagueTasks
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class PrayerLeagueTasks
@Inject
constructor(
    private val tasks: LeagueTasks,
    private val areas: AreaChecker,
    private val nearbyLocs: LeagueNearbyLocs,
) : PluginScript() {
    override val worldTypes = listOf(WorldType.DEMONIC_PACTS_LEAGUE)

    private val nearAltarTask = task("league_task_activate_a_prayer_near_an_altar")
    private val hosidiusTask = task("league_task_restore_14_prayer_points_in_hosidius")
    private val ashesTask = task("league_task_scatter_some_ashes_in_yamas_lair")

    override fun ScriptContext.startup() {
        tasks.claim(nearAltarTask, hosidiusTask, ashesTask)

        onVarChanged("varbit.prayer_allactive") {
            if (value and previous.inv() != 0 && player.isNearAltar()) {
                tasks.complete(player, nearAltarTask)
            }
        }

        onEvent<PlayerActivityEvent> {
            if (
                activity == PlayerActivity.AltarRecharge &&
                    amount == HOSIDIUS_POINTS &&
                    areas.inArea("area.league_hosidius", player.coords)
            ) {
                tasks.complete(player, hosidiusTask)
            }
        }

        onEvent<SkillingActionCompleteEvent> {
            val prayer = context as? SkillingActionContext.Prayer ?: return@onEvent
            val bury = prayer.action as? PrayerSkillAction.BuryComplete ?: return@onEvent
            if (bury.ashes && areas.inArea("area.league_yamas_lair", player.coords)) {
                tasks.complete(player, ashesTask)
            }
        }
    }

    private fun Player.isNearAltar(): Boolean =
        nearbyLocs.find(this, NEAR_DISTANCE).any { loc ->
            (0 until OP_COUNT).any { loc.actions.getOpOrNull(it) in PRAY_OPS }
        }

    private companion object {
        const val NEAR_DISTANCE = 5
        const val HOSIDIUS_POINTS = 14
        const val OP_COUNT = 5
        val PRAY_OPS = setOf("Pray", "Pray-at")
    }
}

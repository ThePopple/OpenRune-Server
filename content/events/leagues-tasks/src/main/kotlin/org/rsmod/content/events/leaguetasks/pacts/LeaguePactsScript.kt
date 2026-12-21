package org.rsmod.content.events.leaguetasks.pacts

import jakarta.inject.Inject
import org.rsmod.api.config.constants
import org.rsmod.api.player.events.PlayerLevelEvents
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.ui.IfScriptArgs
import org.rsmod.api.player.ui.ifCloseOverlay
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onIfOverlayButton
import org.rsmod.api.script.onIfScriptTrigger
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.content.events.leaguetasks.LeagueTaskCompletedEvent
import org.rsmod.content.events.leaguetasks.tutorial.LeagueMenu
import org.rsmod.content.events.leaguetasks.tutorial.LeagueTutorial
import org.rsmod.events.EventBus
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class LeaguePactsScript
@Inject
constructor(
    private val pacts: LeaguePacts,
    private val tutorial: LeagueTutorial,
    private val eventBus: EventBus,
    private val defence: PactDefenceBoost,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueTaskCompletedEvent> {
            if (pacts.awardsPact(task)) {
                player.awardPact()
            }
        }

        onPlayerLogin {
            pacts.grantFreeResets(player)
            defence.topUp(player)
        }
        onEvent<LeaguePactsSpentEvent> { defence.topUp(player) }
        onEvent<PlayerLevelEvents.Advanced> { defence.topUp(player) }

        onIfOverlayButton("component.league_side_panel:mastery_button") {
            if (!tutorial.takesMenuButton(player, LeagueMenu.Pacts)) {
                pacts.openTree(player)
            }
        }

        onIfOverlayButton("component.talent_tree:frame") {
            if (it.comsub == CLOSE_SUB) {
                player.ifCloseOverlay("interface.talent_tree", eventBus)
            }
        }

        onIfScriptTrigger<SpendArgs>("component.talent_tree:data_layer") { spend(it.nodes) }
        onIfScriptTrigger<ResetArgs>("component.talent_tree:perm_floating_panel_content") {
            reset()
        }
    }

    private fun Player.awardPact() {
        pacts.award(this)
        // Jagex pluralises on points earned, not points left: "1 Demonic Pacts" after the first.
        val noun = if (pacts.earned(this) > 1) "Demonic Pacts" else "Demonic Pact"
        mes(
            "<col=229628>Congratulations, you've earned a Demonic Pact! " +
                "You now have ${pacts.available(this)} $noun to spend.</col>"
        )
    }

    private suspend fun ProtectedAccess.spend(nodes: IntArray) {
        if (!pacts.spend(player, nodes)) {
            return
        }
        vars[BUSY] = 1
        val female = player.appearance.bodyType == constants.bodytype_b
        anim(if (female) "seq.human_relic_unlock_female" else "seq.human_relic_unlock")
        spotanim("spotanim.leagues_6_mastery_unlock", height = UNLOCK_SPOTANIM_HEIGHT)
        player.ifCloseOverlay("interface.talent_tree", eventBus)
        soundSynth("synth.relic_unlock_pulsing", delay = 8)
        soundSynth("synth.relic_unlock_spinning_hover", delay = 44)
        soundSynth("synth.relic_unlock_absorb", delay = 80)
        soundSynth("synth.relic_unlock_high_sound_2", delay = 104)
        delay(UNLOCK_DELAY)
        vars[BUSY] = 0
        publish(LeaguePactsSpentEvent(player, nodes))
    }

    private suspend fun ProtectedAccess.reset() {
        if (!pacts.canReset(player)) {
            mes("You have no pacts to reset.")
            return
        }
        // UNVERIFIED: the league asks for confirmation, but its wording is not recorded.
        val confirmed = choice2("Yes, reset them.", true, "No.", false, "Reset all of your pacts?")
        val defenceLevels = defence.levels(player)
        if (!confirmed || !pacts.reset(player)) {
            return
        }
        defence.remove(player, defenceLevels)
        mes("Your pacts have been reset. You have ${pacts.available(player)} to spend.")
        pacts.openTree(player)
    }

    internal class ResetArgs : IfScriptArgs

    internal class SpendArgs(val nodes: IntArray) : IfScriptArgs

    private companion object {
        const val CLOSE_SUB = 11
        const val UNLOCK_SPOTANIM_HEIGHT = 92
        const val UNLOCK_DELAY = 5
        const val BUSY = "varbit.busy"
    }
}

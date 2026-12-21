package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** The Minion relic, whose whistle is granted but does nothing. */
class UnbuiltRelicsScript @Inject constructor() : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(WHISTLE)
            }
        }

        onOpHeld1(WHISTLE) { notImplemented() }
        onOpHeld2(WHISTLE) { notImplemented() }
        onOpHeld3(WHISTLE) { notImplemented() }
        onOpHeld4(WHISTLE) { notImplemented() }
        onOpHeld5(WHISTLE) { destroyRelicItem(it) }
    }

    // TODO: the minion, see docs/league-relics.md
    private fun ProtectedAccess.notImplemented() {
        mes("Not implemented.")
    }

    private companion object {
        const val RELIC = "Minion"
        const val WHISTLE = "obj.league_guardian_summon"
    }
}

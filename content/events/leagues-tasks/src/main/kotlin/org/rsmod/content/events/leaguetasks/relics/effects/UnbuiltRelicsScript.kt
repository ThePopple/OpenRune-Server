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

/** Relics whose items are granted but do nothing. */
class UnbuiltRelicsScript @Inject constructor() : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            ITEMS[relic.name]?.let { player.grantRelicItem(it) }
        }

        for (item in ITEMS.values) {
            onOpHeld1(item) { notImplemented() }
            onOpHeld3(item) { notImplemented() }
            onOpHeld5(item) { destroyRelicItem(it) }
        }
        onOpHeld2(WHISTLE) { notImplemented() }
        onOpHeld4(WHISTLE) { notImplemented() }
    }

    // TODO: the bell's butler and the minion, see docs/league-relics.md
    private fun ProtectedAccess.notImplemented() {
        mes("Not implemented.")
    }

    private companion object {
        const val BELL = "obj.league_butlers_bell"
        const val WHISTLE = "obj.league_guardian_summon"

        val ITEMS = mapOf("Butler's Bell" to BELL, "Minion" to WHISTLE)
    }
}

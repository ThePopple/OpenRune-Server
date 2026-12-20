package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpWorn1
import org.rsmod.api.script.onOpWorn2
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Bank Heist, Evil Eye, Map of Alacrity and Butler's Bell: the items are granted but do nothing. */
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
        for (item in WEARABLE) {
            onOpWorn1(item) { notImplemented() }
            onOpWorn2(item) { notImplemented() }
        }
    }

    // TODO: teleport destinations, map screen and the bell's butler, see docs/league-relics.md
    private fun ProtectedAccess.notImplemented() {
        mes("Not implemented.")
    }

    private companion object {
        const val BRIEFCASE = "obj.league_bank_heist_teleport"
        const val EVIL_EYE = "obj.league_evil_eye_necklace"
        const val MAP = "obj.league_agility_map"
        const val BELL = "obj.league_butlers_bell"

        val ITEMS =
            mapOf(
                "Bank Heist" to BRIEFCASE,
                "Evil Eye" to EVIL_EYE,
                "Map of Alacrity" to MAP,
                "Butler's Bell" to BELL,
            )
        val WEARABLE = listOf(BRIEFCASE, EVIL_EYE)
    }
}

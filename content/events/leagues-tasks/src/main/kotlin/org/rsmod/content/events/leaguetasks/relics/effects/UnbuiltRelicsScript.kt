package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.script.onOpWorn4
import org.rsmod.api.script.onOpWorn5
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
            if (item == MUSHROOM) {
                onOpHeld2(item) { notImplemented() }
            } else {
                onOpHeld1(item) { notImplemented() }
            }
            onOpHeld3(item) { notImplemented() }
            onOpHeld5(item) { destroyRelicItem(it) }
        }
        onOpHeld2(WHISTLE) { notImplemented() }
        onOpHeld4(WHISTLE) { notImplemented() }
        for (item in WEARABLE) {
            onOpWorn2(item) { notImplemented() }
            onOpWorn3(item) { notImplemented() }
            onOpWorn4(item) { notImplemented() }
            onOpWorn5(item) { notImplemented() }
        }
    }

    // TODO: teleport destinations, map screen, the bell's butler and the minion, see docs/league-relics.md
    private fun ProtectedAccess.notImplemented() {
        mes("Not implemented.")
    }

    private companion object {
        const val BRIEFCASE = "obj.league_bank_heist_teleport"
        const val EVIL_EYE = "obj.league_evil_eye_necklace"
        const val MAP = "obj.league_agility_map"
        const val BELL = "obj.league_butlers_bell"
        const val WHISTLE = "obj.league_guardian_summon"
        const val MUSHROOM = "obj.league_trailblazer_fairys_flight_teleport"

        val ITEMS =
            mapOf(
                "Bank Heist" to BRIEFCASE,
                "Evil Eye" to EVIL_EYE,
                "Map of Alacrity" to MAP,
                "Butler's Bell" to BELL,
                "Nature's Accord" to MUSHROOM,
                "Minion" to WHISTLE,
            )
        val WEARABLE = listOf(BRIEFCASE, EVIL_EYE, MUSHROOM)
    }
}

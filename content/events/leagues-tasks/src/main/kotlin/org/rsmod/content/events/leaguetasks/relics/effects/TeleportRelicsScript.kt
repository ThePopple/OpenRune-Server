package org.rsmod.content.events.leaguetasks.relics.effects

import jakarta.inject.Inject
import org.rsmod.api.config.refs.params
import org.rsmod.api.player.events.interact.HeldObjEvents
import org.rsmod.api.player.output.mes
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

/** Bank Heist, Evil Eye and Map of Alacrity: the items are granted, their teleports are not built. */
class TeleportRelicsScript @Inject constructor() : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            ITEMS[relic.name]?.let { player.grantRelicItem(it) }
        }

        for (item in ITEMS.values) {
            onOpHeld1(item) { notImplemented() }
            onOpHeld3(item) { notImplemented() }
            onOpHeld5(item) { destroy(it) }
        }
        for (item in WEARABLE) {
            onOpWorn1(item) { notImplemented() }
            onOpWorn2(item) { notImplemented() }
        }
    }

    private fun ProtectedAccess.notImplemented() {
        mes("Not implemented.")
    }

    private suspend fun ProtectedAccess.destroy(event: HeldObjEvents.Op5) {
        val item = event.type.gameval
        val header = event.type.param(params.destroy_note_title)
        val text = event.type.param(params.destroy_note_desc)
        if (!confirmDestroy(item, event.obj.count, header, text)) {
            return
        }
        invDel(event.inventory, item, count = event.obj.count, slot = event.slot)
    }

    private companion object {
        const val BRIEFCASE = "obj.league_bank_heist_teleport"
        const val EVIL_EYE = "obj.league_evil_eye_necklace"
        const val MAP = "obj.league_agility_map"

        val ITEMS =
            mapOf("Bank Heist" to BRIEFCASE, "Evil Eye" to EVIL_EYE, "Map of Alacrity" to MAP)
        val WEARABLE = listOf(BRIEFCASE, EVIL_EYE)
    }
}

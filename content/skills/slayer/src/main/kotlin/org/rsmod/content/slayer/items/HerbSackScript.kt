package org.rsmod.content.slayer.items

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.config.refs.params
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.events.PlayerObjTakePrepareEvent
import org.rsmod.api.player.events.interact.HeldObjEvents
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpHeldU
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class HerbSackScript @Inject constructor(private val herbs: HerbSack) : PluginScript() {
    override fun ScriptContext.startup() {
        for (sack in SACKS) {
            for (form in listOf(sack.closed, sack.open)) {
                onOpHeld1(form) { fillHerbs(herbs, LABEL, sack.capacity) }
                onOpHeld3(form) { checkHerbs(herbs, LABEL) }
                onOpHeld4(form) { withdrawHerbs(herbs, LABEL) }
                onOpHeld5(form) { destroy(it) }
            }
            onOpHeld2(sack.closed) { swap(it, sack.open) }
            onOpHeld2(sack.open) { swap(it, sack.closed) }
        }
        onOpHeldU(SPIDER_SILK, SMALL.closed) { upgrade(SMALL.closed, LARGE.closed) }
        onOpHeldU(SPIDER_SILK, SMALL.open) { upgrade(SMALL.open, LARGE.open) }
        onEvent<PlayerObjTakePrepareEvent> {
            val sack = SACKS.lastOrNull { it.open in player.inv } ?: return@onEvent
            if (store == null && herbs.herb(item.id) != null) {
                store = HerbSackStore(herbs, player, sack.capacity)
            }
        }
    }

    private fun ProtectedAccess.swap(event: HeldObjEvents.Op2, replacement: String) {
        invReplaceSlot(event.inventory, event.slot, count = 1, replacement = replacement.type())
    }

    private fun ProtectedAccess.upgrade(from: String, to: String) {
        val merged =
            player.invTransaction(inv) {
                val sack = select(inv)
                delete(sack, SPIDER_SILK.asRSCM(RSCMType.OBJ), 1)
                delete(sack, from.asRSCM(RSCMType.OBJ), 1)
                add(sack, to.asRSCM(RSCMType.OBJ), 1)
            }
        if (merged.success) {
            mes("You line the herb sack with the pristine spider silk.")
        }
    }

    private suspend fun ProtectedAccess.destroy(event: HeldObjEvents.Op5) {
        val header = event.type.param(params.destroy_note_title)
        val text = event.type.param(params.destroy_note_desc)
        if (!confirmDestroy(event.type.internalName, event.obj.count, header, text)) {
            return
        }
        if (invDel(event.inventory, event.type.internalName, count = 1, slot = event.slot).success) {
            herbs.clear(player)
        }
    }

    private fun String.type() = checkNotNull(ServerCacheManager.getItem(this))

    private data class Sack(val closed: String, val open: String, val capacity: Int)

    private companion object {
        const val LABEL = "herb sack"
        const val SPIDER_SILK = "obj.slayer_spider_silk"
        val SMALL =
            Sack("obj.slayer_herb_sack", "obj.slayer_herb_sack_open", HerbSack.CAPACITY)
        val LARGE =
            Sack(
                "obj.slayer_herb_sack_silk",
                "obj.slayer_herb_sack_silk_open",
                HerbSack.LARGE_CAPACITY,
            )
        val SACKS = listOf(SMALL, LARGE)
    }
}

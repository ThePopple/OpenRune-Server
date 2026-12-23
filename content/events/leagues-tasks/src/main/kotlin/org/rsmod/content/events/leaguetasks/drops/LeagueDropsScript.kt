package org.rsmod.content.events.leaguetasks.drops

import dev.openrune.types.ItemServerType
import dev.openrune.types.enums.enum
import jakarta.inject.Inject
import org.rsmod.api.player.events.LootItem
import org.rsmod.api.player.events.LootSource
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onPlayerLootPrepare
import org.rsmod.content.drops.hasObjInInventoryOrBank
import org.rsmod.content.interfaces.collectionlog.CollectionLog
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class LeagueDropsScript @Inject constructor(private val random: GameRandom) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val finished: Map<String, String> =
        enum<ItemServerType, ItemServerType>("league_finished_drops")
            .filterValuesNotNull()
            .backing
            .entries
            .associate { it.key.gameval to it.value.gameval }

    override fun ScriptContext.startup() {
        onPlayerLootPrepare {
            val fromNex = (source as? LootSource.Npc)?.npc?.type?.gameval in NEX
            for (loot in items) {
                if (fromNex && loot.item == "obj.nihil_shard") {
                    loot.count *= NEX_SHARD_MULTIPLIER
                }
                if (loot.item in SOULREAPER_PIECES) {
                    loot.item = player.nextSoulreaperPiece()
                } else {
                    player.finish(loot)
                }
            }
        }
    }

    /** The collection log lists the component. Loot held back by a boss is logged when claimed. */
    private fun Player.finish(loot: LootItem) {
        val component = loot.item
        loot.item = finished[component] ?: return
        if (loot.destination == null || loot.destination === inv) {
            CollectionLog.grant(this, component, loot.count)
        }
    }

    /** Any boss can drop any piece, with no repeats until all four are held. */
    private fun Player.nextSoulreaperPiece(): String {
        val missing = SOULREAPER_PIECES.filterNot(::hasObjInInventoryOrBank)
        return random.pick(missing.ifEmpty { SOULREAPER_PIECES })
    }

    private companion object {
        const val NEX_SHARD_MULTIPLIER = 2
        val NEX = setOf("npc.nex", "npc.nex_soulsplit", "npc.nex_deflect", "npc.nex_dying")
        val SOULREAPER_PIECES =
            listOf(
                "obj.soulreaper_axe_eye",
                "obj.soulreaper_axe_head",
                "obj.soulreaper_axe_lure",
                "obj.soulreaper_axe_staff",
            )
    }
}

package org.rsmod.content.areas.wilderness.locs

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLocU
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val FORGE = "loc.wilderness_volcanoforge"
private const val FORGE_TICKS = 4

private val MALEDICTION_SHARDS =
    listOf("obj.malediction_shard1", "obj.malediction_shard2", "obj.malediction_shard3")
private val ODIUM_SHARDS = listOf("obj.odium_shard1", "obj.odium_shard2", "obj.odium_shard3")

class VolcanicForgeScript : PluginScript() {
    override fun ScriptContext.startup() {
        for (shard in MALEDICTION_SHARDS) {
            onOpLocU(FORGE, shard) { forgeWard(MALEDICTION_SHARDS, "obj.malediction_ward") }
        }
        for (shard in ODIUM_SHARDS) {
            onOpLocU(FORGE, shard) { forgeWard(ODIUM_SHARDS, "obj.odium_ward") }
        }
    }
}

suspend fun ProtectedAccess.forgeWard(shards: List<String>, ward: String) {
    if (shards.any { it !in inv }) {
        mes("You need all three shards of the shield to forge it back together.")
        return
    }
    anim("seq.human_furnace")
    soundSynth("synth.furnace")
    delay(FORGE_TICKS)
    val forged =
        player.invTransaction(inv) {
            val target = select(inv)
            for (shard in shards) {
                delete(target, shard.asRSCM(RSCMType.OBJ), count = 1)
            }
            add(target, ward.asRSCM(RSCMType.OBJ), count = 1)
        }
    if (forged.success) {
        mes(
            "You forge the shield pieces together in the chambers of fire and are blown back by " +
                "the intense heat.",
        )
    }
}

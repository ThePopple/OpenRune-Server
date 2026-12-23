package org.rsmod.content.areas.city.taverley.locs

import dev.openrune.ServerCacheManager
import org.rsmod.api.player.hook.TeleportType
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc1
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** The two cell doors either side of the jailer's corridor in Taverley Dungeon. */
class JailDoor : PluginScript() {
    override fun ScriptContext.startup() {
        onOpLoc1(checkNotNull(ServerCacheManager.getObject(DOOR))) { open(it.loc) }
    }

    private suspend fun ProtectedAccess.open(door: BoundLocInfo) {
        val cellSide = if (door.coords.z == SOUTH_DOOR_Z) -1 else 1
        val inCell = coords.z != door.coords.z
        // UNVERIFIED: the wording, and that the key is kept.
        if (!inCell && "obj.jail_key" !in inv) {
            mes("The door is locked.")
            return
        }
        arriveDelay()
        val dest = if (inCell) door.coords else door.coords.translateZ(cellSide)
        telejump(dest, TeleportType.Shortcut)
    }

    private companion object {
        // This door has no gameval name.
        const val DOOR = 2631
        const val SOUTH_DOOR_Z = 9690
    }
}

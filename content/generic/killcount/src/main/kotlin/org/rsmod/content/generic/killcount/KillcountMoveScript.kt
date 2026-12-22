package org.rsmod.content.generic.killcount

import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Carries over kills saved before these bosses used the cache's own kill count varps. */
public class KillcountMoveScript : PluginScript() {
    override fun ScriptContext.startup() {
        onPlayerLogin {
            player.move("varp.kc_amoxliatl", "varp.total_amoxliatl_kills")
            player.move("varp.kc_thermonuclear_smoke_devil", "varp.total_thermy_kills")
        }
    }

    private fun Player.move(from: String, to: String) {
        val kills = vars[from]
        if (kills > 0) {
            VarPlayerIntMapSetter.set(this, to, vars[to] + kills)
            VarPlayerIntMapSetter.set(this, from, 0)
        }
    }
}

package org.rsmod.content.other.diaries

import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpHeld1
import org.rsmod.content.quest.manager.chooseLampSkill
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class DiaryLampScript : PluginScript() {
    override fun ScriptContext.startup() {
        for (lamp in DiaryFiles.lamps()) {
            onOpHeld1(lamp.obj) { rub(lamp) }
        }
    }

    private suspend fun ProtectedAccess.rub(lamp: LampToml) {
        val stat =
            chooseLampSkill("Choose the stat you wish to be advanced!", lamp.level) ?: return
        if (statBase(stat) < lamp.level) {
            mes("You need at least level ${lamp.level} in that skill to use this lamp on it.")
            return
        }
        if (invDel(inv, lamp.obj).failure) return
        statAdvance(stat, lamp.xp.toDouble(), rate = 1.0, globalRate = 1.0)
    }
}

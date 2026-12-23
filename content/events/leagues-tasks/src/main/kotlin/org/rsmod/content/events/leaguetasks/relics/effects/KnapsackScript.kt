package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.config.refs.params
import org.rsmod.api.invtx.invDel
import org.rsmod.api.player.events.interact.HeldBanksideEvents
import org.rsmod.api.player.events.interact.HeldObjEvents
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class KnapsackScript
@Inject
constructor(private val knapsack: Knapsack, private val toggles: LeagueRelicToggles) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        for (sack in listOf(OPEN, CLOSED)) {
            onOpHeld1(sack) { fill() }
            onOpHeld2(sack) { check() }
            onOpHeld4(sack) { dispose() }
            onOpHeld5(sack) { destroy(it) }
            onEvent<HeldBanksideEvents.Type>(sack.asRSCM(RSCMType.OBJ)) { player.emptyIntoBank() }
        }
        onOpHeld3(OPEN) { toggleOpen(from = OPEN, to = CLOSED, "You close the knapsack.") }
        onOpHeld3(CLOSED) { toggleOpen(from = CLOSED, to = OPEN, "You open the knapsack.") }
    }

    private fun ProtectedAccess.fill() {
        var filled = 0
        for (obj in inv.objs.filterNotNull().map { it.id }.distinct()) {
            val have = inv.objs.filter { it?.id == obj }.sumOf { it?.count ?: 0 }
            val room = knapsack.room(player, obj, have)
            if (room <= 0) {
                continue
            }
            val taken = player.invDel(inv, obj, room, strict = true).completed()
            if (taken > 0) {
                knapsack.add(player, obj, taken)
                filled += taken
            }
        }
        mes(
            when {
                filled > 0 -> "You fill the knapsack."
                knapsack.total(player) >= Knapsack.CAPACITY -> "Your knapsack is full."
                else -> "You have nothing you can put in the knapsack."
            }
        )
    }

    private fun ProtectedAccess.check() {
        val stacks = knapsack.stacks(player)
        if (stacks.isEmpty()) {
            mes("Your knapsack is empty.")
            return
        }
        val contents = stacks.joinToString { "${it.count} x ${name(it.obj)}" }
        mes("Your knapsack holds ${knapsack.total(player)}/${Knapsack.CAPACITY}: $contents.")
    }

    private suspend fun ProtectedAccess.dispose() {
        val stacks = knapsack.stacks(player)
        if (stacks.isEmpty()) {
            mes("Your knapsack is empty.")
            return
        }
        if (!toggles.isOn(player, CHOOSE_TOGGLE)) {
            for (stack in stacks) {
                knapsack.remove(player, stack.slot, stack.count)
            }
            mes("You dispose of everything in your knapsack.")
            return
        }
        val choices = stacks.map { "${it.count} x ${name(it.obj)}" } + "Nothing"
        val picked = stacks.getOrNull(menu("Dispose of what?", hotkeys = true, choices)) ?: return
        val current = knapsack.stacks(player).firstOrNull { it.slot == picked.slot }
        if (current == null || current.obj != picked.obj) {
            return
        }
        knapsack.remove(player, current.slot, current.count)
        mes("You dispose of the ${name(current.obj)} in your knapsack.")
    }

    private suspend fun ProtectedAccess.destroy(event: HeldObjEvents.Op5) {
        val sack = event.type.gameval
        val header = event.type.param(params.destroy_note_title)
        val text = event.type.param(params.destroy_note_desc)
        if (!confirmDestroy(sack, event.obj.count, header, text)) {
            return
        }
        invDel(event.inventory, sack, count = event.obj.count, slot = event.slot)
    }

    private fun ProtectedAccess.toggleOpen(from: String, to: String, message: String) {
        if (invReplace(inv, from, 1, to).success) {
            mes(message)
        }
    }

    private fun Player.emptyIntoBank() {
        val stacks = knapsack.stacks(this)
        if (stacks.isEmpty()) {
            mes("Your knapsack is empty.")
            return
        }
        var full = false
        for (stack in stacks) {
            val type = checkNotNull(ServerCacheManager.getItem(stack.obj))
            val added = bankAdd(type, stack.count)
            knapsack.remove(this, stack.slot, added)
            if (added < stack.count) {
                full = true
            }
        }
        mes(
            if (full) "You don't have enough space in your bank account."
            else "You empty the knapsack into your bank."
        )
    }

    private fun name(obj: Int): String = ServerCacheManager.getItem(obj)?.name ?: "unknown"

    private companion object {
        const val OPEN = "obj.barbarian_knapsack"
        const val CLOSED = "obj.barbarian_knapsack_closed"
        const val CHOOSE_TOGGLE = "dbrow.league_relic_barbarian_gathering_toggle_dispose_effect"
    }
}

package org.rsmod.content.areas.wilderness

import jakarta.inject.Inject
import kotlin.math.min
import org.rsmod.api.config.refs.params
import org.rsmod.api.obj.charges.RevenantEther
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.events.PlayerHitEvents
import org.rsmod.api.player.hands
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.utils.format.formatAmount
import org.rsmod.events.EventBus
import org.rsmod.game.entity.NpcList
import org.rsmod.game.entity.npc.NpcUid
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.Inventory
import org.rsmod.game.inv.isType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class EtherBraceletScript
@Inject
constructor(
    private val bracelet: EtherBracelet,
    private val objRepo: ObjRepository,
    private val npcList: NpcList,
    private val eventBus: EventBus,
) : PluginScript() {
    override fun ScriptContext.startup() {
        onOpHeldU(EtherBracelet.UNCHARGED, RevenantEther.OBJ) { charge(it.firstSlot) }
        onOpHeldU(EtherBracelet.CHARGED, RevenantEther.OBJ) { charge(it.firstSlot) }

        onOpHeld3(EtherBracelet.UNCHARGED) { toggleAbsorption() }
        onOpHeld4(EtherBracelet.UNCHARGED) { dismantle(it.inventory, it.slot) }

        onOpHeld3(EtherBracelet.CHARGED) { check(it.inventory[it.slot]) }
        onOpHeld4(EtherBracelet.CHARGED) { toggleAbsorption() }
        onOpHeld5(EtherBracelet.CHARGED) { uncharge(it.inventory, it.slot) }
        onOpWorn2(EtherBracelet.CHARGED) { check(player.hands) }
        onOpWorn3(EtherBracelet.CHARGED) { toggleAbsorption() }

        onEvent<PlayerHitEvents.Modify> { reduceRevenantDamage() }
    }

    private fun PlayerHitEvents.Modify.reduceRevenantDamage() {
        if (!hit.isFromNpc) {
            return
        }
        val source = hit.sourceUid?.let { NpcUid(it).resolve(npcList) } ?: return
        if (source.visType.param(params.revenant) != 0 && bracelet.block(player)) {
            hit.damage /= 4
        }
    }

    private fun ProtectedAccess.check(obj: InvObj?) {
        mes("Your bracelet has ${bracelet.stored(obj).formatAmount} charges left powering it.")
    }

    private fun ProtectedAccess.toggleAbsorption() {
        val enabled = vars[EtherBracelet.ABSORPTION_VARP] == 0
        vars[EtherBracelet.ABSORPTION_VARP] = if (enabled) 1 else 0
        if (enabled) {
            mes("Your bracelet will now absorb revenant ether from defeated revenants.")
        } else {
            mes("Your bracelet will no longer absorb revenant ether.")
        }
    }

    private suspend fun ProtectedAccess.charge(slot: Int) {
        val room = EtherBracelet.MAX_ETHER - bracelet.stored(inv[slot])
        if (room <= 0) {
            mes("Your bracelet cannot hold any more revenant ether.")
            return
        }
        val max = min(room, invTotal(inv, RevenantEther.OBJ))
        val requested =
            min(countDialog("How many ether would you like to add? (0 - ${max.formatAmount})"), max)
        applyCharge(slot, requested)
    }

    fun ProtectedAccess.applyCharge(slot: Int, requested: Int) {
        if (!bracelet.isBracelet(inv[slot])) {
            return
        }
        val stored = bracelet.stored(inv[slot])
        if (requested !in 1..EtherBracelet.MAX_ETHER - stored) {
            return
        }
        if (invDel(inv, RevenantEther.OBJ, requested).failure) {
            return
        }
        val total = stored + requested
        bracelet.store(inv, slot, total)
        mes("You add ${requested.formatAmount} revenant ether to your bracelet, giving it a total of ${total.formatAmount} charges.")
        if (total == EtherBracelet.MAX_ETHER) {
            eventBus.publish(PlayerActivityEvent(player, PlayerActivity.FullyChargeEtherBracelet))
        }
    }

    private suspend fun ProtectedAccess.uncharge(inventory: Inventory, slot: Int) {
        if (choice2("Yes.", true, "No.", false, title = "Remove all ether from the bracelet?")) {
            applyUncharge(inventory, slot)
        }
    }

    fun ProtectedAccess.applyUncharge(inventory: Inventory, slot: Int) {
        if (!inventory[slot].isType(EtherBracelet.CHARGED)) {
            return
        }
        val ether = bracelet.stored(inventory[slot])
        bracelet.store(inventory, slot, 0)
        if (ether > 0) {
            invAddOrDrop(objRepo, RevenantEther.OBJ, ether)
        }
        mes("You uncharge your bracelet and receive ${ether.formatAmount} revenant ether.")
    }

    private suspend fun ProtectedAccess.dismantle(inventory: Inventory, slot: Int) {
        if (choice2("Yes.", true, "No.", false, title = "Dismantle the bracelet?")) {
            applyDismantle(inventory, slot)
        }
    }

    fun ProtectedAccess.applyDismantle(inventory: Inventory, slot: Int) {
        if (invDel(inventory, EtherBracelet.UNCHARGED, 1, slot = slot).failure) {
            return
        }
        invAddOrDrop(objRepo, RevenantEther.OBJ, DISMANTLE_ETHER)
        mes("You dismantle the bracelet and receive $DISMANTLE_ETHER revenant ether.")
    }

    private companion object {
        const val DISMANTLE_ETHER = 250
    }
}

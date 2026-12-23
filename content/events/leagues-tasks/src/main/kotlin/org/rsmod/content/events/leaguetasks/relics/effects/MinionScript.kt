package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import org.rsmod.api.player.events.NpcKilledEvent
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.boolVarBit
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpHeldSubOp
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.script.onPlayerAttackResult
import org.rsmod.api.script.onPlayerLogout
import org.rsmod.api.script.onPlayerSoftTimer
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.type.getInvObj
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class MinionScript
@Inject
constructor(
    private val relics: LeagueRelics,
    private val minion: LeagueMinion,
    private val looter: LeagueMinionLooter,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private var Player.aoeDisabled by boolVarBit("varbit.league_guardian_aoe_disabled")
    private var Player.followDisabled by boolVarBit("varbit.league_guardian_follow_disabled")
    private var Player.lootingDisabled by boolVarBit("varbit.league_guardian_pickup_items_disabled")
    private var Player.notingDisabled by boolVarBit("varbit.league_guardian_pickup_noted_disabled")
    private var Player.minimumValue by intVarp("varp.league_guardian_pickup_value")

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(WHISTLE)
            }
        }

        onOpHeld1(WHISTLE) { blow() }
        onOpHeld2(WHISTLE) { banish() }
        onOpHeld3(WHISTLE) { rules() }
        onOpHeldSubOp(WHISTLE) {
            when (it.subop) {
                SUBOP_AREA -> toggleArea()
                SUBOP_FOLLOW -> toggleFollow()
                SUBOP_LOOTING -> looting()
            }
        }
        onOpHeld4(WHISTLE) { check() }
        onOpHeld5(WHISTLE) { destroyRelicItem(it) }
        onOpHeldU(WHISTLE) { offer(it.secondSlot) }

        onPlayerAttackResult { (target as? Npc)?.let { minion.assist(player, it) } }
        onPlayerSoftTimer(TIMER) {
            if (!minion.tick(player)) {
                player.clearSoftTimer(TIMER)
            }
        }
        onEvent<NpcKilledEvent> {
            if (isHero && minion.find(player) != null) {
                looter.loot(player, npc)
            }
        }
        onPlayerLogout { minion.dismiss(player) }
    }

    private fun ProtectedAccess.blow() {
        if (!relics.has(player, RELIC)) {
            mes("Nothing answers the whistle.")
            return
        }
        minion.summon(player)
        player.softTimer(TIMER, 1)
        mes("Your minion will fight beside you for ${minion.minutesLeft(player)} minutes.")
    }

    private fun ProtectedAccess.banish() {
        if (minion.find(player) == null) {
            mes("You don't have a minion to banish.")
            return
        }
        minion.dismiss(player)
        mes("You banish your minion.")
    }

    private fun ProtectedAccess.check() {
        val given = minion.offered(player)
        val names = given.mapNotNull { ServerCacheManager.getItem(it)?.name }
        mes("Your minion's max hit is ${minion.maxHit(player)}.")
        if (names.isEmpty()) {
            mes("It has not been given any Zamorak items.")
        } else {
            mes("It has been given: ${names.joinToString()} (${given.size}/$MAX_OFFERINGS).")
        }
        if (minion.find(player) != null) {
            mes("It will stay for another ${minion.minutesLeft(player)} minutes.")
        }
    }

    private suspend fun ProtectedAccess.rules() {
        val area = "Area of effect: ${onOff(!player.aoeDisabled)}"
        val follow = "Follow: ${onOff(!player.followDisabled)}"
        when (menu("Minion rules", area, follow, "Looting", hotkeys = true)) {
            0 -> toggleArea()
            1 -> toggleFollow()
            2 -> looting()
        }
    }

    private fun ProtectedAccess.toggleArea() {
        player.aoeDisabled = !player.aoeDisabled
        mes("Your minion's area attacks are now ${onOff(!player.aoeDisabled)}.")
    }

    private fun ProtectedAccess.toggleFollow() {
        player.followDisabled = !player.followDisabled
        mes(
            if (player.followDisabled) "Your minion will stay where it is."
            else "Your minion will follow you."
        )
    }

    private suspend fun ProtectedAccess.looting() {
        val picked =
            menu(
                "Minion looting",
                "Pick up items: ${onOff(!player.lootingDisabled)}",
                "Note items: ${onOff(!player.notingDisabled)}",
                "Minimum value: ${player.minimumValue} coins",
                hotkeys = true,
            )
        when (picked) {
            0 -> {
                player.lootingDisabled = !player.lootingDisabled
                mes("Your minion's looting is now ${onOff(!player.lootingDisabled)}.")
            }
            1 -> {
                player.notingDisabled = !player.notingDisabled
                mes("Your minion's noting of items is now ${onOff(!player.notingDisabled)}.")
            }
            2 -> {
                ifClose()
                player.minimumValue = countDialog("Pick up items worth at least:")
                mes("Your minion will leave items worth less than ${player.minimumValue} coins.")
            }
        }
    }

    private suspend fun ProtectedAccess.offer(slot: Int) {
        val obj = player.inv[slot] ?: return
        val type = getInvObj(obj)
        if (type.isCert) {
            mes("Your minion has no use for paper.")
            return
        }
        if (!minion.isOffering(type)) {
            mes("Your minion is only interested in Zamorak's equipment.")
            return
        }
        val given = minion.offered(player)
        if (type.id in given) {
            mes("Your minion has already been given one of those.")
            return
        }
        if (given.size >= MAX_OFFERINGS) {
            mes("Your minion has been given all the items it can use.")
            return
        }
        val destroy = choice2("Yes, destroy it.", true, "No.", false, "Give away your ${type.name}?")
        if (!destroy || !minion.offer(player, slot, obj)) {
            return
        }
        mes("Your minion consumes the ${type.name}. Its max hit is now ${minion.maxHit(player)}.")
    }

    private fun onOff(on: Boolean): String = if (on) "on" else "off"

    private companion object {
        const val RELIC = "Minion"
        const val WHISTLE = "obj.league_guardian_summon"
        const val TIMER = "timer.league_minion"
        const val MAX_OFFERINGS = LeagueMinion.MAX_OFFERINGS

        // The client numbers subops from zero; the obj config lists them from one.
        const val SUBOP_AREA = 0
        const val SUBOP_FOLLOW = 1
        const val SUBOP_LOOTING = 2
    }
}

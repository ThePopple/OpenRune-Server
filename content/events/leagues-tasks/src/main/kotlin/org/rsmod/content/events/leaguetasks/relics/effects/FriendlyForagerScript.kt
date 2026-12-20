package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import org.rsmod.api.config.refs.params
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.invtx.invDel
import org.rsmod.api.player.events.interact.HeldObjEvents
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.statAdvance
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld2
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onPlayerSkillAttempt
import org.rsmod.api.table.PotionRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class FriendlyForagerScript
@Inject
constructor(
    private val relics: LeagueRelics,
    private val pouch: ForagerPouch,
    private val random: GameRandom,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val fourDoseByThree: Map<String, String> by lazy {
        PotionRow.all()
            .filter { it.itemsGamevals.size == FULL_DOSES }
            .associate { it.itemsGamevals[1] to it.itemsGamevals[0] }
    }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantPouch()
            }
        }

        onOpHeld2(POUCH) { check() }
        onOpHeld3(POUCH) { withdraw() }
        onOpHeld4(POUCH) { fill() }
        onOpHeld5(POUCH) { destroy(it) }

        onEvent<SkillingActionCompleteEvent> {
            val product = context as? SkillingActionContext.Product ?: return@onEvent
            if (product.count > 0 && product.source.isGathering() && player.carriesPouch()) {
                player.forage()
            }
        }

        onPlayerSkillAttempt {
            if (stat == HERBLORE && relics.has(player, RELIC)) {
                batch = true
            }
        }

        onEvent<SkillingProductPrepareEvent> {
            val product = product
            val source = product.source as? SkillingProductSource.FinishedPotion ?: return@onEvent
            if (!relics.has(product.player, RELIC)) {
                return@onEvent
            }
            fourDoseByThree[product.item]?.let { product.item = it }
            if (random.of(SAVE_SECONDARY_ROLL) != 0) {
                val base = source.potion.inputGamevals.first()
                product.inputs = product.inputs.filter { it.item == base }
            }
        }
    }

    private fun SkillingProductSource.isGathering(): Boolean =
        this is SkillingProductSource.Woodcutting ||
            this is SkillingProductSource.Mining ||
            this is SkillingProductSource.Fishing

    private fun Player.carriesPouch(): Boolean =
        (POUCH in inv || POUCH in worn) && relics.has(this, RELIC)

    private fun Player.forage() {
        val reach = statBase(HERBLORE) + LEVEL_REACH
        val candidates = pouch.herbs.filter { it.level <= reach && pouch.room(this, it) > 0 }
        if (candidates.isEmpty()) {
            return
        }
        val herb = candidates[random.of(candidates.size)]
        pouch.add(this, herb, 1)
        statAdvance(HERBLORE, herb.cleaning.xp / XP_PRECISION)
    }

    private fun ProtectedAccess.check() {
        val held = pouch.herbs.filter { pouch.count(player, it) > 0 }
        if (held.isEmpty()) {
            mes("Your forager's pouch is empty.")
            return
        }
        mes("Your forager's pouch holds:")
        for (herb in held) {
            mes("${pouch.count(player, herb)} x ${name(herb.obj)}")
        }
    }

    private fun ProtectedAccess.fill() {
        var filled = 0
        for (herb in pouch.herbs) {
            val have = inv.objs.count { it?.id == herb.obj }
            val room = minOf(have, pouch.room(player, herb))
            if (room <= 0) {
                continue
            }
            val taken = player.invDel(inv, herb.obj, room, strict = false).completed()
            pouch.add(player, herb, taken)
            filled += taken
        }
        mes(if (filled > 0) "You fill the pouch." else "You have no herbs the pouch can hold.")
    }

    private fun ProtectedAccess.withdraw() {
        if (pouch.total(player) == 0) {
            mes("Your forager's pouch is empty.")
            return
        }
        for (herb in pouch.herbs) {
            val held = pouch.count(player, herb)
            if (held <= 0) {
                continue
            }
            val fits = minOf(held, inv.freeSpace())
            val added = if (fits > 0) player.invAdd(inv, herb.obj, fits).completed() else 0
            pouch.remove(player, herb, added)
            if (added < held) {
                mes("You don't have enough inventory space.")
                return
            }
        }
    }

    private suspend fun ProtectedAccess.destroy(event: HeldObjEvents.Op5) {
        val header = event.type.param(params.destroy_note_title)
        val text = event.type.param(params.destroy_note_desc)
        if (!confirmDestroy(POUCH, event.obj.count, header, text)) {
            return
        }
        invDel(event.inventory, POUCH, count = event.obj.count, slot = event.slot)
    }

    private fun Player.grantPouch() {
        if (POUCH in inv || POUCH in worn || POUCH in invMap.getOrPut(BANK)) {
            return
        }
        if (invAdd(inv, POUCH).success) {
            return
        }
        val type = checkNotNull(ServerCacheManager.getItem(POUCH))
        if (bankFits(type, 1)) {
            bankAdd(type, 1)
        }
    }

    private fun name(obj: Int): String = ServerCacheManager.getItem(obj)?.name ?: "unknown"

    private companion object {
        const val RELIC = "Friendly Forager"
        const val POUCH = "obj.foragers_pouch"
        const val BANK = "inv.bank"
        const val HERBLORE = "stat.herblore"
        const val LEVEL_REACH = 25
        const val FULL_DOSES = 4
        const val SAVE_SECONDARY_ROLL = 10
        const val XP_PRECISION = 10.0
    }
}

package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.types.ItemServerType
import jakarta.inject.Inject
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.events.skilling.AlchemyPrepareEvent
import org.rsmod.api.player.events.skilling.AlchemyTransmutation
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpHeldU
import org.rsmod.api.table.TransmutationRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player
import org.rsmod.game.type.cert
import org.rsmod.game.type.uncert
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class TransmuteScript
@Inject
constructor(private val relics: LeagueRelics, private val toggles: LeagueRelicToggles) :
    PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private class Rung(val lower: ItemServerType?, val higher: ItemServerType?)

    private val rungs: Map<Int, Rung> by lazy {
        val rungs = HashMap<Int, Rung>()
        for (row in TransmutationRow.all()) {
            val ladder = row.tierItem.map { it.component1() }
            for ((index, item) in ladder.withIndex()) {
                rungs.putIfAbsent(
                    item.id,
                    Rung(ladder.getOrNull(index - 1), ladder.getOrNull(index + 1)),
                )
            }
        }
        rungs
    }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(LEDGER)
            }
        }
        onEvent<AlchemyPrepareEvent> { prepare() }
        onOpHeldU(LEDGER) { describe(it.second) }
        onOpHeld1(LEDGER) { mes("Use an item on the ledger to see what it can be turned into.") }
        onOpHeld5(LEDGER) { destroyRelicItem(it) }
    }

    private fun AlchemyPrepareEvent.prepare() {
        if (!relics.has(player, RELIC) || !toggles.isOn(player, ALCHEMY_TOGGLE)) {
            return
        }
        val rung = rungs[uncert(item).id]
        if (rung == null) {
            player.mes("That item cannot be transmuted.")
            cancelled = true
            return
        }
        val product = if (high) rung.higher else rung.lower
        transmutation =
            Transmutation(player, item, product, high, toggles.isOn(player, BANK_TOGGLE))
    }

    private fun ProtectedAccess.describe(item: ItemServerType) {
        val name = uncert(item).name
        val rung = rungs[uncert(item).id]
        if (rung == null) {
            mes("$name cannot be transmuted.")
            return
        }
        rung.higher?.let { mes("$name can be upgraded into ${it.name} with High Level Alchemy.") }
        rung.lower?.let { mes("$name can be downgraded into ${it.name} with Low Level Alchemy.") }
    }

    private class Transmutation(
        private val player: Player,
        private val source: ItemServerType,
        private val product: ItemServerType?,
        private val upgrade: Boolean,
        private val bankNoted: Boolean,
    ) : AlchemyTransmutation {
        override val anim = if (upgrade) UPGRADE_SEQ else DOWNGRADE_SEQ
        override val spotanim = if (upgrade) UPGRADE_SPOTANIM else DOWNGRADE_SPOTANIM
        override val experiencePerItem = XP_PER_ITEM
        override val repeats = source.isCert

        private val count: Int
            get() = player.inv.count(source.internalName).coerceAtMost(MAX_ITEMS)

        override fun refusal(): String? =
            when {
                product == null && upgrade -> "That item cannot be upgraded any further."
                product == null -> "That item cannot be downgraded any further."
                !banks(product) && !swap(product, commit = false) -> NO_SPACE
                else -> null
            }

        override fun transmute(): Int {
            val into = product ?: return 0
            val amount = count
            val swapped = if (banks(into)) bank(into) else swap(into, commit = true)
            return if (swapped) amount else 0
        }

        private fun banks(into: ItemServerType): Boolean =
            bankNoted && source.isCert && player.bankFits(into, count)

        private fun bank(into: ItemServerType): Boolean {
            val amount = count
            val taken =
                player.invTransaction(player.inv) {
                    delete(select(player.inv), source.id, amount)
                }
            return taken.success && player.bankAdd(into, amount) == amount
        }

        private fun swap(into: ItemServerType, commit: Boolean): Boolean {
            val amount = count
            val item = if (source.isCert) cert(into.internalName) else into
            return player
                .invTransaction(player.inv, autoCommit = commit) {
                    val inv = select(player.inv)
                    delete(inv, source.id, amount)
                    add(inv, item.id, amount)
                }
                .success
        }
    }

    private companion object {
        const val RELIC = "Transmute"
        const val LEDGER = "obj.league_transmute_book"
        const val ALCHEMY_TOGGLE = "dbrow.league_relic_transmutation_alchemy_toggle"
        const val BANK_TOGGLE = "dbrow.league_relic_transmutation_bank_toggle"
        const val UPGRADE_SEQ = "seq.transmutation_cast"
        const val DOWNGRADE_SEQ = "seq.transmutation_cast_downgrade"
        const val UPGRADE_SPOTANIM = "spotanim.league_6_transmutation_upgrade"
        const val DOWNGRADE_SPOTANIM = "spotanim.league_6_transmutation_downgrade"
        const val MAX_ITEMS = 10
        const val XP_PER_ITEM = 10.0
        const val NO_SPACE = "You don't have enough inventory space to do that."
    }
}

package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductPrepareEvent
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.stat.statAdvance
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerSkillRollModify
import org.rsmod.api.table.cooking.CookingFoodsRow
import org.rsmod.api.table.smithing.SmithingBarsRow
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class HotfootScript @Inject constructor(private val relics: LeagueRelics) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val cookedByRaw: Map<Int, CookingFoodsRow> by lazy {
        CookingFoodsRow.all().associateBy { it.input.id }
    }
    private val cookXpByCooked: Map<Int, Int> by lazy {
        CookingFoodsRow.all().associate { it.output.id to it.xp }
    }
    private val barByOre: Map<Int, SmithingBarsRow> by lazy {
        val coal = COAL.asRSCM(RSCMType.OBJ)
        val ores = SmithingBarsRow.all().flatMap { bar -> bar.input.map { it.id } }.toSet() - coal
        ores.associateWith { ore ->
            val bars = SmithingBarsRow.all().filter { bar -> bar.input.any { it.id == ore } }
            val withCoal = bars.filter { bar -> bar.input.all { it.id == ore || it.id == coal } }
            withCoal.maxByOrNull { bar -> bar.inputAmount.sum() }
                ?: bars.minBy { bar -> bar.statReq.minOfOrNull { it.t1 } ?: 0 }
        }
    }
    private val smeltXpByBar: Map<Int, Int> by lazy {
        barByOre.values.associate { it.output.id to it.xp }
    }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantBoots()
            }
        }

        onPlayerSkillRollModify {
            if (!success && stat in GUARANTEED && relics.has(player, RELIC)) {
                success = true
            }
        }

        onEvent<SkillingProductPrepareEvent> { product.heat() }

        onEvent<SkillingActionCompleteEvent> {
            val product = context as? SkillingActionContext.Product ?: return@onEvent
            if (product.count <= 0 || !player.isHeated()) {
                return@onEvent
            }
            val item = product.item.asRSCM(RSCMType.OBJ)
            when (product.source) {
                is SkillingProductSource.Fishing -> {
                    val xp = cookXpByCooked[item] ?: return@onEvent
                    player.statAdvance(COOKING, xp.toDouble() * product.count)
                }
                is SkillingProductSource.Mining -> {
                    val xp = smeltXpByBar[item] ?: return@onEvent
                    player.statAdvance(SMITHING, xp / XP_PRECISION * product.count)
                }
                else -> Unit
            }
        }
    }

    private fun SkillingProduct.heat() {
        if (!player.isHeated()) {
            return
        }
        val obj = item.asRSCM(RSCMType.OBJ)
        item =
            when (source) {
                is SkillingProductSource.Fishing -> cookedByRaw[obj]?.output?.gameval
                is SkillingProductSource.Mining -> barByOre[obj]?.output?.gameval
                else -> null
            } ?: return
    }

    private fun Player.isHeated(): Boolean = BOOTS in worn && relics.has(this, RELIC)

    private fun Player.grantBoots() {
        if (BOOTS in inv || BOOTS in worn || BOOTS in invMap.getOrPut(BANK)) {
            return
        }
        if (invAdd(inv, BOOTS).success) {
            return
        }
        val type = checkNotNull(ServerCacheManager.getItem(BOOTS))
        if (bankFits(type, 1)) {
            bankAdd(type, 1)
        }
    }

    private companion object {
        const val RELIC = "Hotfoot"
        const val BOOTS = "obj.league_relic_agility_boots"
        const val BANK = "inv.bank"
        const val COAL = "obj.coal"
        const val COOKING = "stat.cooking"
        const val SMITHING = "stat.smithing"
        const val XP_PRECISION = 10.0

        val GUARANTEED = setOf("stat.cooking", "stat.agility")
    }
}

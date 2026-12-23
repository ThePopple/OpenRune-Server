package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlin.math.min
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.player.events.PlayerLevelEvents
import org.rsmod.api.player.events.PlayerXpEvents
import org.rsmod.api.player.stat.PermanentStatBoost
import org.rsmod.api.player.stat.stat
import org.rsmod.api.player.stat.statAdd
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.api.script.onPlayerXpModify
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.interfaces.bank.bankAdd
import org.rsmod.content.interfaces.bank.bankFits
import org.rsmod.game.entity.Player
import org.rsmod.game.stat.PlayerStatMap
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class AbundanceScript
@Inject
constructor(
    private val relics: LeagueRelics,
    private val toggles: LeagueRelicToggles,
    private val boost: AbundanceBoost,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val coins by lazy { checkNotNull(ServerCacheManager.getItem(COINS)) }

    override fun ScriptContext.startup() {
        onPlayerLogin { player.topUpStats() }
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.topUpStats()
            }
        }
        onEvent<PlayerLevelEvents.Advanced> { player.topUpStats() }

        onPlayerXpModify {
            if (xp <= 0.0 || !relics.has(player, RELIC)) {
                return@onPlayerXpModify
            }
            xp += BONUS_XP
            if (player.statMap.getFineXP(stat) >= PlayerStatMap.MAX_FINE_XP) {
                player.giveCoins(xp * player.xpRate * COINS_PER_XP)
            }
        }
        onEvent<PlayerXpEvents.Gain> {
            if (relics.has(player, RELIC)) {
                player.giveCoins(xp.toDouble() * COINS_PER_XP)
            }
        }
    }

    private fun Player.topUpStats() {
        if (!relics.has(this, RELIC)) {
            return
        }
        for (type in ServerCacheManager.getStats().values) {
            val stat = type.gameval
            val target = statBase(stat) + boost.levels(this, stat)
            val current = stat(stat)
            if (current < target) {
                statAdd(stat, target - current, percent = 0)
            }
        }
    }

    private fun Player.giveCoins(amount: Double) {
        val count = min(amount, Int.MAX_VALUE.toDouble()).toInt()
        if (count <= 0) {
            return
        }
        if (toggles.isOn(this, INVENTORY_TOGGLE)) {
            if (invAdd(inv, COINS, count).success) {
                return
            }
            if (bankFits(coins, count)) {
                bankAdd(coins, count)
            }
            return
        }
        if (bankFits(coins, count)) {
            bankAdd(coins, count)
        } else {
            invAdd(inv, COINS, count)
        }
    }

    private companion object {
        const val RELIC = AbundanceBoost.RELIC
        const val INVENTORY_TOGGLE = "dbrow.league_relic_abundance_toggle_coins_inv"
        const val COINS = "obj.coins"
        const val BONUS_XP = 2.0
        const val COINS_PER_XP = 2
    }
}

/** Abundance's +10 to every non-combat skill; [PermanentStatBoost] keeps it from decaying. */
@Singleton
class AbundanceBoost @Inject constructor(private val relics: LeagueRelics) : PermanentStatBoost {
    override fun levels(player: Player, stat: String): Int =
        if (stat !in COMBAT_STATS && relics.has(player, RELIC)) LEVELS else 0

    internal companion object {
        const val RELIC = "Abundance"
        const val LEVELS = 10
        val COMBAT_STATS =
            setOf(
                "stat.attack",
                "stat.strength",
                "stat.defence",
                "stat.ranged",
                "stat.magic",
                "stat.hitpoints",
                "stat.prayer",
            )
    }
}

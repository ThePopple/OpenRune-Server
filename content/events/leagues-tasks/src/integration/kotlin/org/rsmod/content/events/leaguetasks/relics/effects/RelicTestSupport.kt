package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import jakarta.inject.Inject
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.table.LeagueRelicEffectToggleRow
import org.rsmod.content.events.leaguetasks.LeagueTaskDefinitions
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicToggles
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.entity.Player
import org.rsmod.game.inv.Inventory
import org.rsmod.game.world.WorldType

class RelicTestSupport
@Inject
constructor(
    private val definitions: LeagueTaskDefinitions,
    val relics: LeagueRelics,
    private val toggles: LeagueRelicToggles,
) {
    fun join(player: Player) {
        player.worldType = WorldType.DEMONIC_PACTS_LEAGUE
        val type = definitions.typeOf(WorldType.DEMONIC_PACTS_LEAGUE)
        VarPlayerIntMapSetter.set(player, "varbit.league_type", type)
    }

    fun pick(player: Player, name: String): Pair<LeagueRelics.RelicTier, LeagueRelics.Relic> {
        val tier = relics.tiers(player).first { tier -> tier.relics.values.any { it.name == name } }
        val relic = tier.relics.values.first { it.name == name }
        relics.select(player, tier, relic)
        return tier to relic
    }

    fun setToggle(player: Player, toggle: String, on: Boolean) {
        if (toggles.isOn(player, toggle) == on) {
            return
        }
        val bit = LeagueRelicEffectToggleRow.getRow(toggle).toggleBit
        val packed = player.vars[TOGGLE_VARP] xor (1 shl bit)
        VarPlayerIntMapSetter.set(player, TOGGLE_VARP, packed)
        check(toggles.isOn(player, toggle) == on)
    }

    fun bank(player: Player): Inventory {
        VarPlayerIntMapSetter.set(player, "varbit.bank_capacity", BANK_CAPACITY)
        return player.invMap.getOrPut("inv.bank")
    }

    private companion object {
        const val TOGGLE_VARP = "varp.league_relic_effect_toggle_1"
        const val BANK_CAPACITY = 800
    }
}

fun Inventory.total(item: String): Long =
    objs.filterNotNull().filter { it.id == item.asRSCM() }.sumOf { it.count.toLong() }

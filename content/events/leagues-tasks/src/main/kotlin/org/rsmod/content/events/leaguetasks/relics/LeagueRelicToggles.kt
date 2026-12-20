package org.rsmod.content.events.leaguetasks.relics

import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.api.player.output.mes
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.table.LeagueRelicEffectToggleRow
import org.rsmod.game.entity.Player

/**
 * A relic's toggleable effects, one bit each of `varp.league_relic_effect_toggle_1`. A clear bit
 * means on unless the toggle is inverted, as in `[proc,league_relic_get_toggle_state]`.
 */
@Singleton
public class LeagueRelicToggles @Inject constructor(private val relics: LeagueRelics) {
    private val rowsById: Map<Int, LeagueRelicEffectToggleRow> by lazy {
        LeagueRelicEffectToggleRow.all().associateBy { it.rowId }
    }

    public fun isOn(player: Player, toggle: String): Boolean =
        isOn(player, LeagueRelicEffectToggleRow.getRow(toggle))

    internal fun flip(player: Player, rowId: Int) {
        val row = rowsById[rowId] ?: return
        if (!relics.hasStruct(player, row.toggleRelic)) {
            return
        }
        val packed = player.vars[VARP] xor (1 shl row.toggleBit)
        VarPlayerIntMapSetter.set(player, VARP, packed)
        val message = if (isOn(player, row)) row.toggleOnMessage else row.toggleOffMessage
        if (message.isNotEmpty()) {
            player.mes(message)
        }
    }

    private fun isOn(player: Player, row: LeagueRelicEffectToggleRow): Boolean {
        val set = (player.vars[VARP] shr row.toggleBit) and 1 == 1
        return if (row.toggleInvert == true) set else !set
    }

    private companion object {
        const val VARP = "varp.league_relic_effect_toggle_1"
    }
}

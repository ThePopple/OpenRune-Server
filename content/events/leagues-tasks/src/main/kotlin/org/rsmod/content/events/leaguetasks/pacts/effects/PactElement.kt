package org.rsmod.content.events.leaguetasks.pacts.effects

import dev.openrune.types.ItemServerType
import org.rsmod.api.combat.commons.magic.MagicSpellChecks
import org.rsmod.game.entity.Player

internal enum class PactElement {
    Air,
    Water,
    Earth,
    Fire,
}

/** The element pacts treat [spell] as. Ancient Magicks only have one through their own pacts. */
internal fun Player.pactElement(spell: ItemServerType?): PactElement? =
    when {
        spell == null -> null
        MagicSpellChecks.isWindSpell(spell) -> PactElement.Air
        MagicSpellChecks.isWaterSpell(spell) -> PactElement.Water
        MagicSpellChecks.isEarthSpell(spell) -> PactElement.Earth
        MagicSpellChecks.isFireSpell(spell) -> PactElement.Fire
        MagicSpellChecks.isSmokeSpell(spell) ->
            PactElement.Air.takeIf { vars["varbit.talent_smoke_counts_as_air"] > 0 }
        MagicSpellChecks.isIceSpell(spell) ->
            PactElement.Water.takeIf { vars["varbit.talent_ice_counts_as_water"] > 0 }
        MagicSpellChecks.isShadowSpell(spell) ->
            PactElement.Earth.takeIf { vars["varbit.talent_shadow_counts_as_earth"] > 0 }
        MagicSpellChecks.isBloodSpell(spell) ->
            PactElement.Fire.takeIf { vars["varbit.talent_blood_counts_as_fire"] > 0 }
        else -> null
    }

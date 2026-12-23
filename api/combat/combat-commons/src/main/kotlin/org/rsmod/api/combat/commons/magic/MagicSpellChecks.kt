package org.rsmod.api.combat.commons.magic

import dev.openrune.types.ItemServerType

public object MagicSpellChecks {
    public fun isBoltSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.17_wind_bolt",
            "obj.23_water_bolt",
            "obj.29_earth_bolt",
            "obj.35_fire_bolt",
        )

    public fun isGodSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.60_claws_of_guthix",
            "obj.60_flames_of_zamorak",
            "obj.60_saradomin_strike",
        )

    public fun isDemonbaneSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.br_mithril_scimitar",
            "obj.br_willow_bow",
            "obj.br_adamant_scimitar",
        )

    public fun isBindSpell(spell: ItemServerType): Boolean =
        spell.isAnyType("obj.20_bind", "obj.50_snare", "obj.79_entangle")

    public fun isWindSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.01_wind_strike",
            "obj.17_wind_bolt",
            "obj.41_wind_blast",
            "obj.62_wind_wave",
            "obj.81_wind_surge",
        )

    public fun isWaterSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.05_water_strike",
            "obj.23_water_bolt",
            "obj.47_water_blast",
            "obj.65_water_wave",
            "obj.85_water_surge",
        )

    public fun isEarthSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.09_earth_strike",
            "obj.29_earth_bolt",
            "obj.53_earth_blast",
            "obj.70_earth_wave",
            "obj.90_earth_surge",
        )

    public fun isFireSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.13_fire_strike",
            "obj.35_fire_bolt",
            "obj.59_fire_blast",
            "obj.75_fire_wave",
            "obj.95_fire_surge",
        )

    public fun isSmokeSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.50_smoke_rush",
            "obj.62_smoke_burst",
            "obj.74_smoke_blitz",
            "obj.86_smoke_barrage",
        )

    public fun isShadowSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.52_shadow_rush",
            "obj.64_shadow_burst",
            "obj.76_shadow_blitz",
            "obj.88_shadow_barrage",
        )

    public fun isBloodSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.56_blood_rush",
            "obj.68_blood_burst",
            "obj.80_blood_blitz",
            "obj.92_blood_barrage",
        )

    public fun isIceSpell(spell: ItemServerType): Boolean =
        spell.isAnyType(
            "obj.58_ice_rush",
            "obj.70_ice_burst",
            "obj.82_ice_blitz",
            "obj.94_ice_barrage",
        )
}

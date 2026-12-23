package org.rsmod.content.drops.tables.shared

import dtx.core.Rollable
import dtx.rs.RSWeightedTable
import org.rsmod.api.droptable.DropRollItem
import org.rsmod.api.droptable.dropRollableWithPlayerCondition
import org.rsmod.api.droptable.nothing
import org.rsmod.api.droptable.rsPlayerWeightedTable
import org.rsmod.game.entity.Player

internal val revenantUniques: RSWeightedTable<Player, DropRollItem> =
    rsPlayerWeightedTable(total = 5) {
        name("Revenant Uniques")
        2 weight "obj.wild_cave_amulet" count 1
        1 weight "obj.wild_cave_bow_uncharged" count 1
        1 weight "obj.wild_cave_sceptre_uncharged" count 1
        1 weight "obj.wild_cave_chainmace_uncharged" count 1
    }

internal val revenantArtefacts: RSWeightedTable<Player, DropRollItem> =
    rsPlayerWeightedTable(total = 40) {
        name("Revenant Artefacts")
        1 weight "obj.wild_cave_artifact_500" count 1
        5 weight unskulled(DropRollItem("obj.wild_cave_artifact_500", 1))
        4 weight "obj.wild_cave_artifact_1000" count 1
        2 weight "obj.wild_cave_artifact_2000" count 1
        3 weight "obj.wild_cave_obelisk_crystal" count 1
        1 weight "obj.wild_cave_artifact_4000" count 1
        1 weight "obj.wild_cave_artifact_8000" count 1
        1 weight "obj.wild_cave_artifact_16000" count 1
        4 weight "obj.yew_seed" count 2..6
        4 weight "obj.magic_tree_seed" count 2..6
        13 weight unskulled(DropRollItem("obj.dragon_med_helm", 1, transformObj = { it.noted("obj.cert_dragon_med_helm") }))
        1 weight nothing()
    }

internal val revenantSupplies: RSWeightedTable<Player, DropRollItem> =
    rsPlayerWeightedTable(total = 198) {
        name("Revenant Supplies")
        30 weight "obj.wild_cave_bracelet_uncharged" count 1 transformObj { it.noted("obj.cert_wild_cave_bracelet_uncharged") }
        10 weight "obj.battlestaff" count 4 transformObj { it.noted("obj.cert_battlestaff") }
        4 weight "obj.rune_full_helm" count 2 transformObj { it.noted("obj.cert_rune_full_helm") }
        4 weight "obj.rune_platebody" count 2 transformObj { it.noted("obj.cert_rune_platebody") }
        4 weight "obj.rune_platelegs" count 2 transformObj { it.noted("obj.cert_rune_platelegs") }
        4 weight "obj.rune_kiteshield" count 2 transformObj { it.noted("obj.cert_rune_kiteshield") }
        4 weight "obj.rune_warhammer" count 2 transformObj { it.noted("obj.cert_rune_warhammer") }
        1 weight "obj.dragon_platelegs" count 1..2 transformObj { it.noted("obj.cert_dragon_platelegs") }
        1 weight "obj.dragon_plateskirt" count 1..2 transformObj { it.noted("obj.cert_dragon_plateskirt") }
        2 weight "obj.dragon_dagger" count 2 transformObj { it.noted("obj.cert_dragon_dagger") }
        2 weight "obj.dragon_longsword" count 2 transformObj { it.noted("obj.cert_dragon_longsword") }
        6 weight "obj.xbows_bolt_tips_dragonstone" count 20..40
        6 weight "obj.xbows_bolt_tips_onyx" count 3..6
        10 weight "obj.deathrune" count 30..60
        10 weight "obj.bloodrune" count 50..100
        10 weight "obj.lawrune" count 20..45
        12 weight "obj.cert_coal" count 30..60
        12 weight "obj.adamantite_bar" count 4..6 transformObj { it.noted("obj.cert_adamantite_bar") }
        8 weight "obj.runite_ore" count 2..4 transformObj { it.noted("obj.cert_runite_ore") }
        6 weight "obj.runite_bar" count 2..3 transformObj { it.noted("obj.cert_runite_bar") }
        8 weight "obj.dragonhide_black" count 4 transformObj { it.noted("obj.cert_dragonhide_black") }
        6 weight "obj.cert_plank_mahogany" count 8..16
        8 weight "obj.blighted_mantaray" count 10..15 transformObj { it.noted("obj.cert_blighted_mantaray") }
        8 weight "obj.cert_yew_logs" count 20..40
        4 weight "obj.cert_magic_logs" count 8..16
        2 weight "obj.uncut_dragonstone" count 2..5 transformObj { it.noted("obj.cert_uncut_dragonstone") }
        10 weight "obj.teleportscroll_revenants" count 1..5
        6 weight "obj.blighted_4dose2restore" count 1..3 transformObj { it.noted("obj.cert_blighted_4dose2restore") }
    }

internal val revenantBlightedSupplies: RSWeightedTable<Player, DropRollItem> =
    rsPlayerWeightedTable(total = 100) {
        name("Revenant Blighted Supplies")
        10 weight "obj.blighted_sack_icebarrage" count 1..10
        20 weight "obj.blighted_sack_entangle" count 1..10
        10 weight "obj.blighted_sack_teleblock" count 1..10
        10 weight "obj.blighted_sack_vengeance" count 1..10
        15 weight "obj.blighted_mantaray" count 1..2
        15 weight "obj.blighted_anglerfish" count 1..2
        10 weight "obj.blighted_karambwan" count 1..2
        5 weight "obj.blighted_4dose2restore" count 1
        5 weight "obj.teleportscroll_revenants" count 1
    }

private fun unskulled(drop: DropRollItem): Rollable<Player, DropRollItem> =
    dropRollableWithPlayerCondition(drop.copy(condition = { !it.isSkulled }))

private fun Player.noted(cert: String): String? = cert.takeIf { "obj.wild_cave_amulet" in worn }

internal val Player.isSkulled: Boolean
    get() = skullIcon != null

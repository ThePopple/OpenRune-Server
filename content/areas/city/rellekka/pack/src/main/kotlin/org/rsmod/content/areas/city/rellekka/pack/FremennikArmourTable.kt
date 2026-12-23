package org.rsmod.content.areas.city.rellekka.pack

import dev.openrune.definition.dbtables.dbTable
import dev.openrune.definition.util.VarType

object FremennikArmourTable {
    const val MAKER = 0
    const val HIDES = 1
    const val PART = 2
    const val FEE = 3
    const val PRODUCT = 4
    const val PRICE_LINE = 5
    const val MISSING_LINE = 6
    const val MADE_LINE = 7

    fun armour() =
        dbTable("dbtable.fremennik_armour", serverOnly = true) {
            column("maker", MAKER, VarType.NPC)
            column("hides", HIDES, VarType.INT)
            column("part", PART, VarType.OBJ)
            column("fee", FEE, VarType.INT)
            column("product", PRODUCT, VarType.OBJ)
            column("price_line", PRICE_LINE, VarType.STRING)
            column("missing_line", MISSING_LINE, VarType.STRING)
            column("made_line", MADE_LINE, VarType.STRING)

            row("dbrow.fremennik_armour_rockshell_helm") {
                columnRSCM(MAKER, "npc.viking_weapons_salesman")
                column(HIDES, 1)
                columnRSCM(PART, "obj.dagganoth_melee_head_part")
                column(FEE, 5000)
                columnRSCM(PRODUCT, "obj.dagganoth_melee_helm")
                column(PRICE_LINE, "It will cost you 5,000 coins to make that for you. Is that acceptable?")
                column(MISSING_LINE, "Sorry, but I will need 1 piece of dark dagger-mouth hide, 1 rock-shell chunk and 5,000 coins to make you a helm.")
                column(MADE_LINE, "A fine helm for any warrior! Did you want me to make you another?")
            }
            row("dbrow.fremennik_armour_rockshell_plate") {
                columnRSCM(MAKER, "npc.viking_weapons_salesman")
                column(HIDES, 3)
                columnRSCM(PART, "obj.dagganoth_melee_body_part")
                column(FEE, 10000)
                columnRSCM(PRODUCT, "obj.dagganoth_melee_body")
                column(PRICE_LINE, "It will cost you 10,000 coins to make that for you. Is that acceptable?")
                column(MISSING_LINE, "Sorry, but I will need 3 pieces of dark dagger-mouth hide, 1 rock-shell shard and 10,000 coins to make you some body armour.")
                column(MADE_LINE, "That will stop many a blow! Did you want me to make you another?")
            }
            row("dbrow.fremennik_armour_rockshell_legs") {
                columnRSCM(MAKER, "npc.viking_weapons_salesman")
                column(HIDES, 2)
                columnRSCM(PART, "obj.dagganoth_melee_leg_part")
                column(FEE, 7500)
                columnRSCM(PRODUCT, "obj.dagganoth_melee_legs")
                column(PRICE_LINE, "It will cost you 7,500 coins to make that for you. Is that acceptable?")
                column(MISSING_LINE, "Sorry, but I will need 2 pieces of dark dagger-mouth hide, 1 rock-shell splinter and 7,500 coins to make you some leg armour.")
                column(MADE_LINE, "Those should serve you well! Did you want me to make you another pair?")
            }
            row("dbrow.fremennik_armour_skeletal_helm") {
                columnRSCM(MAKER, "npc.viking_peer")
                column(HIDES, 1)
                columnRSCM(PART, "obj.dagganoth_mage_head_part")
                column(FEE, 5000)
                columnRSCM(PRODUCT, "obj.dagganoth_mage_helm")
                column(PRICE_LINE, "I am afraid it will cost you 5,000 coins to make that for you... Is that okay?")
                column(MISSING_LINE, "My apologies, but I will need you to bring me 1 piece of dark dagger-mouth hide, 1 skull piece and 5,000 coins before I can make this helm for you.")
                column(MADE_LINE, "Ah, a helm to make any seer proud! Did you want me to make you another while I am at it?")
            }
            row("dbrow.fremennik_armour_skeletal_top") {
                columnRSCM(MAKER, "npc.viking_peer")
                column(HIDES, 3)
                columnRSCM(PART, "obj.dagganoth_mage_body_part")
                column(FEE, 10000)
                columnRSCM(PRODUCT, "obj.dagganoth_mage_body")
                column(PRICE_LINE, "I am afraid it will cost you 10,000 coins to make that for you... Is that okay?")
                column(MISSING_LINE, "I am sorry, but I need 3 pieces of dark dagger-mouth hide, 1 ribcage piece and 10,000 coins to make you this armour...")
                column(MADE_LINE, "The seers of legend all wore just such armour! Did you want me to craft you another piece?")
            }
            row("dbrow.fremennik_armour_skeletal_bottoms") {
                columnRSCM(MAKER, "npc.viking_peer")
                column(HIDES, 2)
                columnRSCM(PART, "obj.dagganoth_mage_leg_part")
                column(FEE, 7500)
                columnRSCM(PRODUCT, "obj.dagganoth_mage_legs")
                column(PRICE_LINE, "I am afraid it will cost you 7,500 coins to make that for you... Is that okay?")
                column(MISSING_LINE, "I am very sorry, but I will require 2 pieces of dark dagger-mouth hide, 1 fibula piece and 7,500 coins to make this type of leg armour.")
                column(MADE_LINE, "Ah, I used to wear just such a piece of armour to battle in my youth... Do you want me to make you another pair of legs while I am doing it anyway?")
            }
            row("dbrow.fremennik_armour_spined_helm") {
                columnRSCM(MAKER, "npc.viking_sigli")
                column(HIDES, 1)
                columnRSCM(PART, "obj.dagganoth_range_head_part")
                column(FEE, 5000)
                columnRSCM(PRODUCT, "obj.dagganoth_ranged_helm")
                column(PRICE_LINE, "It will cost you 5,000 coins to make that for you. Is that acceptable?")
                column(MISSING_LINE, "Sorry. I will need 1 piece of dark dagger-mouth hide, 1 circular light dagger-mouth hide and 5,000 coins to make you a hunter's helmet.")
                column(MADE_LINE, "A fine helm for any hunter! Did you want another?")
            }
            row("dbrow.fremennik_armour_spined_body") {
                columnRSCM(MAKER, "npc.viking_sigli")
                column(HIDES, 3)
                columnRSCM(PART, "obj.dagganoth_range_body_part")
                column(FEE, 10000)
                columnRSCM(PRODUCT, "obj.dagganoth_ranged_body")
                column(PRICE_LINE, "It will cost you 10,000 coins to make that for you. Is that acceptable?")
                column(MISSING_LINE, "I'm sorry, but I need 3 pieces of dark dagger-mouth hide, 1 flattened hide and 10,000 coins to make you some hunter's body armour.")
                column(MADE_LINE, "Fine armour for any hunter! Did you want another?")
            }
            row("dbrow.fremennik_armour_spined_chaps") {
                columnRSCM(MAKER, "npc.viking_sigli")
                column(HIDES, 2)
                columnRSCM(PART, "obj.dagganoth_range_leg_part")
                column(FEE, 7500)
                columnRSCM(PRODUCT, "obj.dagganoth_ranged_legs")
                column(PRICE_LINE, "It will cost you 7,500 coins to make that for you. Is that acceptable?")
                column(MISSING_LINE, "My apologies but I will need 2 pieces of dark dagger-mouth hide, 1 stretched hide and 7,500 coins to make you some leg armour...")
                column(MADE_LINE, "That should do for any hunter! Did you want another set of hunters legs?")
            }
        }
}

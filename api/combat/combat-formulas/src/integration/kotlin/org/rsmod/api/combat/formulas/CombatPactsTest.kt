package org.rsmod.api.combat.formulas

import org.junit.jupiter.api.Test
import org.rsmod.api.player.bonus.WornBonuses
import org.rsmod.api.player.lefthand
import org.rsmod.api.player.righthand
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj

class CombatPactsTest {
    @Test
    fun GameTestState.`off-hand and thrown pacts feed the worn bonuses`() = runGameTest {
        val bonuses = WornBonuses()
        player.righthand = InvObj("obj.bronze_dart")
        player.lefthand = InvObj("obj.dragon_parryingdagger")
        val before = bonuses.calculate(player)
        player.setVarBit("varbit.talent_offhand_stat_boost", 1)
        player.setVarBit("varbit.talent_thrown_weapon_melee_str_scale", 1)
        player.setVarBit("varbit.talent_thrown_weapon_accuracy", 60)
        val after = bonuses.calculate(player)
        val melee = before.meleeStr + 5
        assertEquals(melee, after.meleeStr)
        assertEquals(before.rangedStr + 5 + melee * 80 / 100, after.rangedStr)
        assertEquals(before.magicDmg + 20, after.magicDmg)
        assertEquals(before.offRange + 60, after.offRange)
    }
}

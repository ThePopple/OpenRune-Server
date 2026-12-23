package org.rsmod.content.areas.city.rellekka

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.table.FremennikArmourRow
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.areas.city.rellekka.items.NeitiznotFaceguard
import org.rsmod.content.areas.city.rellekka.items.attachBasiliskJaw
import org.rsmod.content.areas.city.rellekka.items.detachBasiliskJaw
import org.rsmod.content.areas.city.rellekka.npcs.FremennikArmourMakers
import org.rsmod.content.areas.city.rellekka.npcs.OlafTheBard
import org.rsmod.content.areas.city.rellekka.npcs.makeFremennikArmour
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class FremennikUpgradesTest {
    @Test
    fun GameTestState.`each armour piece takes its hides part and fee once`() =
        runGameTest(FremennikArmourMakers::class, OlafTheBard::class, NeitiznotFaceguard::class) {
            assertEquals(9, FremennikArmourRow.all().size)
            for (recipe in FremennikArmourRow.all()) {
                player.fillInv()
                player.inv[0] = obj(COINS, recipe.fee * 2)
                player.inv[1] = obj(recipe.partGameval)
                for (slot in 2..recipe.hides + 2) player.inv[slot] = obj(HIDE)
                val results = mutableListOf<Boolean>()
                player.withProtectedAccess {
                    repeat(2) { results += makeFremennikArmour(recipe) }
                }
                assertEquals(listOf(true, false), results)
                assertEquals(recipe.fee, player.inv.count(COINS))
                assertEquals(0, player.inv.count(recipe.partGameval))
                assertEquals(1, player.inv.count(HIDE))
                assertEquals(1, player.inv.count(recipe.productGameval))
            }
        }

    @Test
    fun GameTestState.`too few hides or coins keeps everything`() =
        runGameTest {
            for (recipe in FremennikArmourRow.all()) {
                for (short in listOf(HIDE, COINS)) {
                    player.clearInv()
                    player.inv[0] = obj(COINS, if (short == COINS) recipe.fee - 1 else recipe.fee)
                    player.inv[1] = obj(recipe.partGameval)
                    val hides = if (short == HIDE) recipe.hides - 1 else recipe.hides
                    for (slot in 2 until hides + 2) player.inv[slot] = obj(HIDE)
                    val before = player.inv.objs.toList()
                    var made = true
                    player.withProtectedAccess { made = makeFremennikArmour(recipe) }
                    assertFalse(made)
                    assertEquals(before, player.inv.objs.toList())
                }
            }
        }

    @Test
    fun GameTestState.`the faceguard comes apart only with room for both pieces`() =
        runGameTest {
            player.fillInv()
            player.inv[0] = obj(JAW)
            player.inv[1] = obj(HELM)
            val results = mutableListOf<Boolean>()
            player.withProtectedAccess { repeat(2) { results += attachBasiliskJaw() } }
            assertEquals(1, player.inv.count(FACEGUARD))
            val free = player.inv.objs.indexOfFirst { it == null }
            player.inv[free] = obj("obj.beer")
            player.withProtectedAccess { results += detachBasiliskJaw() }
            assertEquals(1, player.inv.count(FACEGUARD))
            player.inv[free] = null
            player.withProtectedAccess { repeat(2) { results += detachBasiliskJaw() } }
            assertEquals(listOf(true, false, false, true, false), results)
            assertEquals(0, player.inv.count(FACEGUARD))
            assertEquals(1, player.inv.count(JAW))
            assertEquals(1, player.inv.count(HELM))
        }

    private fun obj(name: String, count: Int = 1) = InvObj(name, count)

    private companion object {
        const val COINS = "obj.coins"
        const val HIDE = "obj.dagganoth_hide"
        const val JAW = "obj.basilisk_jaw"
        const val HELM = "obj.fris_kingly_helm"
        const val FACEGUARD = "obj.neitiznot_faceguard"
    }
}

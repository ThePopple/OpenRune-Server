package org.rsmod.content.drops.tables.monsters

import dev.openrune.ServerCacheManager
import dtx.core.ArgMap
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.droptable.toDropList
import org.rsmod.content.drops.larransKeyDenominator
import org.rsmod.content.drops.slayerEnchantmentDenominator
import org.rsmod.content.drops.tables.shared.revenantArtefacts
import org.rsmod.game.entity.Player

@ResourceLock("ServerCacheManager")
class RevenantDropTablesTest {
    @Test
    fun `slots follow the wiki formula and fill the whole roll`() {
        val expected =
            mapOf(
                7 to RevenantSlots(1100, 36, 1063),
                98 to RevenantSlots(244, 138, 105),
                126 to RevenantSlots(200, 186, 13),
                135 to RevenantSlots(200, 199, 0),
            )
        for ((combatLevel, slots) in expected) {
            assertEquals(slots, revenantSlots(combatLevel))
            assertEquals(slots.total, 1 + slots.supplies + slots.coins)
        }
    }

    @Test
    fun `uniques get likelier with a skull and on a revenant task`() {
        assertEquals(RevenantUniqueRate(3, 16000), revenantUniqueRate(135, false, false))
        assertEquals(RevenantUniqueRate(3, 8800), revenantUniqueRate(135, true, false))
        assertEquals(RevenantUniqueRate(15, 8800), revenantUniqueRate(135, true, true))
        assertEquals(RevenantUniqueRate(3, 88000), revenantUniqueRate(7, false, false))
    }

    @Test
    fun `a skull shrinks the artefact pool to the better drops`() {
        val player = Player().apply { worn = invMap.getOrPut("inv.worn") }
        assertEquals(40, revenantArtefacts.selectEntries(player, ArgMap()).last().rangeEnd)

        player.skullIcon = 0
        val entries = revenantArtefacts.selectEntries(player, ArgMap())
        assertEquals(22, entries.last().rangeEnd)
        val emblems =
            entries.filter { entry ->
                entry.roll(player, ArgMap()).toDropList().any { it.obj == "obj.wild_cave_artifact_500" }
            }
        assertEquals(1, emblems.sumOf { it.weight.toInt() })
    }

    @Test
    fun `every revenant table can be rolled`() {
        val player = Player().apply {
            worn = invMap.getOrPut("inv.worn")
            inv = invMap.getOrPut("inv.inv")
        }
        val tables =
            listOf(
                revenantImpDropTable,
                revenantGoblinDropTable,
                revenantPyrefiendDropTable,
                revenantHobgoblinDropTable,
                revenantCyclopsDropTable,
                revenantHellhoundDropTable,
                revenantDemonDropTable,
                revenantOrkDropTable,
                revenantDarkBeastDropTable,
                revenantKnightDropTable,
                revenantDragonDropTable,
            )
        for (table in tables) {
            repeat(200) {
                val ether = table.roll(player, ArgMap()).toDropList().filter { it.obj == "obj.wild_cave_shard" }
                assertEquals(1, ether.size, table.tableIdentifier)
                assertEquals(0, ether.single().countChoices.orEmpty().count { it % 2 != 0 })
            }
        }
    }

    @Test
    fun `Wilderness Slayer drops scale with the monster`() {
        assertEquals(
            listOf(1698, 100, 99, 89, 50, 50),
            listOf(7, 80, 81, 135, 350, 351).map(::larransKeyDenominator),
        )
        assertEquals(
            listOf(312, 196, 80, 80),
            listOf(10, 155, 300, 500).map(::slayerEnchantmentDenominator),
        )
    }

    private companion object {
        @JvmStatic
        @BeforeAll
        fun cache() {
            val revision =
                Files.readAllLines(Path.of("game.yml"))
                    .first { it.startsWith("revision:") }
                    .substringAfter(':')
                    .trim()
                    .substringBefore('.')
                    .toInt()
            ServerCacheManager.init(revision).close()
        }
    }
}

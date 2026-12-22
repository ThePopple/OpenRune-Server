package org.rsmod.content.events.leaguetasks.drops

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.player.events.LootItem
import org.rsmod.api.player.events.LootSource
import org.rsmod.api.player.events.PlayerLootEvents
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.effects.RelicTestSupport
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class LeagueDropsScriptTest {
    @Test
    fun GameTestState.`a component drops as its finished item and other loot is untouched`() =
        runInjectedGameTest(RelicTestSupport::class, null, LeagueDropsScript::class) { support ->
            support.join(player)

            val loot = prepare("obj.ultor_vestige", "obj.coins", "obj.mokhaiotl_cloth")

            assertEquals(
                listOf("obj.ultor_ring" to 1, "obj.coins" to 1, "obj.confliction_gauntlets" to 1),
                loot,
            )
        }

    @Test
    fun GameTestState.`a soulreaper piece is always the one still missing`() =
        runInjectedGameTest(RelicTestSupport::class, null, LeagueDropsScript::class) { support ->
            support.join(player)
            val bank = support.bank(player)
            player.clearInv()
            player.inv[0] = InvObj("obj.soulreaper_axe_eye")
            player.inv[1] = InvObj("obj.soulreaper_axe_head")
            bank[0] = InvObj("obj.soulreaper_axe_lure")

            repeat(10) {
                assertEquals(
                    listOf("obj.soulreaper_axe_staff" to 1),
                    prepare("obj.soulreaper_axe_eye"),
                )
            }
        }

    private fun GameTestScope.prepare(vararg items: String): List<Pair<String, Int>> {
        val loot = items.mapTo(mutableListOf()) { LootItem(it, 1, player.inv) }
        eventBus.publish(PlayerLootEvents.Prepare(player, LootSource.Obj("obj.coins"), loot))
        return loot.map { it.item to it.count }
    }
}

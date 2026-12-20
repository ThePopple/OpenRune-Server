package org.rsmod.content.events.leaguetasks.relics

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.events.leaguetasks.relics.effects.RelicTestSupport

@Execution(ExecutionMode.SAME_THREAD)
class LeagueRelicsTest {
    @Test
    fun GameTestState.`a repick adds one relic from a lower tier and is then spent`() =
        runInjectedGameTest(RelicTestSupport::class, null) { deps ->
            val relics = deps.relics
            deps.join(player)
            val (lower, first) = deps.pick(player, "Hotfoot")
            val (tier, _) = deps.pick(player, "Reloaded")
            val second = lower.relics.values.first { it.name == "Woodsman" }
            val third = lower.relics.values.first { it.name == "Friendly Forager" }
            assertFalse(relics.canRepick(player, lower, second))

            relics.offerRepick(player, tier)
            assertTrue(relics.canRepick(player, lower, second))
            assertFalse(relics.canRepick(player, lower, first))
            assertFalse(relics.canRepick(player, tier, tier.relics.getValue(1)))

            relics.repick(player, lower, second)
            assertTrue(relics.has(player, "Hotfoot") && relics.has(player, "Woodsman"))
            assertFalse(relics.canRepick(player, lower, third))
        }

    @Test
    fun GameTestState.`slots after a two relic tier still name the right relic`() =
        runInjectedGameTest(RelicTestSupport::class, null) { deps ->
            deps.join(player)
            val names = (17..23).map { deps.relics.relicAt(player, it)?.second?.name }
            val expected =
                listOf(
                    "Culling Spree",
                    "Flow State",
                    "Reloaded",
                    "Executioner",
                    "Minion",
                    "Flask of Fervour",
                    null,
                )
            assertEquals(expected, names)
        }
}

package org.rsmod.content.events.leaguetasks

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicPassivesScript
import org.rsmod.content.events.leaguetasks.relics.effects.RelicTestSupport
import org.rsmod.content.skills.farming.farmingGrowthRate
import org.rsmod.game.entity.player.SessionStateEvent

@Execution(ExecutionMode.SAME_THREAD)
class LeagueStartTest {
    @Test
    fun GameTestState.`starting levels only ever raise and crops grow five times faster`() =
        runInjectedGameTest(
            RelicTestSupport::class,
            null,
            LeagueWorldScript::class,
            LeagueRelicPassivesScript::class,
        ) { support ->
            support.join(player)
            player.statMap.setBaseLevel("stat.herblore", 1)
            player.statMap.setBaseLevel("stat.runecrafting", 40)

            eventBus.publish(SessionStateEvent.Initialize(player))
            eventBus.publish(SessionStateEvent.Login(player))

            assertEquals(3, player.statBase("stat.herblore"))
            assertEquals(40, player.statBase("stat.runecrafting"))
            assertEquals(5, player.farmingGrowthRate)
        }
}

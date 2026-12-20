package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.content.skills.farming.FarmingCrops
import org.rsmod.content.skills.farming.FarmingHarvestEvent
import org.rsmod.content.skills.farming.FarmingPatches

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
class SoulHarvestScriptTest {
    @Test
    fun GameTestState.`a harvest pays one shard per four base experience`() =
        runInjectedGameTest(RelicTestSupport::class, null, SoulHarvestScript::class) { deps ->
            deps.join(player)
            deps.pick(player, "Soul Harvest")
            player.clearInv()
            val crop = FarmingCrops.all.first { it.name == "guam" }
            val patch = FarmingPatches.all.first { it.kind == crop.kind }

            eventBus.publish(
                FarmingHarvestEvent(player, patch, crop, "obj.unidentified_guam", 10, false, 22.5)
            )

            assertEquals(5L, player.inv.total("obj.league_soul_shard"))
        }

    @Test
    fun GameTestState.`ashes are worth their bone and other drops nothing`() =
        runInjectedGameTest(ShardDeps::class, null) { deps ->
            fun worth(item: String) =
                deps.hook.worth(checkNotNull(ServerCacheManager.getItem(item)))

            assertEquals(4, worth("obj.bones"))
            assertEquals(worth("obj.bones"), worth("obj.fiendish_ashes"))
            assertEquals(worth("obj.dragon_bones_superior"), worth("obj.infernal_ashes"))
            assertNull(worth("obj.coins"))
        }

    class ShardDeps @Inject constructor(val hook: SoulShardDropHook)
}

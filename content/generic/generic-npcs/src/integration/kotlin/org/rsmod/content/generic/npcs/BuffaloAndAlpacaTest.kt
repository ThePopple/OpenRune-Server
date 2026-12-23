package org.rsmod.content.generic.npcs

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.generic.npcs.cow.DairyCow
import org.rsmod.content.generic.npcs.sheep.Sheep
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class BuffaloAndAlpacaTest {
    @Test
    fun GameTestState.`each bucket becomes one bucket of milk and an empty pack gets none`() =
        runGameTest(DairyCow::class) {
            val done = recordActivities()
            val coords = player.coords.translate(1, 0)
            allocZoneCollision(coords)
            val buffalo = placeMapLoc(coords, "loc.varlamore_buffalo_dairy")
            player.clearInv()
            player.opLoc1(buffalo)
            advance(5)
            assertEquals(emptyList<PlayerActivity>(), done)

            player.inv[0] = InvObj(BUCKET)
            player.inv[1] = InvObj(BUCKET)
            player.opLoc1(buffalo)
            advance(30)
            assertEquals(0, player.inv.count(BUCKET))
            assertEquals(2, player.inv.count(MILK))
            assertEquals(List(2) { PlayerActivity.MilkBuffalo }, done)
        }

    @Test
    fun GameTestState.`shearing gives one wool and needs shears`() =
        runGameTest(Sheep::class) {
            val done = recordActivities()
            val coords = player.coords.translate(1, 0)
            allocZoneCollision(coords)
            val type = checkNotNull(ServerCacheManager.getNpc(ALPACA.asRSCM(RSCMType.NPC)))
            val alpaca = spawnNpc(coords, type)
            player.clearInv()
            player.opNpc1(alpaca)
            advance(5)
            assertEquals(0, player.inv.count(WOOL))

            player.inv[0] = InvObj(SHEARS)
            player.opNpc1(alpaca)
            advance(5)
            assertEquals(1, player.inv.count(WOOL))
            assertEquals(1, player.inv.count(SHEARS))
            assertEquals("npc.varlamore_alpaca_sheared_1", alpaca.visType.internalName)

            player.opNpc1(alpaca)
            advance(5)
            assertEquals(1, player.inv.count(WOOL))
            assertEquals(listOf(PlayerActivity.ShearAlpaca), done)
        }

    private fun GameTestScope.recordActivities(): List<PlayerActivity> {
        val done = mutableListOf<PlayerActivity>()
        eventBus.subscribeUnbound(PlayerActivityEvent::class.java) { done += activity }
        return done
    }

    private companion object {
        const val BUCKET = "obj.bucket_empty"
        const val MILK = "obj.bucket_milk"
        const val SHEARS = "obj.shears"
        const val WOOL = "obj.wool"
        const val ALPACA = "npc.varlamore_alpaca_1"
    }
}

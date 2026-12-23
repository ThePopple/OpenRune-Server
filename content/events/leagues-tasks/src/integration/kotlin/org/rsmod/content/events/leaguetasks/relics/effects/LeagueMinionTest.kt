package org.rsmod.content.events.leaguetasks.relics.effects

import com.google.inject.AbstractModule
import com.google.inject.multibindings.Multibinder
import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.death.NpcAttackValidateHook
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.entity.Npc
import org.rsmod.game.inv.InvObj

/* Obj transaction system is not thread-safe. */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("PlayerSkillXP.eventBus")
class LeagueMinionTest {
    @Test
    fun GameTestState.`an offering is consumed once and only while there is room`() =
        runInjectedGameTest(LeagueMinion::class, AttackHooks) { minion ->
            player.inv.fillNulls()
            for ((slot, item) in OFFERINGS.withIndex()) {
                val obj = InvObj(item)
                player.inv[slot] = obj
                assertTrue(minion.offer(player, slot, obj))
                assertFalse(minion.offer(player, slot, obj))
                assertEquals(0L, player.inv.total(item))
                assertEquals(10 + (slot + 1) * 2, minion.maxHit(player))
            }

            for (item in listOf(OFFERINGS.first(), "obj.zamorak_staff", "obj.bronze_sword")) {
                val obj = InvObj(item)
                player.inv[0] = obj
                assertFalse(minion.offer(player, 0, obj))
                assertEquals(1L, player.inv.total(item))
            }
        }

    @Test
    fun GameTestState.`loot is taken once, noted, and stays put when there is no room`() =
        runInjectedGameTest(LootDeps::class) { deps ->
            player.observerUUID = 1L
            val npc = spawnNpc(player.coords, checkNotNull(ServerCacheManager.getNpc("npc.man".asRSCM())))
            player.inv.fillNulls()
            deps.objRepo.add("obj.dragon_bones", npc.coords, 100, player, 2)
            deps.objRepo.add("obj.coins", npc.coords, 100, player, 50)

            deps.looter.loot(player, npc)
            deps.looter.loot(player, npc)
            assertEquals(2L, player.inv.total("obj.cert_dragon_bones"))
            assertEquals(50L, player.inv.total("obj.coins"))
            assertEquals(0, deps.onGround(npc))

            VarPlayerIntMapSetter.set(player, "varp.league_guardian_pickup_value", 1000)
            deps.objRepo.add("obj.coins", npc.coords, 100, player, 50)
            deps.looter.loot(player, npc)
            assertEquals(50L, player.inv.total("obj.coins"))
            assertEquals(1, deps.onGround(npc))

            VarPlayerIntMapSetter.set(player, "varp.league_guardian_pickup_value", 0)
            for (slot in player.inv.indices) {
                player.inv[slot] = InvObj("obj.bronze_sword")
            }
            deps.looter.loot(player, npc)
            assertEquals(0L, player.inv.total("obj.coins"))
            assertEquals(1, deps.onGround(npc))

            player.inv[0] = InvObj("obj.coins", Int.MAX_VALUE)
            deps.looter.loot(player, npc)
            assertEquals(Int.MAX_VALUE.toLong(), player.inv.total("obj.coins"))
            assertEquals(1, deps.onGround(npc))
        }

    class LootDeps
    @Inject
    constructor(val looter: LeagueMinionLooter, val objRepo: ObjRepository) {
        fun onGround(npc: Npc): Int = objRepo.findAll(npc.coords).count()
    }

    private object AttackHooks : AbstractModule() {
        override fun configure() {
            Multibinder.newSetBinder(binder(), NpcAttackValidateHook::class.java)
        }
    }

    private companion object {
        val OFFERINGS =
            listOf(
                "obj.zamorak_cape",
                "obj.zgs",
                "obj.zamrobetop",
                "obj.zamrobebottom",
                "obj.blessedsnake",
            )
    }
}

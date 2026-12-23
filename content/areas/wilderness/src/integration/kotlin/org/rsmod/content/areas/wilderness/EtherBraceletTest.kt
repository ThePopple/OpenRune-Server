package org.rsmod.content.areas.wilderness

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.util.Wearpos
import io.mockk.mockk
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.obj.charges.RevenantEther
import org.rsmod.api.player.hands
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.isType

@Execution(ExecutionMode.SAME_THREAD)
class EtherBraceletTest {
    class Deps @Inject constructor(val bracelet: EtherBracelet, val objRepo: ObjRepository)

    @Test
    fun GameTestState.`charging stops at the maximum and uncharging pays back once`() =
        runInjectedGameTest(Deps::class) { deps ->
            player.clearInv()
            player.inv[0] = InvObj(EtherBracelet.UNCHARGED)
            player.inv[1] = InvObj(RevenantEther.OBJ, 20_000)

            script(deps) { with(it) { applyCharge(0, 16_001) } }
            assertEquals(20_000, player.inv.count(RevenantEther.OBJ))
            script(deps) { with(it) { applyCharge(0, 16_000) } }
            script(deps) { with(it) { applyCharge(0, 1) } }
            assertEquals(4_000, player.inv.count(RevenantEther.OBJ))
            assertEquals(16_000, deps.bracelet.stored(player.inv[0]))
            assertTrue(player.inv[0].isType(EtherBracelet.CHARGED))

            script(deps) { with(it) { applyUncharge(inv, 0) } }
            script(deps) { with(it) { applyUncharge(inv, 0) } }
            assertEquals(20_000, player.inv.count(RevenantEther.OBJ))
            assertTrue(player.inv[0].isType(EtherBracelet.UNCHARGED))
        }

    @Test
    fun GameTestState.`ether that does not fit is dropped and dismantling pays once`() =
        runInjectedGameTest(Deps::class) { deps ->
            player.clearInv()
            player.inv[0] = InvObj(EtherBracelet.UNCHARGED)
            deps.bracelet.store(player.inv, 0, 500)
            player.inv[1] = InvObj(RevenantEther.OBJ, Int.MAX_VALUE)
            script(deps) { with(it) { applyDismantle(inv, 0) } }
            assertTrue(player.inv[0].isType(EtherBracelet.CHARGED))

            script(deps) { with(it) { applyUncharge(inv, 0) } }
            assertEquals(Int.MAX_VALUE, player.inv.count(RevenantEther.OBJ))
            val ether = RevenantEther.OBJ.asRSCM(RSCMType.OBJ)
            val dropped = deps.objRepo.findAll(player.coords).filter { it.type == ether }
            assertEquals(500, dropped.sumOf { it.count })

            player.inv[1] = null
            script(deps) { with(it) { applyDismantle(inv, 0) } }
            script(deps) { with(it) { applyDismantle(inv, 0) } }
            assertEquals(250, player.inv.count(RevenantEther.OBJ))
            assertEquals(0, player.inv.count(EtherBracelet.UNCHARGED))
        }

    @Test
    fun GameTestState.`a worn bracelet absorbs whole drops while switched on and has room`() =
        runInjectedGameTest(Deps::class) { deps ->
            player.hands = InvObj(EtherBracelet.UNCHARGED)
            assertFalse(deps.bracelet.absorb(player, 24))

            VarPlayerIntMapSetter.set(player, EtherBracelet.ABSORPTION_VARP, 1)
            assertTrue(deps.bracelet.absorb(player, 24))
            assertEquals(24, deps.bracelet.stored(player.hands))
            assertTrue(player.hands.isType(EtherBracelet.CHARGED))

            deps.bracelet.store(player.worn, Wearpos.Hands.slot, 15_990)
            assertFalse(deps.bracelet.absorb(player, 24))
            assertEquals(15_990, deps.bracelet.stored(player.hands))

            deps.bracelet.store(player.worn, Wearpos.Hands.slot, 1)
            assertTrue(deps.bracelet.block(player))
            assertTrue(player.hands.isType(EtherBracelet.UNCHARGED))
            assertFalse(deps.bracelet.block(player))
        }

    private fun GameTestScope.script(
        deps: Deps,
        action: EtherBraceletScript.(ProtectedAccess) -> Unit,
    ) {
        player.observerUUID = 1
        val script = EtherBraceletScript(deps.bracelet, deps.objRepo, mockk(), eventBus)
        player.withProtectedAccess { script.action(this) }
    }
}

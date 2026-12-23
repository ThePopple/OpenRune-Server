package org.rsmod.content.other.special.weapons.scripts.charge

import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.obj.charges.ObjChargeManager
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.isType
import org.rsmod.game.world.WorldType

@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("ServerCacheManager")
class ScytheOfViturChargingTest {
    class Deps @Inject constructor(val charges: ObjChargeManager, val objRepo: ObjRepository)

    private fun GameTestScope.setUp(world: WorldType, runes: Int, vials: Int) {
        player.worldType = world
        player.clearInv()
        player.inv[SLOT] = InvObj("obj.scythe_of_vitur_uncharged")
        if (runes > 0) player.inv[1] = InvObj("obj.bloodrune", runes)
        repeat(vials) { player.inv[2 + it] = InvObj("obj.vial_blood") }
    }

    private fun GameTestScope.charge(deps: Deps, requested: Int) {
        val script = ScytheOfViturCharging(deps.charges, deps.objRepo)
        player.withProtectedAccess { with(script) { applyCharge(SLOT, requested) } }
    }

    private fun GameTestScope.uncharge(deps: Deps, refund: Boolean) {
        val script = ScytheOfViturCharging(deps.charges, deps.objRepo)
        player.withProtectedAccess { with(script) { applyUncharge(SLOT, refund) } }
    }

    private fun GameTestScope.charges(deps: Deps) =
        deps.charges.getCharges(player.inv[SLOT], "varobj.tumeken_charges")

    private fun GameTestScope.assertHeld(deps: Deps, scythe: String, charges: Int, runes: Int) {
        assertTrue(player.inv[SLOT].isType(scythe))
        assertEquals(charges, charges(deps))
        assertEquals(runes, player.inv.count("obj.bloodrune"))
    }

    @Test
    fun GameTestState.`a vial and 200 runes add 100 charges and the well gives them back`() =
        runInjectedGameTest(Deps::class) { deps ->
            setUp(WorldType.MAIN, runes = 500, vials = 2)

            charge(deps, 200)
            assertHeld(deps, "obj.scythe_of_vitur", charges = 200, runes = 100)
            assertEquals(0, player.inv.count("obj.vial_blood"))

            deps.charges.setValue(player.inv, SLOT, "varobj.tumeken_charges", 199)
            uncharge(deps, refund = true)
            assertHeld(deps, "obj.scythe_of_vitur_uncharged", charges = 0, runes = 300)
            assertEquals(1, player.inv.count("obj.cert_vial_blood"))
        }

    @Test
    fun GameTestState.`charging without enough of either takes nothing`() =
        runInjectedGameTest(Deps::class) { deps ->
            setUp(WorldType.MAIN, runes = 1_000, vials = 1)
            charge(deps, 200)
            charge(deps, 50)
            assertHeld(deps, "obj.scythe_of_vitur_uncharged", charges = 0, runes = 1_000)
            assertEquals(1, player.inv.count("obj.vial_blood"))
        }

    @Test
    fun GameTestState.`leagues charge with blood runes only and never create vials`() =
        runInjectedGameTest(Deps::class) { deps ->
            setUp(WorldType.DEMONIC_PACTS_LEAGUE, runes = 301, vials = 0)

            charge(deps, 151)
            assertHeld(deps, "obj.scythe_of_vitur_uncharged", charges = 0, runes = 301)
            charge(deps, 150)
            assertHeld(deps, "obj.scythe_of_vitur", charges = 150, runes = 1)

            uncharge(deps, refund = true)
            assertHeld(deps, "obj.scythe_of_vitur_uncharged", charges = 0, runes = 201)
            assertEquals(0, player.inv.count("obj.cert_vial_blood"))
        }

    @Test
    fun GameTestState.`a full scythe takes nothing and uncharging away from the well returns nothing`() =
        runInjectedGameTest(Deps::class) { deps ->
            setUp(WorldType.DEMONIC_PACTS_LEAGUE, runes = 100_000, vials = 0)
            charge(deps, 20_000)
            charge(deps, 1)
            assertHeld(deps, "obj.scythe_of_vitur", charges = 20_000, runes = 60_000)

            uncharge(deps, refund = false)
            uncharge(deps, refund = true)
            assertHeld(deps, "obj.scythe_of_vitur_uncharged", charges = 0, runes = 60_000)
        }

    private companion object {
        const val SLOT = 0
    }
}

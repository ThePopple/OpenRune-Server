package org.rsmod.content.other.special.weapons.scripts.charge

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.util.Wearpos
import io.mockk.mockk
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.CombatChargeManager
import org.rsmod.api.obj.charges.ObjChargeManager
import org.rsmod.api.obj.charges.RevenantEther
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.righthand
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.api.weapons.WeaponAttackManager
import org.rsmod.api.weapons.WeaponRegistry
import org.rsmod.api.weapons.WeaponRepository
import org.rsmod.content.other.special.weapons.ranged.RevenantBowWeapons
import org.rsmod.content.other.special.weapons.scripts.RevenantWeaponUpgrades
import org.rsmod.game.inv.InvObj
import org.rsmod.game.inv.isType
import org.rsmod.map.CoordGrid

@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("ServerCacheManager")
class RevenantWeaponTest {
    class Deps
    @Inject
    constructor(
        val charges: ObjChargeManager,
        val combatCharges: CombatChargeManager,
        val objRepo: ObjRepository,
    )

    private fun GameTestScope.script(
        deps: Deps,
        action: suspend RevenantWeaponCharging.(ProtectedAccess) -> Unit,
    ) {
        player.observerUUID = 1
        val script = RevenantWeaponCharging(deps.charges, deps.objRepo)
        player.withProtectedAccess { script.action(this) }
    }

    private fun GameTestScope.charge(deps: Deps, weapon: RevenantWeapon, requested: Int) =
        script(deps) { access -> with(access) { applyCharge(weapon, player.inv, SLOT, requested) } }

    private fun GameTestScope.uncharge(deps: Deps, weapon: RevenantWeapon) =
        script(deps) { access -> with(access) { applyUncharge(weapon, player.inv, SLOT) } }

    private fun GameTestScope.dismantle(deps: Deps, weapon: RevenantWeapon) =
        script(deps) { access -> with(access) { applyDismantle(weapon, player.inv, SLOT) } }

    private fun GameTestScope.combine(weapon: RevenantWeapon) {
        player.withProtectedAccess { with(RevenantWeaponUpgrades()) { combine(weapon) } }
    }

    private fun GameTestScope.fillInv(obj: String) {
        for (slot in player.inv.indices) {
            player.inv[slot] = InvObj(obj)
        }
    }

    private fun GameTestScope.dropped(deps: Deps, obj: String): Int =
        deps.objRepo.findAll(player.coords).filter { it.type == obj.asRSCM(RSCMType.OBJ) }.sumOf { it.count }

    @Test
    fun GameTestState.`charging twice moves each ether once and stops at the maximum`() =
        runInjectedGameTest(Deps::class) { deps ->
            for (weapon in BOWS_AND_MACES) {
                player.clearInv()
                player.inv[1] = InvObj(RevenantEther.OBJ, 40_000)
                player.inv[SLOT] = InvObj(weapon.uncharged)

                charge(deps, weapon, 17_000)
                charge(deps, weapon, 17_000)
                charge(deps, weapon, 1)

                assertTrue(player.inv[SLOT].isType(weapon.charged))
                assertEquals(17_000, RevenantEther.stored(player.inv[SLOT]))
                assertEquals(23_000, player.inv.count(RevenantEther.OBJ))
            }
        }

    @Test
    fun GameTestState.`uncharging twice pays the ether back once`() =
        runInjectedGameTest(Deps::class) { deps ->
            for (weapon in BOWS_AND_MACES) {
                player.clearInv()
                player.inv[SLOT] = InvObj(weapon.charged)
                deps.charges.setValue(player.inv, SLOT, RevenantEther.CHARGES_VAROBJ, 5_000)

                uncharge(deps, weapon)
                uncharge(deps, weapon)

                assertTrue(player.inv[SLOT].isType(weapon.uncharged))
                assertEquals(0, RevenantEther.stored(player.inv[SLOT]))
                assertEquals(5_000, player.inv.count(RevenantEther.OBJ))
            }
        }

    @Test
    fun GameTestState.`uncharging drops the ether when it cannot be held`() =
        runInjectedGameTest(Deps::class) { deps ->
            val weapon = RevenantWeapon.CRAWS_BOW
            player.telejump(FULL_INV_TILE)
            fillInv("obj.bronze_dagger")
            player.inv[SLOT] = InvObj(weapon.charged)
            deps.charges.setValue(player.inv, SLOT, RevenantEther.CHARGES_VAROBJ, 5_000)
            uncharge(deps, weapon)
            assertEquals(5_000, dropped(deps, RevenantEther.OBJ))

            player.telejump(FULL_STACK_TILE)
            player.clearInv()
            player.inv[1] = InvObj(RevenantEther.OBJ, Int.MAX_VALUE)
            player.inv[SLOT] = InvObj(weapon.charged)
            deps.charges.setValue(player.inv, SLOT, RevenantEther.CHARGES_VAROBJ, 5_000)
            uncharge(deps, weapon)
            assertEquals(Int.MAX_VALUE, player.inv.count(RevenantEther.OBJ))
            assertEquals(5_000, dropped(deps, RevenantEther.OBJ))
        }

    @Test
    fun GameTestState.`dismantling a base weapon gives ether once and refuses a charged one`() =
        runInjectedGameTest(Deps::class) { deps ->
            val weapon = RevenantWeapon.VIGGORAS_CHAINMACE
            player.clearInv()
            player.inv[SLOT] = InvObj(weapon.charged)
            dismantle(deps, weapon)
            assertTrue(player.inv[SLOT].isType(weapon.charged))

            player.inv[SLOT] = InvObj(weapon.uncharged)
            dismantle(deps, weapon)
            dismantle(deps, weapon)
            assertEquals(0, player.inv.count(weapon.uncharged))
            assertEquals(7_500, player.inv.count(RevenantEther.OBJ))
        }

    @Test
    fun GameTestState.`an upgrade can be made and taken apart without gaining or losing items`() =
        runInjectedGameTest(Deps::class) { deps ->
            for (weapon in listOf(RevenantWeapon.WEBWEAVER_BOW, RevenantWeapon.URSINE_CHAINMACE)) {
                val upgrade = weapon.upgrade!!
                player.clearInv()
                combine(weapon)
                assertEquals(0, player.inv.count(weapon.uncharged))

                fillInv("obj.bronze_dagger")
                player.inv[SLOT] = InvObj(upgrade.base)
                combine(weapon)
                assertEquals(1, player.inv.count(upgrade.base))

                player.inv[1] = InvObj(upgrade.part)
                combine(weapon)
                combine(weapon)
                assertTrue(player.inv[SLOT].isType(weapon.uncharged))
                assertEquals(1, player.inv.count(weapon.uncharged))
                assertEquals(0, player.inv.count(upgrade.base) + player.inv.count(upgrade.part))

                player.inv[1] = InvObj("obj.bronze_dagger")
                dismantle(deps, weapon)
                dismantle(deps, weapon)
                assertEquals(0, player.inv.count(weapon.uncharged))
                assertEquals(1, player.inv.count(upgrade.base))
                assertEquals(1, dropped(deps, upgrade.part))
            }
        }

    @Test
    fun GameTestState.`a revenant bow fires one ether a shot without arrows and keeps its deposit`() =
        runInjectedGameTest(Deps::class) { deps ->
            val registry = WeaponRegistry()
            with(RevenantBowWeapons(deps.combatCharges)) {
                WeaponRepository(registry).register(mockk<WeaponAttackManager>(relaxed = true))
            }
            val target = spawnNpc(player.coords.translateX(3), checkNotNull(ServerCacheManager.getNpc("npc.man")))
            player.righthand = InvObj(RevenantWeapon.CRAWS_BOW.charged)
            deps.charges.setValue(
                player.worn,
                Wearpos.RightHand.slot,
                RevenantEther.CHARGES_VAROBJ,
                1_002,
            )
            for (left in listOf(1_001, 1_000, 1_000)) {
                val bow = player.righthand!!
                player.withProtectedAccess {
                    with(registry.getRanged(bow)!!) {
                        attack(target, CombatAttack.Ranged(bow, null, null))
                    }
                }
                assertEquals(left, RevenantEther.stored(player.righthand))
            }
            assertTrue(player.righthand.isType(RevenantWeapon.CRAWS_BOW.charged))
        }

    private companion object {
        const val SLOT = 0
        val FULL_INV_TILE = CoordGrid(3222, 3220)
        val FULL_STACK_TILE = CoordGrid(3224, 3222)
        val BOWS_AND_MACES =
            listOf(
                RevenantWeapon.CRAWS_BOW,
                RevenantWeapon.WEBWEAVER_BOW,
                RevenantWeapon.VIGGORAS_CHAINMACE,
                RevenantWeapon.URSINE_CHAINMACE,
            )
    }
}

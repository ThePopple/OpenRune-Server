package org.rsmod.content.skills.smithing

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class CalcifiedDepositTest {
    @Test
    fun GameTestState.`each deposit gives either shards or one moth`() =
        runInjectedGameTest(CalcifiedDepositScript::class, null, CalcifiedDepositScript::class) {
            script ->
            for (roll in 0..3) {
                player.fillInv()
                player.inv[0] = InvObj(DEPOSIT)
                random.next = roll
                if (roll != 0) random.then = 5
                val results = mutableListOf<Boolean>()
                repeat(2) {
                    player.withProtectedAccess { with(script) { results += crushDeposit() } }
                }
                assertEquals(listOf(true, false), results)
                assertEquals(0, player.inv.count(DEPOSIT))
                assertEquals(if (roll == 0) 1 else 0, player.inv.count(MOTH))
                assertEquals(if (roll == 0) 0 else 5, player.inv.count(SHARD))
            }
        }

    @Test
    fun GameTestState.`an anvil click crushes every deposit three ticks apart`() =
        runInjectedGameTest(CalcifiedDepositScript::class, null, CalcifiedDepositScript::class) {
            script ->
            player.clearInv()
            player.inv[0] = InvObj("obj.hammer")
            for (slot in 1..3) player.inv[slot] = InvObj(DEPOSIT)
            player.withProtectedAccess { with(script) { startCrushing() } }
            val left = mutableListOf<Int>()
            repeat(10) {
                advance()
                left += player.inv.count(DEPOSIT)
            }
            assertEquals(listOf(3, 3, 2, 2, 2, 1, 1, 1, 0, 0), left)
        }

    @Test
    fun GameTestState.`a full shard stack keeps the deposit`() =
        runInjectedGameTest(CalcifiedDepositScript::class, null, CalcifiedDepositScript::class) {
            script ->
            player.clearInv()
            player.inv[0] = InvObj(DEPOSIT)
            player.inv[1] = InvObj(SHARD, Int.MAX_VALUE)
            random.next = 1
            random.then = 5
            player.withProtectedAccess { with(script) { assertFalse(crushDeposit()) } }
            assertEquals(1, player.inv.count(DEPOSIT))
            assertEquals(Int.MAX_VALUE, player.inv.count(SHARD))
        }

    @Test
    fun GameTestState.`the metal press swaps one bar for one sheet`() =
        runGameTest(MetalPressScript::class) {
            player.fillInv()
            player.inv[0] = InvObj("obj.iron_bar")
            val results = mutableListOf<Boolean>()
            repeat(2) { player.withProtectedAccess { results += pressSheet() } }
            assertEquals(listOf(true, false), results)
            assertEquals(0, player.inv.count("obj.iron_bar"))
            assertEquals(1, player.inv.count("obj.iron_sheet"))
        }

    private companion object {
        const val DEPOSIT = "obj.calcified_deposit"
        const val MOTH = "obj.varlamore_mining_teleport"
        const val SHARD = "obj.blessed_bone_shard"
    }
}

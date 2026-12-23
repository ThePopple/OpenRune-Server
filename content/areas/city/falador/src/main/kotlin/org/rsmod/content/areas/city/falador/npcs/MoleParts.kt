package org.rsmod.content.areas.city.falador.npcs

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import org.rsmod.api.enums.BirdNestWysonEnums.bird_nest_wyson_mole_parts
import org.rsmod.api.enums.BirdNestWysonEnums.bird_nest_wyson_types
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.events.PlayerActivity
import org.rsmod.api.player.events.PlayerActivityEvent
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.random.GameRandom

/** Wyson's trade of bird nests for giant mole parts, noted or not. */
object MoleParts {
    private val nestsByPart by lazy {
        bird_nest_wyson_mole_parts.filterValuesNotNull().backing.mapKeys { it.key.id }
    }
    private val nestWeights by lazy {
        bird_nest_wyson_types.filterValuesNotNull().backing.mapKeys { it.key.id }
    }

    fun anyHeld(access: ProtectedAccess): Boolean = access.inv.any { it?.id in nestsByPart }

    /**
     * Swaps parts one at a time until none are left or the next one's nests do not fit, and returns
     * whether every part was traded.
     */
    fun tradeAll(access: ProtectedAccess, random: GameRandom): Boolean {
        var claws = 0
        for ((part, nests) in nestsByPart) {
            while (access.inv.any { it?.id == part }) {
                if (!access.trade(part, List(nests) { rollNest(random) })) {
                    break
                }
                if (part in CLAWS) {
                    claws++
                }
            }
        }
        if (claws > 0) {
            val traded = PlayerActivityEvent(access.player, PlayerActivity.TradeMoleClaws, claws)
            access.publish(traded)
        }
        return !anyHeld(access)
    }

    private fun ProtectedAccess.trade(part: Int, nests: List<Int>): Boolean =
        player
            .invTransaction(inv) {
                val target = select(inv)
                delete(target, part, count = 1)
                nests.forEach { add(target, it, count = 1) }
            }
            .success

    private fun rollNest(random: GameRandom): Int {
        var roll = random.of(nestWeights.values.sum())
        return nestWeights.entries.first {
            roll -= it.value
            roll < 0
        }.key
    }

    private val CLAWS by lazy {
        setOf("obj.mole_claw".asRSCM(RSCMType.OBJ), "obj.cert_mole_claw".asRSCM(RSCMType.OBJ))
    }
}

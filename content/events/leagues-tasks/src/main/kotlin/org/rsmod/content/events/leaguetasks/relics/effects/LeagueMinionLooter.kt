package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.types.ItemServerType
import jakarta.inject.Inject
import org.rsmod.api.invtx.invAdd
import org.rsmod.api.market.MarketPrices
import org.rsmod.api.player.hook.PlayerObjTakeValidator
import org.rsmod.api.player.quiver
import org.rsmod.api.player.righthand
import org.rsmod.api.player.vars.boolVarBit
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.repo.obj.ObjRepository
import org.rsmod.game.MapClock
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.obj.Obj

/** Picks up what a kill dropped, plus the owner's spent ammunition around it. */
class LeagueMinionLooter
@Inject
constructor(
    private val objRepo: ObjRepository,
    private val takeValidator: PlayerObjTakeValidator,
    private val prices: MarketPrices,
    private val mapClock: MapClock,
) {
    private val Player.lootingDisabled by boolVarBit("varbit.league_guardian_pickup_items_disabled")
    private val Player.notingDisabled by boolVarBit("varbit.league_guardian_pickup_noted_disabled")
    private val Player.minimumValue by intVarp("varp.league_guardian_pickup_value")

    fun loot(player: Player, npc: Npc) {
        if (player.lootingDisabled) {
            return
        }
        val ammo = setOfNotNull(player.quiver?.id, player.righthand?.id)
        for (x in 0 until npc.size) {
            for (z in 0 until npc.size) {
                val here = objRepo.findAll(npc.coords.translate(x, z)).toList()
                for (obj in here) {
                    val dropped = obj.timerCycle == mapClock.cycle
                    if (obj.isPrivate && obj.isVisibleTo(player) && (dropped || obj.type in ammo)) {
                        take(player, obj, isAmmo = obj.type in ammo)
                    }
                }
            }
        }
    }

    private fun take(player: Player, obj: Obj, isAmmo: Boolean) {
        val type = ServerCacheManager.getItem(obj.type) ?: return
        if (!isAmmo && !isWorthTaking(player, type, obj.count)) {
            return
        }
        if (takeValidator.validate(player, obj, type) != null) {
            return
        }
        val add =
            player.invAdd(
                inv = player.inv,
                obj = obj.type,
                count = obj.count,
                cert = !player.notingDisabled,
                autoCommit = false,
            )
        if (add.success && objRepo.del(obj)) {
            add.commitAll()
        }
    }

    /** Items without a market price, such as clue scrolls, are always worth taking. */
    private fun isWorthTaking(player: Player, type: ItemServerType, count: Int): Boolean {
        val price = prices[type] ?: return true
        return price.toLong() * count >= player.minimumValue
    }
}

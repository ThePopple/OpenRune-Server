package org.rsmod.content.events.leaguetasks

import jakarta.inject.Inject
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.config.constants
import org.rsmod.api.death.NpcAttackValidateHook
import org.rsmod.api.death.NpcAttackValidateResult
import org.rsmod.api.npc.isValidTarget
import org.rsmod.api.npc.vars.intVarn
import org.rsmod.api.npc.vars.typePlayerUidVarn
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.PathingEntity
import org.rsmod.game.entity.Player
import org.rsmod.game.interact.InteractionOp
import org.rsmod.map.zone.ZoneKey

/** Finds the npcs a league effect may hit without the player having attacked them. */
class LeagueNearbyTargets
@Inject
constructor(
    private val npcs: NpcRepository,
    private val areas: AreaChecker,
    private val attackHooks: Set<NpcAttackValidateHook>,
) {
    private val Npc.lastCombat by intVarn("varn.lastcombat")
    private val Npc.aggressivePlayer by typePlayerUidVarn("varn.aggressive_player")

    /** [radius] can be at most 8 tiles, the reach of the neighbouring zones. */
    fun find(player: Player, centre: PathingEntity, radius: Int): List<Npc> =
        npcs
            .findAll(ZoneKey.from(centre.coords), zoneRadius = 1)
            .filter {
                it.level == centre.level &&
                    centre.isWithinDistance(it, radius) &&
                    canHit(player, it)
            }
            .toList()

    private fun canHit(player: Player, npc: Npc): Boolean =
        npc.isValidTarget() &&
            npc.visType.hasOp(InteractionOp.Op2.slot) &&
            isFreeToFight(player, npc) &&
            attackHooks.none { it.validate(player, npc) is NpcAttackValidateResult.Deny }

    private fun isFreeToFight(player: Player, npc: Npc): Boolean =
        areas.inArea("area.multiway", npc.coords) ||
            npc.lastCombat + constants.combat_activecombat_delay <= player.currentMapClock ||
            npc.aggressivePlayer == null ||
            npc.aggressivePlayer == player.uid
}

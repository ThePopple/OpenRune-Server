package org.rsmod.content.events.leaguetasks.pacts.effects

import jakarta.inject.Inject
import org.rsmod.api.npc.hit.modifier.NpcHitModifier
import org.rsmod.api.npc.hit.queueHit
import org.rsmod.api.npc.isValidTarget
import org.rsmod.api.player.bonus.CombatPacts
import org.rsmod.api.player.bonus.WornBonuses
import org.rsmod.api.player.events.PlayerHitEvents
import org.rsmod.api.player.lefthand
import org.rsmod.api.player.righthand
import org.rsmod.api.player.stat.defenceLvl
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.NpcList
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.Hit
import org.rsmod.game.hit.HitType
import org.rsmod.game.type.getOrNull
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Demonic Pacts that answer an npc's hit: Thorns, reflecting, and healing off a block. */
class PactDefenceScript
@Inject
constructor(
    private val random: GameRandom,
    private val bonuses: WornBonuses,
    private val npcs: NpcList,
    private val npcHitModifier: NpcHitModifier,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<PlayerHitEvents.Land> {
            if (!blocked && hit.damage > 0 && player.reflects()) {
                val attacker = hit.attacker() ?: return@onEvent
                blocked = true
                attacker.queueHit(player, 1, HitType.Typeless, hit.damage, npcHitModifier)
            }
        }
        onEvent<PlayerHitEvents.Impact> {
            val attacker = hit.attacker() ?: return@onEvent
            thorns(attacker)
            if (hit.damage == 0) {
                healOffBlock()
            }
        }
    }

    private fun Player.reflects(): Boolean =
        vars["varbit.talent_shield_reflect"] > 0 &&
            wearsShield() &&
            random.of(maxExclusive = REFLECT_SCALE) < defenceLvl

    private fun PlayerHitEvents.Impact.thorns(attacker: Npc) {
        val base = player.vars["varbit.talent_thorns_damage"]
        if (base == 0 || !player.wearsShield()) {
            return
        }
        val damage = base + player.recoilBonus()
        attacker.queueHit(player, 1, HitType.Melee, damage, npcHitModifier)
        if (player.vars["varbit.talent_thorns_double_hit"] > 0) {
            attacker.queueHit(player, 1, HitType.Melee, damage / 2, npcHitModifier)
        }
        val healChance = player.vars["varbit.talent_melee_distance_healing_chance"]
        if (random.of(maxExclusive = 100) < healChance) {
            player.pactHeal(player.distanceTo(attacker))
        }
    }

    private fun PlayerHitEvents.Impact.healOffBlock() {
        if (player.vars["varbit.talent_shield_block_heal"] == 0) {
            return
        }
        if (player.lefthand != null || player.wearsShield()) {
            player.pactHeal(BLOCK_RESTORE)
            player.pactRestorePrayer(BLOCK_RESTORE)
        }
    }

    private fun Player.recoilBonus(): Int {
        if (vars["varbit.talent_defence_recoil_scaling"] == 0) {
            return 0
        }
        val worn = bonuses.calculate(this)
        val total = worn.defStab + worn.defSlash + worn.defCrush + worn.defMagic + worn.defRange
        return (total / 100).coerceAtLeast(0)
    }

    private fun Player.wearsShield(): Boolean {
        val bulwark = getOrNull(righthand)?.isCategoryType("category.dinhs_bulwark") == true
        return bulwark || getOrNull(lefthand)?.let(CombatPacts::isShield) == true
    }

    private fun Hit.attacker(): Npc? =
        if (isFromNpc) resolveNpcSource(npcs)?.takeIf { it.isValidTarget() } else null

    private companion object {
        const val REFLECT_SCALE = 1000
        const val BLOCK_RESTORE = 2
    }
}

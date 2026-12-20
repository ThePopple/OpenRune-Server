package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.config.constants
import org.rsmod.api.death.NpcAttackValidateHook
import org.rsmod.api.death.NpcAttackValidateResult
import org.rsmod.api.mechanics.toxins.impl.PlayerBleed
import org.rsmod.api.mechanics.toxins.impl.PlayerPoison
import org.rsmod.api.mechanics.toxins.impl.PlayerVenom
import org.rsmod.api.npc.hit.modifier.NpcHitModifier
import org.rsmod.api.npc.hit.queueHit
import org.rsmod.api.npc.isValidTarget
import org.rsmod.api.npc.vars.intVarn
import org.rsmod.api.npc.vars.typePlayerUidVarn
import org.rsmod.api.player.events.PlayerHitEvents
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.baseHitpointsLvl
import org.rsmod.api.player.stat.basePrayerLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.player.stat.prayerLvl
import org.rsmod.api.player.stat.statHeal
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onPlayerAttackImpact
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.api.specials.energy.SpecialAttackEnergy
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.Player
import org.rsmod.game.hit.HitType
import org.rsmod.game.interact.InteractionOp
import org.rsmod.game.queue.WorldQueueList
import org.rsmod.game.world.WorldType
import org.rsmod.map.zone.ZoneKey
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** `league_relic_flask_of_fervour_cooldown` is the `map_clock` the client counts down to. */
// TODO: damage to players, see docs/league-relics.md
class FlaskOfFervourScript
@Inject
constructor(
    private val energy: SpecialAttackEnergy,
    private val npcs: NpcRepository,
    private val areas: AreaChecker,
    private val worldQueues: WorldQueueList,
    private val npcHitModifier: NpcHitModifier,
    private val attackHooks: Set<NpcAttackValidateHook>,
) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private val Player.clock by intVarp("varp.map_clock")
    private var Player.readyAt by intVarp(COOLDOWN_VARP)
    private var Player.activeUntil by intVarp("varp.league_flask_active_until")

    private val Npc.lastCombat by intVarn("varn.lastcombat")
    private val Npc.aggressivePlayer by typePlayerUidVarn("varn.aggressive_player")

    private val unaffected by lazy {
        UNAFFECTED.mapTo(mutableSetOf()) { it.asRSCM(RSCMType.NPC) }
    }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(FLASK)
            }
        }
        onPlayerLogin { player.clearStaleCooldown() }
        onOpHeld1(FLASK) { activate() }
        onOpHeld3(FLASK) { check() }
        onOpHeld5(FLASK) { destroyRelicItem(it) }

        onEvent<PlayerHitEvents.Land> {
            if (player.isFlaskActive) {
                blocked = true
            }
        }
        onPlayerAttackImpact {
            if (hit.type != HitType.Typeless || !player.isFlaskActive) {
                player.reduceCooldown(hit.damage / DAMAGE_PER_CYCLE)
            }
        }
    }

    private val Player.isFlaskActive: Boolean
        get() = activeUntil >= clock

    private val Player.cooldown: Int
        get() = (readyAt - clock).coerceIn(0, COOLDOWN_CYCLES)

    private fun Player.reduceCooldown(cycles: Int) {
        if (cycles > 0 && cooldown > 0) {
            readyAt = (readyAt - cycles).coerceAtLeast(clock)
        }
    }

    /** `map_clock` starts again when the server does, so a saved cooldown can be out of reach. */
    private fun Player.clearStaleCooldown() {
        if (readyAt - clock > COOLDOWN_CYCLES) {
            readyAt = 0
        }
    }

    private fun ProtectedAccess.check() {
        if (player.cooldown == 0) {
            mes("The flask is full.")
        } else {
            mes("The flask will be full again in ${formatCycles(player.cooldown)}.")
        }
    }

    private fun ProtectedAccess.activate() {
        if (player.cooldown > 0) {
            check()
            return
        }
        player.readyAt = player.clock + COOLDOWN_CYCLES
        player.activeUntil = player.clock + EXPLOSION_DELAYS.last()
        player.restore()
        anim("seq.human_drink_from_vial_cadava")
        mes("You drink from the flask and feel demonic energy surge through you.")
        for (delay in EXPLOSION_DELAYS) {
            worldQueues.add(delay) { player.explode() }
        }
    }

    private fun Player.restore() {
        statHeal("stat.hitpoints", (baseHitpointsLvl - hitpoints).coerceAtLeast(0), 0)
        statHeal("stat.prayer", (basePrayerLvl - prayerLvl).coerceAtLeast(0), 0)
        energy.addSpecialEnergy(this, constants.sa_max_energy)
        PlayerPoison.clear(this)
        PlayerVenom.clear(this)
        PlayerBleed.clear(this)
    }

    private fun Player.explode() {
        if (!isSlotAssigned || hitpoints == 0) {
            return
        }
        spotanim("spotanim.trailblazer_undying_retribution_spotanim_01")
        val damage = basePrayerLvl * PRAYER_PERCENT / 100
        val targets =
            npcs
                .findAll(ZoneKey.from(coords), zoneRadius = 1)
                .filter { it.level == level && isWithinDistance(it, RADIUS) && canHit(it) }
                .toList()
        for (npc in targets) {
            npc.queueHit(this, 1, HitType.Typeless, damage, npcHitModifier)
        }
    }

    private fun Player.canHit(npc: Npc): Boolean =
        npc.isValidTarget() &&
            npc.visType.hasOp(InteractionOp.Op2.slot) &&
            npc.visType.id !in unaffected &&
            isFreeToFight(npc) &&
            attackHooks.none { it.validate(this, npc) is NpcAttackValidateResult.Deny }

    private fun Player.isFreeToFight(npc: Npc): Boolean =
        areas.inArea("area.multiway", npc.coords) ||
            npc.lastCombat + constants.combat_activecombat_delay <= currentMapClock ||
            npc.aggressivePlayer == null ||
            npc.aggressivePlayer == uid

    private fun formatCycles(cycles: Int): String {
        val seconds = (cycles * 3 + 4) / 5
        return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    }

    private companion object {
        const val RELIC = "Flask of Fervour"
        const val FLASK = "obj.league_flask_of_fervour"
        const val COOLDOWN_VARP = "varp.league_relic_flask_of_fervour_cooldown"
        const val COOLDOWN_CYCLES = 300
        const val DAMAGE_PER_CYCLE = 10
        const val PRAYER_PERCENT = 60
        const val RADIUS = 3

        val EXPLOSION_DELAYS = listOf(1, 2, 4)

        val UNAFFECTED =
            listOf(
                "npc.yama",
                "npc.pmoon_boss_blood_moon",
                "npc.pmoon_boss_blue_moon",
                "npc.pmoon_boss_eclipse_moon",
            )
    }
}

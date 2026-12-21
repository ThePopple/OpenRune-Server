package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.types.ItemServerType
import dev.openrune.types.NpcMode
import dev.openrune.types.NpcServerType
import dev.openrune.types.aconverted.SpotanimType
import jakarta.inject.Inject
import org.rsmod.api.area.checker.AreaChecker
import org.rsmod.api.combat.formulas.AccuracyFormulae
import org.rsmod.api.combat.formulas.accuracy.AccuracyOperations
import org.rsmod.api.config.refs.params
import org.rsmod.api.enums.LeagueEnums.league_minion_offerings
import org.rsmod.api.invtx.invDel
import org.rsmod.api.npc.hit.modifier.NpcHitModifier
import org.rsmod.api.npc.hit.queueHit
import org.rsmod.api.npc.isValidTarget
import org.rsmod.api.npc.owner.assignSpawnOwner
import org.rsmod.api.npc.owner.isSpawnOwnedBy
import org.rsmod.api.player.vars.boolVarBit
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.random.GameRandom
import org.rsmod.api.repo.npc.NpcRepository
import org.rsmod.api.repo.world.WorldRepository
import org.rsmod.api.route.RayCastValidator
import org.rsmod.content.events.leaguetasks.LeagueNearbyTargets
import org.rsmod.game.MapClock
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.NpcList
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.npc.NpcUid
import org.rsmod.game.hit.HitOrigin
import org.rsmod.game.hit.HitType
import org.rsmod.game.hit.withHitOrigin
import org.rsmod.game.inv.InvObj
import org.rsmod.game.movement.MoveSpeed
import org.rsmod.game.type.getInvObj
import org.rsmod.map.CoordGrid
import org.rsmod.routefinder.collision.CollisionFlagMap
import org.rsmod.routefinder.flag.CollisionFlag

/** Marks a hit dealt by the Minion relic, so it does not count as the player's own attack. */
object MinionHit : HitOrigin

/** The Minion relic's fighter: summoning, following, and attacking what its owner attacks. */
class LeagueMinion
@Inject
constructor(
    private val npcRepo: NpcRepository,
    private val npcList: NpcList,
    private val worldRepo: WorldRepository,
    private val mapClock: MapClock,
    private val collision: CollisionFlagMap,
    private val rayCast: RayCastValidator,
    private val areas: AreaChecker,
    private val nearby: LeagueNearbyTargets,
    private val random: GameRandom,
    private val npcHitModifier: NpcHitModifier,
) {
    private var Player.minionNpc by intVarp("varp.league_minion_npc")
    private var Player.minionTarget by intVarp("varp.league_minion_target")
    private var Player.minionUntil by intVarp("varp.league_minion_until")
    private var Player.nextAttack by intVarp("varp.league_minion_next_attack")
    private var Player.active by boolVarBit("varbit.league_guardian_active")
    private val Player.aoeDisabled by boolVarBit("varbit.league_guardian_aoe_disabled")
    private val Player.followDisabled by boolVarBit("varbit.league_guardian_follow_disabled")
    private var Player.item1 by intVarBit("varbit.league_minion_item_1")
    private var Player.item2 by intVarBit("varbit.league_minion_item_2")
    private var Player.item3 by intVarBit("varbit.league_minion_item_3")
    private var Player.item4 by intVarBit("varbit.league_minion_item_4")
    private var Player.item5 by intVarBit("varbit.league_minion_item_5")

    private val offerings: Set<Int> by lazy {
        league_minion_offerings.filterValuesNotNull().map { (item, _) -> item.id }.toSet()
    }

    fun find(player: Player): Npc? =
        NpcUid(player.minionNpc)
            .takeIf { player.minionNpc != NONE }
            ?.resolve(npcList)
            ?.takeIf { it.isSpawnOwnedBy(player) }

    fun minutesLeft(player: Player): Int =
        (player.minionUntil - mapClock.cycle + CYCLES_PER_MINUTE - 1) / CYCLES_PER_MINUTE

    fun summon(player: Player) {
        dismiss(player)
        val npc = Npc(Style.Magic.npcType(), besideTile(player))
        npc.mode = NpcMode.None
        npc.defaultMoveSpeed = MoveSpeed.Run
        npcRepo.add(npc, DURATION)
        npc.respawns = false
        npc.assignSpawnOwner(player, mapClock.cycle)
        npc.facePlayer(player)
        npc.anim(Style.Magic.spawnAnim)
        npc.spotanim(Style.Magic.spawnSpotanim)
        player.minionNpc = npc.uid.packed
        player.minionUntil = mapClock.cycle + DURATION
        player.active = true
    }

    fun dismiss(player: Player) {
        val npc = find(player)
        player.minionNpc = NONE
        player.minionTarget = NONE
        player.active = false
        if (npc != null) {
            npcRepo.del(npc, Int.MAX_VALUE)
        }
    }

    fun assist(player: Player, target: Npc) {
        if (player.active && target.visType.gameval !in IGNORED) {
            player.minionTarget = target.uid.packed
        }
    }

    /** Returns `false` once the minion is gone. */
    fun tick(player: Player): Boolean {
        val npc = find(player)
        if (npc == null || mapClock.cycle >= player.minionUntil) {
            dismiss(player)
            return false
        }
        npc.mode = NpcMode.None
        val target = target(player, npc)
        if (target == null) {
            npc.facePlayer(player)
            if (!player.followDisabled) {
                follow(player, npc)
            }
            return true
        }
        npc.faceNpc(target)
        if (mapClock.cycle >= player.nextAttack) {
            attack(player, npc, target)
        }
        return true
    }

    fun isOffering(item: ItemServerType): Boolean = item.id in offerings

    fun offered(player: Player): List<Int> =
        listOf(player.item1, player.item2, player.item3, player.item4, player.item5).filter {
            it != NONE
        }

    /** Consumes one [obj] from [slot], unless it moved or the minion cannot be given it. */
    fun offer(player: Player, slot: Int, obj: InvObj): Boolean {
        val given = offered(player)
        if (player.inv[slot] != obj || obj.id in given || given.size >= MAX_OFFERINGS) {
            return false
        }
        val item = getInvObj(obj)
        if (!isOffering(item)) {
            return false
        }
        if (player.invDel(player.inv, item.gameval, count = 1, slot = slot).failure) {
            return false
        }
        addOffering(player, item)
        return true
    }

    private fun addOffering(player: Player, item: ItemServerType) {
        when (offered(player).size) {
            0 -> player.item1 = item.id
            1 -> player.item2 = item.id
            2 -> player.item3 = item.id
            3 -> player.item4 = item.id
            4 -> player.item5 = item.id
            else -> error("The minion has already been given $MAX_OFFERINGS items.")
        }
    }

    fun maxHit(player: Player): Int = MAX_HIT + offered(player).size * MAX_HIT_PER_OFFERING

    private fun target(player: Player, npc: Npc): Npc? {
        if (player.minionTarget == NONE) {
            return null
        }
        val target =
            NpcUid(player.minionTarget).resolve(npcList)?.takeIf {
                it.isValidTarget() &&
                    it.level == player.level &&
                    it.level == npc.level &&
                    player.isWithinDistance(it, LEASH) &&
                    npc.isWithinDistance(it, LEASH)
            }
        if (target == null) {
            player.minionTarget = NONE
        }
        return target
    }

    private fun attack(player: Player, npc: Npc, target: Npc) {
        val style = weakestStyle(target)
        change(npc, style)
        if (!inReach(npc, target, style)) {
            npc.walk(target.coords)
            return
        }
        npc.abortRoute()
        player.nextAttack = mapClock.cycle + ATTACK_CYCLES
        npc.anim(style.anim)

        val area = style != Style.Melee && !player.aoeDisabled
        val targets =
            if (area && areas.inArea("area.multiway", target.coords)) {
                listOf(target) +
                    nearby.find(player, target, AREA_RADIUS).filter {
                        it != target && it.visType.gameval !in IGNORED
                    }
            } else {
                listOf(target)
            }
        val delay =
            if (style.projectile == null || style.projanim == null) {
                MELEE_DELAY
            } else {
                val spotanim = SpotanimType(style.projectile.asRSCM())
                worldRepo.projAnim(npc, target, spotanim, style.projanim).durations.serverDelay
            }
        player.withHitOrigin(MinionHit) {
            for (struck in targets) {
                struck.queueHit(player, delay, style.hit, roll(player, struck, style), npcHitModifier)
            }
        }
    }

    private fun change(npc: Npc, style: Style) {
        val type = style.npcType()
        if (npc.visType.id != type.id) {
            npc.transmog(type, Int.MAX_VALUE)
            npc.spotanim(style.changeSpotanim)
        }
    }

    private fun Style.npcType(): NpcServerType =
        checkNotNull(ServerCacheManager.getNpc(npc.asRSCM()))

    private fun inReach(npc: Npc, target: Npc, style: Style): Boolean =
        if (style == Style.Melee) {
            npc.isWithinDistance(target, 1)
        } else {
            npc.isWithinDistance(target, CAST_RANGE) &&
                rayCast.hasLineOfSight(
                    source = npc.coords,
                    destination = target.coords,
                    destWidth = target.size,
                    destLength = target.size,
                )
        }

    private fun roll(player: Player, target: Npc, style: Style): Int {
        val chance =
            AccuracyOperations.calculateHitChance(ACCURACY, defenceRoll(target, style))
        return if (AccuracyFormulae.isSuccessfulHit(chance, random)) {
            random.of(MIN_HIT..maxHit(player))
        } else {
            0
        }
    }

    fun weakestStyle(target: Npc): Style = Style.entries.minBy { defenceRoll(target, it) }

    private fun defenceRoll(target: Npc, style: Style): Int {
        val type = target.visType
        val bonus =
            when (style) {
                Style.Melee ->
                    minOf(
                        type.param(params.defence_stab),
                        type.param(params.defence_slash),
                        type.param(params.defence_crush),
                    )
                Style.Ranged ->
                    minOf(
                        type.param(params.defence_light),
                        type.param(params.defence_standard),
                        type.param(params.defence_heavy),
                    )
                Style.Magic -> type.param(params.defence_magic)
            }
        val usesMagic =
            style == Style.Magic && !type.param(params.magic_defence_uses_defence_level)
        val level = if (usesMagic) target.magicLvl else target.defenceLvl
        return (level + LEVEL_OFFSET) * (bonus + BONUS_OFFSET)
    }

    private fun follow(player: Player, npc: Npc) {
        val sameLevel = npc.level == player.level
        val distance = if (sameLevel) npc.coords.chebyshevDistance(player.coords) else Int.MAX_VALUE
        if (distance > LEASH) {
            npc.abortRoute()
            npc.teleport(collision, besideTile(player))
            return
        }
        if (distance == 1 && !player.hasMovedThisCycle) {
            return
        }
        val trail = player.previousCoords
        val destination =
            if (trail == player.coords || trail.level != player.level) besideTile(player) else trail
        if (destination != npc.coords && npc.routeDestination.lastOrNull() != destination) {
            npc.walk(destination)
        }
    }

    private fun besideTile(player: Player): CoordGrid =
        ADJACENT_OFFSETS.map { (x, z) -> player.coords.translate(x, z) }
            .firstOrNull { collision[it.x, it.z, it.level] and BLOCKED_FLAGS == 0 }
            ?: player.coords

    enum class Style(
        val hit: HitType,
        val npc: String,
        val anim: String,
        val spawnAnim: String,
        val spawnSpotanim: String,
        val changeSpotanim: String,
        val projectile: String?,
        val projanim: String?,
    ) {
        Melee(
            hit = HitType.Melee,
            npc = "npc.thrall_imp_melee_greater",
            anim = "seq.leagues_6_thrall_imp_melee_attack",
            spawnAnim = "seq.leagues_6_thrall_imp_melee_spawn",
            spawnSpotanim = "spotanim.leagues_6_thrall_imp_melee_spawn_vfx_spotanim",
            changeSpotanim = "spotanim.leagues_6_thrall_imp_melee_transition_vfx_spotanim",
            projectile = null,
            projanim = null,
        ),
        Ranged(
            hit = HitType.Ranged,
            npc = "npc.thrall_imp_ranged_greater",
            anim = "seq.leagues_6_thrall_imp_ranged_attack",
            spawnAnim = "seq.leagues_6_thrall_imp_ranged_spawn",
            spawnSpotanim = "spotanim.leagues_6_thrall_imp_ranged_spawn_vfx_spotanim",
            changeSpotanim = "spotanim.leagues_6_thrall_imp_ranged_transition_vfx_spotanim",
            projectile = "spotanim.leagues_6_thrall_imp_ranged_attack_vfx_projanim",
            projanim = "projanim.thrown",
        ),
        Magic(
            hit = HitType.Magic,
            npc = "npc.thrall_imp_magic_greater",
            anim = "seq.leagues_6_thrall_imp_magic_attack",
            spawnAnim = "seq.leagues_6_thrall_imp_magic_spawn",
            spawnSpotanim = "spotanim.leagues_6_thrall_imp_magic_spawn_vfx_spotanim",
            changeSpotanim = "spotanim.leagues_6_thrall_imp_magic_transition_vfx_spotanim",
            projectile = "spotanim.leagues_6_thrall_imp_magic_attack_vfx_projanim",
            projanim = "projanim.magic_spell",
        ),
    }

    companion object {
        const val MAX_OFFERINGS = 5
        const val MAX_HIT_PER_OFFERING = 2

        private const val NONE = 0
        private const val DURATION = 3000
        private const val CYCLES_PER_MINUTE = 100
        private const val ATTACK_CYCLES = 3
        private const val ACCURACY = 45_000
        private const val MIN_HIT = 3
        private const val MAX_HIT = 10
        private const val MELEE_DELAY = 1
        private const val CAST_RANGE = 10
        private const val AREA_RADIUS = 1
        private const val LEASH = 12
        private const val LEVEL_OFFSET = 9
        private const val BONUS_OFFSET = 64
        private const val BLOCKED_FLAGS =
            CollisionFlag.BLOCK_WALK or CollisionFlag.BLOCK_PLAYERS or CollisionFlag.LOC

        private val IGNORED = setOf("npc.yama", "npc.gemstone_crab")
        private val ADJACENT_OFFSETS =
            listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, 1 to -1, -1 to 1, 1 to 1)
    }
}

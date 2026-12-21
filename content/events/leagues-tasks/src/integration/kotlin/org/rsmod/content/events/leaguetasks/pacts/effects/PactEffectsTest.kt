package org.rsmod.content.events.leaguetasks.pacts.effects

import com.google.inject.AbstractModule
import com.google.inject.Scopes
import com.google.inject.multibindings.Multibinder
import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.types.ItemServerType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.combat.weapon.scripts.WeaponAttackStylesScript
import org.rsmod.api.combat.weapon.scripts.WeaponAttackTypesScript
import org.rsmod.api.combat.weapon.styles.AttackStyles
import org.rsmod.api.combat.weapon.types.AttackTypes
import org.rsmod.api.death.NpcAttackValidateHook
import org.rsmod.api.death.PvPPlayerHitHook
import org.rsmod.api.player.events.AttackKind
import org.rsmod.api.player.events.AttackRoll
import org.rsmod.api.player.events.PlayerAttackEvents
import org.rsmod.api.player.events.ResourceKind
import org.rsmod.api.player.events.ResourceSpend
import org.rsmod.api.player.righthand
import org.rsmod.api.player.stat.defenceLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.events.leaguetasks.relics.effects.RelicTestSupport
import org.rsmod.game.entity.Npc
import org.rsmod.game.hit.HitType
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class PactEffectsTest {
    @Test
    fun GameTestState.`accuracy and speed pacts change the attack`() =
        runInjectedGameTest(RelicTestSupport::class, null, PactAttackScript::class) { deps ->
            deps.join(player)
            val npc = goblin()
            player.setVarBit("varbit.talent_all_style_accuracy", 75)
            player.setVarBit("varbit.talent_percentage_melee_damage", 3)
            player.setVarBit("varbit.talent_crossbow_slow_big_hits", 1)
            player.setVarBit("varbit.talent_magic_attack_speed_traditional", 2)
            player.righthand = InvObj(CROSSBOW)

            val shot = prepare(npc, AttackKind.Ranged, item(CROSSBOW), cycles = 5)
            assertEquals(2.05, shot.accuracyMultiplier, 0.001)
            assertEquals(7, shot.cycles)

            assertEquals(3, prepare(npc, AttackKind.Spell, null, cycles = 5).cycles)
            assertEquals(2, prepare(npc, AttackKind.Spell, null, cycles = 3).cycles)

            assertEquals(170, roll(npc, HitType.Ranged, maxHit = 100).maxHit)
            assertEquals(103, roll(npc, HitType.Melee, maxHit = 100).maxHit)
        }

    @Test
    fun GameTestState.`regenerated runes heal up to the overheal cap and raise Defence`() =
        runInjectedGameTest(RelicTestSupport::class, null, PactRegenerateScript::class) { deps ->
            deps.join(player)
            val npc = goblin()
            player.setBaseLevel("stat.hitpoints", 50)
            player.setCurrentLevel("stat.hitpoints", 50)
            player.setBaseLevel("stat.defence", 50)
            player.setCurrentLevel("stat.defence", 50)
            player.setVarBit("varbit.talent_waterrune_regen_healing", 1)
            player.setVarBit("varbit.talent_earthrune_regen_defence_boost", 1)
            val runes = listOf(saved("obj.waterrune", 7), saved("obj.earthrune", 7))

            result(npc, AttackKind.Spell, null, runes)
            assertEquals(50, player.hitpoints)
            assertEquals(57, player.defenceLvl)

            player.setVarBit("varbit.talent_overhealing_via_talents", 20)
            result(npc, AttackKind.Spell, null, runes)
            result(npc, AttackKind.Spell, null, runes)
            assertEquals(60, player.hitpoints)
            assertEquals(60, player.defenceLvl)

            player.setCurrentLevel("stat.defence", 50)
            result(npc, AttackKind.Spell, null, runes)
            assertEquals(57, player.defenceLvl)
        }

    @Test
    fun GameTestState.`blindbag leaves worn and carried weapons where they were`() =
        runInjectedGameTest(
            RelicTestSupport::class,
            ExtraHitBindings,
            WeaponAttackStylesScript::class,
            WeaponAttackTypesScript::class,
            PactExtraHitScript::class,
        ) { deps ->
            deps.join(player)
            val npc = goblin()
            player.setVarBit("varbit.talent_free_random_weapon_attack_chance", 100)
            player.righthand = InvObj(GODSWORD)
            player.inv[3] = InvObj(MAUL)
            player.inv[4] = InvObj(CROSSBOW)

            result(npc, AttackKind.Melee, item(GODSWORD), emptyList())

            assertEquals(GODSWORD.asRSCM(), player.righthand?.id)
            assertEquals(MAUL.asRSCM(), player.inv[3]?.id)
            assertEquals(CROSSBOW.asRSCM(), player.inv[4]?.id)
            assertEquals(2, player.inv.occupiedSpace())
        }

    private fun GameTestScope.goblin(): Npc {
        val type = checkNotNull(ServerCacheManager.getNpc("npc.goblin_unarmed_melee_1".asRSCM()))
        return spawnNpc(player.coords.translateX(1), type)
    }

    private fun item(symbol: String): ItemServerType =
        checkNotNull(ServerCacheManager.getItem(symbol.asRSCM()))

    private fun saved(rune: String, count: Int): ResourceSpend =
        ResourceSpend(ResourceKind.Rune, item(rune), count, saved = true)

    private fun GameTestScope.prepare(
        npc: Npc,
        kind: AttackKind,
        weapon: ItemServerType?,
        cycles: Int,
    ): PlayerAttackEvents.AttackPrepare {
        val event =
            PlayerAttackEvents.AttackPrepare(
                player = player,
                target = npc,
                kind = kind,
                weapon = weapon,
                spell = null,
                special = false,
                cycles = cycles,
            )
        eventBus.publish(event)
        return event
    }

    private fun GameTestScope.roll(
        npc: Npc,
        type: HitType,
        maxHit: Int,
    ): PlayerAttackEvents.DamageRoll {
        val event =
            PlayerAttackEvents.DamageRoll(player, npc, type, minHit = 1, maxHit, missed = false)
        eventBus.publish(event)
        return event
    }

    private fun GameTestScope.result(
        npc: Npc,
        kind: AttackKind,
        weapon: ItemServerType?,
        resources: List<ResourceSpend>,
    ) {
        eventBus.publish(
            PlayerAttackEvents.AttackResult(
                player = player,
                target = npc,
                kind = kind,
                weapon = weapon,
                spell = null,
                special = false,
                cycles = 5,
                rolls = listOf(AttackRoll(npc, HitType.Melee, success = true, 10, 5)),
                resources = resources,
                hits = emptyList(),
                projectile = null,
            )
        )
    }

    private object ExtraHitBindings : AbstractModule() {
        override fun configure() {
            bind(AttackStyles::class.java).`in`(Scopes.SINGLETON)
            bind(AttackTypes::class.java).`in`(Scopes.SINGLETON)
            Multibinder.newSetBinder(binder(), NpcAttackValidateHook::class.java)
            Multibinder.newSetBinder(binder(), PvPPlayerHitHook::class.java)
        }
    }

    private companion object {
        const val CROSSBOW = "obj.xbows_crossbow_runite"
        const val GODSWORD = "obj.bgs"
        const val MAUL = "obj.granite_maul"
    }
}

package org.rsmod.content.skills.magic.spell.attacks.standard

import com.google.inject.AbstractModule
import com.google.inject.Scopes
import com.google.inject.multibindings.Multibinder
import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.util.Wearpos
import jakarta.inject.Inject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.combat.commons.CombatAttack
import org.rsmod.api.combat.manager.CombatManagerModule
import org.rsmod.api.death.PvPPlayerHitHook
import org.rsmod.api.player.events.skilling.SkillingActionCompleteEvent
import org.rsmod.api.player.events.skilling.SkillingActionContext
import org.rsmod.api.spells.MagicSpellModule
import org.rsmod.api.spells.MagicSpellRegistry
import org.rsmod.api.spells.attack.SpellAttackManager
import org.rsmod.api.spells.attack.SpellAttackRegistry
import org.rsmod.api.spells.attack.SpellAttackRepository
import org.rsmod.api.spells.attack.SpellCastHook
import org.rsmod.api.spells.attack.attack
import org.rsmod.api.spells.runes.combo.ComboRuneRepository
import org.rsmod.api.spells.runes.combo.ComboRuneScript
import org.rsmod.api.spells.runes.compact.CompactRuneRepository
import org.rsmod.api.spells.runes.compact.CompactRuneScript
import org.rsmod.api.spells.runes.staves.StaffSubstituteRepository
import org.rsmod.api.spells.runes.staves.StaffSubstituteScript
import org.rsmod.api.spells.runes.subs.RuneSubstituteRepository
import org.rsmod.api.spells.runes.subs.RuneSubstituteScript
import org.rsmod.api.spells.runes.unlimited.UnlimitedRuneRepository
import org.rsmod.api.spells.runes.unlimited.UnlimitedRuneScript
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.inv.InvObj

@Execution(ExecutionMode.SAME_THREAD)
class GodSpellsTest {
    @Test
    fun GameTestState.`each god spell takes its runes once and needs its staff`() =
        runInjectedGameTest(
            CastDependencies::class,
            TestModule(),
            ComboRuneScript::class,
            CompactRuneScript::class,
            UnlimitedRuneScript::class,
            RuneSubstituteScript::class,
            StaffSubstituteScript::class,
        ) { deps ->
            val cast = mutableListOf<String>()
            eventBus.subscribeUnbound(SkillingActionCompleteEvent::class.java) {
                (context as? SkillingActionContext.SpellCast)?.let { cast += it.spell.internalName }
            }
            player.setBaseLevel("stat.magic", 99)
            player.setCurrentLevel("stat.magic", 99)
            val registry = SpellAttackRegistry()
            with(GodSpells()) { SpellAttackRepository(registry).register(deps.manager) }
            val coords = player.coords.translate(1, 0)
            allocZoneCollision(coords)
            val man = checkNotNull(ServerCacheManager.getNpc("npc.man".asRSCM(RSCMType.NPC)))
            val target = spawnNpc(coords, man)

            for ((name, staves, runes) in SPELLS) {
                val attack = checkNotNull(registry[name])
                val spell = checkNotNull(deps.spells.getObjSpell(item(name)))
                for (staff in listOf(null) + staves) {
                    player.clearInv()
                    runes.forEachIndexed { slot, (rune, count) ->
                        player.inv[slot] = InvObj(rune, count)
                    }
                    player.worn[Wearpos.RightHand.slot] = staff?.let { InvObj(it) }
                    cast.clear()
                    player.withProtectedAccess {
                        attack.attack(
                            this,
                            target,
                            CombatAttack.Spell(weapon = null, spell, defensive = false),
                        )
                    }
                    if (staff == null) {
                        assertEquals(emptyList<String>(), cast)
                        assertEquals(runes.size, player.inv.filterNotNull().size)
                    } else {
                        assertEquals(listOf(name), cast)
                        assertEquals(0, player.inv.filterNotNull().size)
                        assertEquals(1, player.worn.count(staff))
                    }
                }
            }
        }

    private class CastDependencies @Inject constructor(
        val spells: MagicSpellRegistry,
        val manager: SpellAttackManager,
        val compact: CompactRuneRepository,
    )

    private class TestModule : AbstractModule() {
        override fun configure() {
            install(MagicSpellModule())
            install(CombatManagerModule())
            bind(ComboRuneRepository::class.java).`in`(Scopes.SINGLETON)
            bind(StaffSubstituteRepository::class.java).`in`(Scopes.SINGLETON)
            bind(CompactRuneRepository::class.java).`in`(Scopes.SINGLETON)
            bind(UnlimitedRuneRepository::class.java).`in`(Scopes.SINGLETON)
            bind(RuneSubstituteRepository::class.java).`in`(Scopes.SINGLETON)
            Multibinder.newSetBinder(binder(), SpellCastHook::class.java)
            Multibinder.newSetBinder(binder(), PvPPlayerHitHook::class.java)
        }
    }

    private companion object {
        val SPELLS =
            listOf(
                Triple(
                    "obj.60_claws_of_guthix",
                    listOf("obj.guthix_staff", "obj.staff_of_balance"),
                    listOf("obj.firerune" to 1, "obj.bloodrune" to 2, "obj.airrune" to 4),
                ),
                Triple(
                    "obj.60_flames_of_zamorak",
                    listOf("obj.zamorak_staff", "obj.sotd"),
                    listOf("obj.firerune" to 4, "obj.bloodrune" to 2, "obj.airrune" to 1),
                ),
                Triple(
                    "obj.60_saradomin_strike",
                    listOf("obj.saradomin_staff", "obj.staff_of_light"),
                    listOf("obj.firerune" to 2, "obj.bloodrune" to 2, "obj.airrune" to 4),
                ),
            )

        fun item(symbol: String) =
            checkNotNull(ServerCacheManager.getItem(symbol.asRSCM(RSCMType.OBJ)))
    }
}

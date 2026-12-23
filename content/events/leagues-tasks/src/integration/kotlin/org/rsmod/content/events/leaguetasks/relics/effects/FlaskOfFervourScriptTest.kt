package org.rsmod.content.events.leaguetasks.relics.effects

import com.google.inject.AbstractModule
import com.google.inject.multibindings.Multibinder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.rsmod.api.death.NpcAttackValidateHook
import org.rsmod.api.hit.plugin.PlayerHitScript
import org.rsmod.api.player.hit.modifier.NoopPlayerHitModifier
import org.rsmod.api.player.hit.queueHit
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.game.hit.HitType

@Execution(ExecutionMode.SAME_THREAD)
class FlaskOfFervourScriptTest {
    @Test
    fun GameTestState.`a hit rolled before the flask still lands as a zero`() =
        runInjectedGameTest(
            RelicTestSupport::class,
            AttackHooks,
            FlaskOfFervourScript::class,
            PlayerHitScript::class,
        ) { deps ->
            deps.join(player)
            player.setBaseLevel("stat.hitpoints", 99)
            player.setCurrentLevel("stat.hitpoints", 50)
            VarPlayerIntMapSetter.set(player, "varp.map_clock", 100)
            VarPlayerIntMapSetter.set(player, "varp.league_flask_active_until", 99)
            player.queueHit(1, HitType.Typeless, 10, NoopPlayerHitModifier)
            advance(ticks = 1)
            assertEquals(40, player.hitpoints)

            player.queueHit(2, HitType.Typeless, 10, NoopPlayerHitModifier)
            VarPlayerIntMapSetter.set(player, "varp.league_flask_active_until", 1000)
            advance(ticks = 2)
            assertEquals(40, player.hitpoints)
        }

    private object AttackHooks : AbstractModule() {
        override fun configure() {
            Multibinder.newSetBinder(binder(), NpcAttackValidateHook::class.java)
        }
    }
}

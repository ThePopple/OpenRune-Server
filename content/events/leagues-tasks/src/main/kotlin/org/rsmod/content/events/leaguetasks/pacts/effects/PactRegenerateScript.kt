package org.rsmod.content.events.leaguetasks.pacts.effects

import dev.openrune.types.ItemServerType
import jakarta.inject.Inject
import kotlin.math.max
import kotlin.math.min
import org.rsmod.api.player.bonus.WornBonuses
import org.rsmod.api.player.events.AttackKind
import org.rsmod.api.player.events.PlayerAttackEvents.AttackResult
import org.rsmod.api.player.events.ResourceKind
import org.rsmod.api.player.stat.stat
import org.rsmod.api.player.stat.statAdd
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.player.stat.statSub
import org.rsmod.api.player.vars.intVarBit
import org.rsmod.api.random.GameRandom
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onPlayerAttackResult
import org.rsmod.api.script.onPlayerLogin
import org.rsmod.api.script.onPlayerSoftTimer
import org.rsmod.content.events.leaguetasks.pacts.LeaguePactsSpentEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/** Demonic Pacts that react to Regenerating runes and charges, and the passive prayer restore. */
class PactRegenerateScript
@Inject
constructor(private val random: GameRandom, private val bonuses: WornBonuses) : PluginScript() {
    override val worldTypes = WorldType.entries.filter { it.isLeague }

    private var Player.magicLevels by intVarBit("varbit.league_pact_magic_levels")
    private var Player.defenceLevels by intVarBit("varbit.league_pact_defence_levels")
    private var Player.nextSpellDamage by intVarBit("varbit.league_pact_next_spell_damage")

    override fun ScriptContext.startup() {
        onPlayerAttackResult {
            when (kind) {
                AttackKind.Spell -> regeneratedRunes()
                AttackKind.Staff -> regeneratedCharges()
                else -> Unit
            }
        }

        onPlayerSoftTimer(MAGIC_TIMER) {
            player.expire(MAGIC, player.magicLevels)
            player.magicLevels = 0
            player.clearSoftTimer(MAGIC_TIMER)
        }
        onPlayerSoftTimer(DEFENCE_TIMER) {
            player.expire(DEFENCE, player.defenceLevels)
            player.defenceLevels = 0
            player.clearSoftTimer(DEFENCE_TIMER)
        }

        onPlayerLogin { player.startPrayerRestore() }
        onEvent<LeaguePactsSpentEvent> { player.startPrayerRestore() }
        onPlayerSoftTimer(PRAYER_TIMER) {
            if (PROTECTION_PRAYERS.none { player.vars[it] > 0 }) {
                player.pactRestorePrayer(1)
            }
            player.startPrayerRestore()
        }
    }

    private fun AttackResult.regeneratedRunes() {
        val saved = resources.filter { it.saved && it.kind == ResourceKind.Rune }
        if (saved.isEmpty()) {
            return
        }
        for (rune in saved) {
            val item = rune.item ?: continue
            for (element in PactElement.entries) {
                if (item.gives(element)) {
                    player.regenerated(element, rune.count)
                }
            }
        }
        player.boostMagic()
    }

    private fun AttackResult.regeneratedCharges() {
        if (resources.none { it.saved && it.kind == ResourceKind.Charge }) {
            return
        }
        val elements = PactElement.entries.filter { player.vars[STAFF_RUNES.getValue(it)] > 0 }
        for (element in elements) {
            player.regenerated(element, 1)
        }
        if (elements.isNotEmpty()) {
            player.boostMagic()
        }
    }

    private fun Player.regenerated(element: PactElement, count: Int) {
        when (element) {
            PactElement.Air -> {
                val chance = vars["varbit.talent_airrune_regen_prayer_restore"]
                pactRestorePrayer((0 until count).count { random.of(maxExclusive = 100) < chance })
            }
            PactElement.Water -> pactHeal(count * vars["varbit.talent_waterrune_regen_healing"])
            PactElement.Earth ->
                boostDefence(count * vars["varbit.talent_earthrune_regen_defence_boost"])
            PactElement.Fire -> {
                val bonus = count * vars["varbit.talent_firerune_regen_damage_boost"]
                nextSpellDamage = min(MAX_NEXT_SPELL_DAMAGE, nextSpellDamage + bonus)
            }
        }
    }

    private fun Player.boostMagic() {
        val cap = vars["varbit.talent_regen_magic_level_boost"]
        if (cap == 0) {
            return
        }
        magicLevels = remaining(MAGIC, magicLevels)
        if (magicLevels < cap) {
            magicLevels++
            statAdd(MAGIC, 1, percent = 0)
        }
        softTimer(MAGIC_TIMER, BOOST_CYCLES)
    }

    private fun Player.boostDefence(amount: Int) {
        if (amount == 0) {
            return
        }
        defenceLevels = remaining(DEFENCE, defenceLevels)
        val gained = min(amount, statBase(DEFENCE) / DEFENCE_CAP_DIVISOR - defenceLevels)
        if (gained > 0) {
            defenceLevels += gained
            statAdd(DEFENCE, gained, percent = 0)
        }
        softTimer(DEFENCE_TIMER, BOOST_CYCLES)
    }

    /** Natural decay or a drain may have taken some of the boost since it was given. */
    private fun Player.remaining(stat: String, levels: Int): Int =
        min(levels, max(0, stat(stat) - statBase(stat)))

    private fun Player.expire(stat: String, levels: Int) {
        val lost = remaining(stat, levels)
        if (lost > 0) {
            statSub(stat, lost, percent = 0)
        }
    }

    private fun Player.startPrayerRestore() {
        clearSoftTimer(PRAYER_TIMER)
        if (vars["varbit.talent_prayer_restore_no_overhead"] > 0) {
            val faster = max(0, bonuses.prayerBonus(this)) / PRAYER_BONUS_PER_CYCLE
            softTimer(PRAYER_TIMER, max(1, PRAYER_CYCLES - faster))
        }
    }

    private fun ItemServerType.gives(element: PactElement): Boolean =
        gameval in RUNES.getValue(element)

    private companion object {
        const val MAGIC = "stat.magic"
        const val DEFENCE = "stat.defence"
        const val MAGIC_TIMER = "timer.league_pact_magic_boost"
        const val DEFENCE_TIMER = "timer.league_pact_defence_boost"
        const val PRAYER_TIMER = "timer.league_pact_prayer_restore"
        const val BOOST_CYCLES = 30
        const val DEFENCE_CAP_DIVISOR = 5
        const val PRAYER_CYCLES = 15
        const val PRAYER_BONUS_PER_CYCLE = 7
        const val MAX_NEXT_SPELL_DAMAGE = 127

        val PROTECTION_PRAYERS =
            listOf(
                "varbit.prayer_protectfrommagic",
                "varbit.prayer_protectfrommissiles",
                "varbit.prayer_protectfrommelee",
            )

        val STAFF_RUNES =
            mapOf(
                PactElement.Air to "varbit.talent_regen_stave_charges_air",
                PactElement.Water to "varbit.talent_regen_stave_charges_water",
                PactElement.Earth to "varbit.talent_regen_stave_charges_earth",
                PactElement.Fire to "varbit.talent_regen_stave_charges_fire",
            )

        val RUNES =
            mapOf(
                PactElement.Air to
                    setOf("obj.airrune", "obj.mistrune", "obj.dustrune", "obj.smokerune"),
                PactElement.Water to
                    setOf("obj.waterrune", "obj.mistrune", "obj.mudrune", "obj.steamrune"),
                PactElement.Earth to
                    setOf("obj.earthrune", "obj.dustrune", "obj.mudrune", "obj.lavarune"),
                PactElement.Fire to
                    setOf(
                        "obj.firerune",
                        "obj.smokerune",
                        "obj.steamrune",
                        "obj.lavarune",
                        "obj.sunfirerune",
                    ),
            )
    }
}

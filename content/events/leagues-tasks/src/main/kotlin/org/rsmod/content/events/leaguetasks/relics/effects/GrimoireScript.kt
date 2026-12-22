package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.ParamReferences.param
import dev.openrune.definition.type.VarBitType
import jakarta.inject.Inject
import org.rsmod.api.combat.commons.magic.Spellbook
import org.rsmod.api.enums.PrayerEnums.prayer_oc
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.player.vars.enumVarBit
import org.rsmod.api.script.onEvent
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpHeld4
import org.rsmod.api.script.onOpHeld5
import org.rsmod.api.script.onOpWorn2
import org.rsmod.api.script.onOpWorn3
import org.rsmod.api.script.onOpWorn4
import org.rsmod.api.spells.autocast.MagicSpellbookManager
import org.rsmod.content.events.leaguetasks.relics.LeagueRelicUnlockedEvent
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.content.skills.magic.spell.teleports.SpellQuestCheckEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

// TODO: Book of the Dead behaviour, see docs/leagues/demonic-pacts/league-relics.md
class GrimoireScript
@Inject
constructor(private val relics: LeagueRelics, private val spellbooks: MagicSpellbookManager) :
    PluginScript() {
    private var Player.previousSpellbook by
        enumVarBit<Spellbook>("varbit.league_3_magic_book_previous_spellbook")

    override val worldTypes = WorldType.entries.filter { it.isLeague }

    override fun ScriptContext.startup() {
        onEvent<LeagueRelicUnlockedEvent> {
            if (relic.name == RELIC) {
                player.grantRelicItem(GRIMOIRE)
                player.unlockPrayers()
            }
        }
        onEvent<SpellQuestCheckEvent> {
            if (relics.has(player, RELIC)) {
                waived = true
            }
        }
        onOpHeld1(GRIMOIRE) { chooseSpellbook() }
        onOpHeld3(GRIMOIRE) { swap(player.previousSpellbook) }
        onOpHeld4(GRIMOIRE) { checkPrevious() }
        onOpHeld5(GRIMOIRE) { destroyRelicItem(it) }
        onOpWorn2(GRIMOIRE) { chooseSpellbook() }
        onOpWorn3(GRIMOIRE) { swap(player.previousSpellbook) }
        onOpWorn4(GRIMOIRE) { checkPrevious() }
    }

    private suspend fun ProtectedAccess.chooseSpellbook() {
        startDialogue {
            val spellbook =
                choice4(
                    "Standard",
                    Spellbook.Standard,
                    "Ancient",
                    Spellbook.Ancients,
                    "Lunar",
                    Spellbook.Lunars,
                    "Arceuus",
                    Spellbook.Arceuus,
                    title = "Choose a spellbook",
                )
            swap(spellbook)
        }
    }

    private fun ProtectedAccess.swap(spellbook: Spellbook) {
        if (!relics.has(player, RELIC)) {
            mes("You need the $RELIC relic to use this.")
            return
        }
        when (val change = spellbooks.setSpellbook(player, spellbook)) {
            is MagicSpellbookManager.ChangeResult.Changed -> {
                player.previousSpellbook = change.previous
                mes("You are now using the ${spellbook.label()} spellbook.")
            }
            is MagicSpellbookManager.ChangeResult.Unchanged ->
                mes("You are already using the ${spellbook.label()} spellbook.")
        }
    }

    private fun ProtectedAccess.checkPrevious() {
        mes("Your previous spellbook is the ${player.previousSpellbook.label()} spellbook.")
    }

    /** Sets what each locked prayer reads, as its scroll or quest would. */
    private fun Player.unlockPrayers() {
        for (prayer in prayer_oc.filterValuesNotNull().values) {
            val varbit = prayer.paramOrNull(UNLOCK_VARBIT) ?: continue
            val state = prayer.param(UNLOCK_STATE)
            if (vars[varbit] < state) {
                VarPlayerIntMapSetter.set(this, varbit, state)
            }
        }
    }

    private fun Spellbook.label(): String =
        when (this) {
            Spellbook.Standard -> "Standard"
            Spellbook.Ancients -> "Ancient"
            Spellbook.Lunars -> "Lunar"
            Spellbook.Arceuus -> "Arceuus"
        }

    private companion object {
        const val RELIC = "Grimoire"
        const val GRIMOIRE = "obj.league_3_magic_book"
        val UNLOCK_VARBIT = param<VarBitType>("prayer_unlock_varbit")
        val UNLOCK_STATE = param<Int>("prayer_unlock_state")
    }
}

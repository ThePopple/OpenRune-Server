package org.rsmod.content.events.leaguetasks.relics.effects

import dev.openrune.types.ItemServerType
import dev.openrune.types.enums.enum
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.rsmod.content.events.leaguetasks.regions.LeagueRegions
import org.rsmod.content.events.leaguetasks.relics.LeagueRelics
import org.rsmod.game.entity.Player

/** The items the Leagues Tutor replaces for free. */
@Singleton
class LostRelicItems
@Inject
constructor(private val relics: LeagueRelics, private val regions: LeagueRegions) {
    private val relicByItem: Map<String, String> =
        enum<ItemServerType, String>("league_tutor_items")
            .filterValuesNotNull()
            .backing
            .mapKeys { it.key.gameval }

    fun missing(player: Player): List<String> =
        entitled(player).filterNot { item ->
            player.ownsItem(item) || OTHER_FORMS[item]?.let(player::ownsItem) == true
        }

    /** Returns the items there was no room for. */
    fun collect(player: Player): List<String> =
        missing(player).filterNot { player.grantRelicItem(it) }

    private fun entitled(player: Player): List<String> = buildList {
        addAll(ALWAYS)
        addAll(relicByItem.filterValues { relics.has(player, it) }.keys)
        val fremennik = regions.selectable.firstOrNull { it.name == FREMENNIK }
        if (fremennik != null && regions.isUnlocked(player, fremennik.regionId)) {
            add("obj.ice_gloves")
        }
    }

    private companion object {
        const val FREMENNIK = "Fremennik Province"

        val ALWAYS =
            listOf(
                "obj.dramen_staff",
                "obj.spade",
                "obj.ii_impling_jar",
                "obj.beginner_device",
                "obj.master_device",
            )

        val OTHER_FORMS = mapOf("obj.barbarian_knapsack" to "obj.barbarian_knapsack_closed")
    }
}

package org.rsmod.content.events.leaguetasks

import dev.openrune.definition.type.widget.IfEvent
import org.rsmod.api.player.ui.ifOpenMainModal
import org.rsmod.api.player.ui.ifSetEvents
import org.rsmod.events.EventBus
import org.rsmod.game.entity.Player

internal fun Player.openLeagueRelics(eventBus: EventBus) {
    ifOpenMainModal("interface.league_relics", eventBus, colour = -1, transparency = -3)
    ifSetEvents("component.league_relics:clickzones", 0..23, IfEvent.Op1)
    ifSetEvents("component.league_relics:league_menu_frame", 10..20, IfEvent.Op1)
    ifSetEvents("component.league_relics:toggles", -1..-1, IfEvent.ScriptTrigger)
}

internal fun Player.openLeagueAreas(eventBus: EventBus) {
    ifOpenMainModal("interface.trailblazer_areas", eventBus, colour = -1, transparency = -3)
    ifSetEvents("component.trailblazer_areas:league_menu_frame", 10..18, IfEvent.Op1)
}

package org.rsmod.api.player.events

import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent

public class PlayerMinigameEvents {
    /** Published before reward points are added; handlers may change [points]. */
    public class PointsEarned(override val player: Player, public var points: Int) :
        UnboundEvent, PlayerEvent
}

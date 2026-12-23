package org.rsmod.api.player.events

import org.rsmod.events.EventBus
import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent
import org.rsmod.map.CoordGrid

/**
 * Published for every tile a player is about to walk or run onto, and once for a whole
 * `forcedWalk`. A non-null [refusal] stops the player on [from], drops the rest of their route and
 * is shown to them. Only built when something listens, but then once per step: handlers must be
 * cheap and only set [refusal].
 */
public class PlayerStepValidateEvent(
    override val player: Player,
    public val from: CoordGrid,
    public val dest: CoordGrid,
    public var refusal: String? = null,
) : UnboundEvent, PlayerEvent

public fun EventBus.stepRefusal(player: Player, from: CoordGrid, dest: CoordGrid): String? {
    if (unbound[PlayerStepValidateEvent::class.java] == null) {
        return null
    }
    val event = PlayerStepValidateEvent(player, from, dest)
    publish(event)
    return event.refusal
}

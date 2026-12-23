package org.rsmod.api.player.events

import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent

/**
 * The player arrived somewhere through a shortcut, vehicle or teleport item; published after they
 * land.
 *
 * @param origin the dbrow id of the stop they left, for networks that have one.
 * @param destination the dbrow id of the stop they arrived at.
 * @param loc the loc they used, for shortcuts and entrances.
 */
public data class PlayerTravelEvent(
    override val player: Player,
    public val origin: Int? = null,
    public val destination: Int? = null,
    public val loc: Int? = null,
) : UnboundEvent, PlayerEvent

package org.rsmod.api.player.events

import dev.openrune.types.ItemServerType
import org.rsmod.api.player.events.skilling.SkillingProductStore
import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent

/** An obj about to be picked up. With a [store] that fits all of it, it goes there instead. */
public class PlayerObjTakePrepareEvent(
    override val player: Player,
    public val item: ItemServerType,
    public val count: Int,
    public var store: SkillingProductStore? = null,
) : UnboundEvent, PlayerEvent

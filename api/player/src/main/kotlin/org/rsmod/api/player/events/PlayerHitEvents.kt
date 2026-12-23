package org.rsmod.api.player.events

import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent
import org.rsmod.game.hit.Hit
import org.rsmod.game.hit.HitBuilder

public class PlayerHitEvents {
    public data class Modify(override val player: Player, public val hit: HitBuilder) :
        UnboundEvent, PlayerEvent

    /**
     * A queued hit is about to land. Setting [blocked] turns it into a 0, including for hits that
     * were rolled before whatever is blocking them began.
     */
    public class Land(
        override val player: Player,
        public val hit: Hit,
        public var blocked: Boolean = false,
    ) : UnboundEvent, PlayerEvent

    public data class Impact(override val player: Player, public val hit: Hit) :
        UnboundEvent, PlayerEvent
}

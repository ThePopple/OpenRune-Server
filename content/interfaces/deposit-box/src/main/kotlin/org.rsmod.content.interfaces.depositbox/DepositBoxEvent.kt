package org.rsmod.content.interfaces.depositbox

import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player

/** At least one item went into the bank through a deposit box. */
data class DepositBoxEvent(val player: Player) : UnboundEvent

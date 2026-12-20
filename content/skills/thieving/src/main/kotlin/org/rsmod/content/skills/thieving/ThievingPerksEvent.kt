package org.rsmod.content.skills.thieving

import org.rsmod.api.table.thieving.ThievingStallRow
import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player

/**
 * Published as a theft begins, before its loot is rolled. [stall] is null for a pickpocket.
 * [lootMultiplier] gives one coin pouch and the rest of its share as coins, and leaves clues alone.
 * [repeats] goes on stealing without another click.
 */
class ThievingPerksEvent(
    val player: Player,
    val stall: ThievingStallRow?,
    var lootMultiplier: Int = 1,
    var noted: Boolean = false,
    var repeats: Boolean = false,
    var pouchLimitMultiplier: Int = 1,
) : UnboundEvent

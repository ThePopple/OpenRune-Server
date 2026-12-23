package org.rsmod.content.skills.magic.spell.teleports

import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player

/** Published when a teleport spell's quest is not done; handlers can set [waived] to allow it. */
class SpellQuestCheckEvent(val player: Player, var waived: Boolean = false) : UnboundEvent

package org.rsmod.api.player.events.skilling

import dev.openrune.types.ItemServerType
import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent

/**
 * Published before an alchemy spell checks the item or spends runes. A subscriber can change [coins],
 * or set [cancelled] to replace the cast with its own effect: nothing is consumed and no message is
 * sent, so the subscriber owns the outcome.
 *
 * Setting [transmutation] instead keeps the spell's rune cost and cast delay but swaps the coins for
 * that effect, and drops the spell's level requirement.
 */
public class AlchemyPrepareEvent(
    override val player: Player,
    public val item: ItemServerType,
    public val slot: Int,
    public val high: Boolean,
    public var coins: Int,
    public var cancelled: Boolean = false,
    public var transmutation: AlchemyTransmutation? = null,
) : UnboundEvent, PlayerEvent

public interface AlchemyTransmutation {
    public val anim: String
    public val spotanim: String
    public val experiencePerItem: Double

    /** Whether the spell casts itself again while the same obj stays in the slot. */
    public val repeats: Boolean

    /** @return why the cast cannot go ahead, asked before any rune is spent. */
    public fun refusal(): String?

    /** Swaps the items in one transaction. @return how many were transmuted, 0 for none. */
    public fun transmute(): Int
}

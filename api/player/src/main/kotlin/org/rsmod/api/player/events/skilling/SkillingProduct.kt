package org.rsmod.api.player.events.skilling

import org.rsmod.game.entity.Player
import org.rsmod.game.inv.Inventory

public class SkillingProduct(
    public val player: Player,
    public val skill: String,
    public var item: String,
    public var count: Int = 1,
    public var experience: Double = 0.0,
    public var grantsExperience: Boolean = true,
    public val source: SkillingProductSource,
    public val isBonus: Boolean = false,
    public var cancelled: Boolean = false,
    public var depletes: Boolean = true,
    public var inputs: List<SkillingInput> = emptyList(),
    public var byproducts: List<SkillingByproduct> = emptyList(),
    /** Where the item and byproducts go instead of the inventory, such as the bank. */
    public var destination: Inventory? = null,
    /**
     * Stores the item somewhere an [Inventory] alone cannot describe, such as the bank with its tabs.
     * Used only when the product has no byproducts and [SkillingProductStore.fits] says so; the item
     * otherwise goes where it would without one.
     */
    public var store: SkillingProductStore? = null,
)

public interface SkillingProductStore {
    public fun fits(item: String, count: Int): Boolean

    /** Called only after [fits] returned true for the same [item] and [count]. */
    public fun store(item: String, count: Int)
}

public data class SkillingInput(public val item: String, public val count: Int = 1)

public data class SkillingByproduct(public val item: String, public val count: Int = 1)

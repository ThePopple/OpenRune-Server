package org.rsmod.content.skills.farming

import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player

data class FarmingPlantEvent(val player: Player, val patch: PatchDef, val crop: Crop) : UnboundEvent

data class FarmingCheckHealthEvent(val player: Player, val patch: PatchDef, val crop: Crop) :
    UnboundEvent

/**
 * One committed harvest action. [final] marks harvest exhaustion, which leaves empty soil.
 */
data class FarmingHarvestEvent(
    val player: Player,
    val patch: PatchDef,
    val crop: Crop,
    val obj: String,
    val count: Int,
    val final: Boolean,
    /** The harvest's experience before yield perks and multipliers. */
    val baseXp: Double = 0.0,
) : UnboundEvent

/**
 * Published whenever a perk could change a farming rule, so handlers must only set fields.
 * [yield] multiplies a harvest's produce and its experience, and [immortal] stops and cures disease.
 */
class FarmingPerksEvent(
    val player: Player,
    var requiresLevel: Boolean = true,
    var yield: Int = 1,
    var noted: Boolean = false,
    var immortal: Boolean = false,
    var seedSavePercent: Int = 0,
) : UnboundEvent

data class FarmingClearEvent(val player: Player, val patch: PatchDef, val crop: Crop?, val dead: Boolean) :
    UnboundEvent

data class FarmingRefreshEvent(
    val player: Player,
    val before: Array<PatchState>,
    val after: Array<PatchState>,
) : UnboundEvent

data class FarmingPatchChangeEvent(
    val player: Player,
    val patch: PatchDef,
    val before: PatchState,
    val after: PatchState,
) : UnboundEvent

enum class CureResult {
    STALE,
    EMPTY,
    NOT_DISEASED,
    DEAD,
    PRUNE_ONLY,
    UNPAID,
    CURED,
}

enum class TreatResult {
    STALE,
    WEEDS,
    DEAD,
    GROWN,
    ALREADY,
    UNPAID,
    TREATED,
}

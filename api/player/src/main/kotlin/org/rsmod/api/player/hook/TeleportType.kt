package org.rsmod.api.player.hook

public enum class TeleportType {
    /** Standard spell, tablet, or similar teleport - works up to level 20 Wilderness. */
    Standard,

    /** Member jewellery and items that work up to level 30 Wilderness. */
    MemberLevel30,

    /** Items that work at any Wilderness level, but are still stopped by a teleport block. */
    AnyWildernessLevel,

    /** Chronicle - cannot be used anywhere in the Wilderness. */
    Chronicle,

    /** Minigame teleports - cannot be used anywhere in the Wilderness. */
    Minigame,

    /** Ladders, stepping stones and the like, which no Wilderness restriction stops. */
    Shortcut,

    /** Bypasses wilderness teleport restrictions (e.g. admin commands). */
    Exempt,
}

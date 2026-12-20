package org.rsmod.api.combat.formulas.attributes.collector

import org.rsmod.game.entity.Player

/** True when a perk gives the player an imbued slayer helmet's effects without wearing one. */
internal fun Player.hasBuiltInSlayerHelm(): Boolean = vars["varbit.slayer_perk_helm"] != 0

package org.rsmod.content.skills.crafting.items

import org.rsmod.api.enums.NamedEnums.cape_dye_results
import org.rsmod.api.player.events.skilling.SkillingByproduct
import org.rsmod.api.player.events.skilling.SkillingInput
import org.rsmod.api.player.events.skilling.SkillingProduct
import org.rsmod.api.player.events.skilling.SkillingProductSource
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.skilling.SkillingAwardResult
import org.rsmod.api.player.skilling.awardSkillingProduct
import org.rsmod.api.script.onOpHeldU
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

private const val BLACK_DYE = "obj.golem_ink"
private const val DYE_XP = 2.5

class CapeDyeScript : PluginScript() {
    override fun ScriptContext.startup() {
        val results = cape_dye_results.filterValuesNotNull().backing
        for ((dye, dyed) in results) {
            for (cape in results.values) {
                if (cape.id != dyed.id) {
                    onOpHeldU(dye, cape) {
                        dyeCape(dye.internalName, cape.internalName, dyed.internalName)
                    }
                }
            }
        }
    }
}

internal fun ProtectedAccess.dyeCape(dye: String, cape: String, dyed: String): Boolean {
    val product =
        SkillingProduct(
            player = player,
            skill = "stat.crafting",
            item = dyed,
            experience = DYE_XP,
            source = SkillingProductSource.Crafting("Dyeing"),
            inputs = listOf(SkillingInput(dye), SkillingInput(cape)),
            byproducts =
                if (dye == BLACK_DYE) listOf(SkillingByproduct("obj.vial_empty")) else emptyList(),
        )
    return awardSkillingProduct(product) == SkillingAwardResult.Success
}

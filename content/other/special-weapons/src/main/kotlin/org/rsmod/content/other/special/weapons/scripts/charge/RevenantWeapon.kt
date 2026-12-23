package org.rsmod.content.other.special.weapons.scripts.charge

open class RevenantWeapon(
    val noun: String,
    val uncharged: String,
    val charged: String,
    val upgrade: Upgrade? = null,
) {
    open val chargedForms: List<String> = listOf(charged)

    open val unchargedForms: List<String> = listOf(uncharged)

    val all: List<String>
        get() = unchargedForms + chargedForms

    open fun chargedFor(obj: String): String = charged

    open fun unchargedFor(obj: String): String = uncharged

    class Upgrade(val base: String, val part: String, val partName: String)

    companion object {
        val CRAWS_BOW =
            RevenantWeapon(
                noun = "bow",
                uncharged = "obj.wild_cave_bow_uncharged",
                charged = "obj.wild_cave_bow_charged",
            )

        val WEBWEAVER_BOW =
            RevenantWeapon(
                noun = "bow",
                uncharged = "obj.wild_cave_webweaver_uncharged",
                charged = "obj.wild_cave_webweaver_charged",
                upgrade = Upgrade(CRAWS_BOW.uncharged, "obj.wbr_venenatis_fang", "fangs of Venenatis"),
            )

        val VIGGORAS_CHAINMACE =
            RevenantWeapon(
                noun = "chainmace",
                uncharged = "obj.wild_cave_chainmace_uncharged",
                charged = "obj.wild_cave_chainmace_charged",
            )

        val URSINE_CHAINMACE =
            RevenantWeapon(
                noun = "chainmace",
                uncharged = "obj.wild_cave_ursine_uncharged",
                charged = "obj.wild_cave_ursine_charged",
                upgrade =
                    Upgrade(
                        VIGGORAS_CHAINMACE.uncharged,
                        "obj.wbr_callisto_claws",
                        "claws of Callisto",
                    ),
            )
    }
}

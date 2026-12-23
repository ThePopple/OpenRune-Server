package org.rsmod.content.areas.city.rellekka.pack

import dev.openrune.definition.dbtables.DBTable
import dev.openrune.pack.PluginPack

class RellekkaPluginPack : PluginPack() {
    override fun dbTables(): List<DBTable> = listOf(FremennikArmourTable.armour())
}

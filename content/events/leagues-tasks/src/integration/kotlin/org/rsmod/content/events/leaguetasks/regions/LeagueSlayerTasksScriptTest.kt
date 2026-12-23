package org.rsmod.content.events.leaguetasks.regions

import dev.openrune.ServerCacheManager
import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.types.SlayerTaskKey
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.rsmod.api.player.events.PlayerSlayerEvents
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.slayer.core.SlayerTaskManager
import org.rsmod.events.EventBus
import org.rsmod.api.game.process.GameLifecycle
import org.rsmod.game.area.AreaIndex
import org.rsmod.game.entity.Npc
import org.rsmod.game.entity.NpcList
import org.rsmod.map.CoordGrid

class LeagueSlayerTasksScriptTest {
    @Test
    fun GameTestState.`tasks follow where their monsters are spawned`() =
        runInjectedGameTest(Deps::class, null, LeagueSlayerTasksScript::class) { deps ->
            deps.place("npc.slayer_kraken", KANDARIN_TILE, "area.league_region_kandarin")
            deps.place("npc.slayer_abyssal", WILDERNESS_TILE, "area.league_region_wilderness", "area.wilderness")
            deps.place("npc.otherworldly_being", ZANARIS_TILE, "area.league_shared_slayer", "area.zanaris")
            deps.place("npc.elder_custodian_stalker", OPEN_TILE)
            deps.events.publish(GameLifecycle.Startup)

            fun assignable(task: Int, master: String = DURADEL, area: String? = null): Boolean {
                val row = checkNotNull(SlayerTaskManager.findMasterByNpc(master))
                val areaId = area?.asRSCM(RSCMType.AREA)
                val event = PlayerSlayerEvents.AssignPrepare(player, row, task, areaId)
                deps.events.publish(event)
                return event.assignable
            }

            unlock(0, VARLAMORE)
            assertFalse(assignable(CAVE_KRAKEN))
            assertFalse(assignable(ABYSSAL_DEMONS))
            assertFalse(assignable(CUSTODIANS))
            assertTrue(assignable(OTHERWORLDLY_BEINGS))
            assertTrue(assignable(OTHERWORLDLY_BEINGS, area = "area.zanaris"))
            assertFalse(assignable(OTHERWORLDLY_BEINGS, area = "area.kraken_cove"))
            assertFalse(assignable(OTHERWORLDLY_BEINGS, master = KRYSTILIA))
            assertFalse(assignable(ZULRAH))

            unlock(1, KANDARIN)
            unlock(2, WILDERNESS)
            unlock(3, TIRANNWN)
            assertTrue(assignable(CAVE_KRAKEN))
            assertFalse(assignable(CAVE_KRAKEN, master = KRYSTILIA))
            assertTrue(assignable(ABYSSAL_DEMONS, master = KRYSTILIA))
            assertTrue(assignable(ZULRAH))
        }

    @Test
    fun GameTestState.`only monsters that can be fought count`() =
        runInjectedGameTest(Deps::class, null, LeagueSlayerTasksScript::class) { deps ->
            deps.place("npc.mourner_hideout_guard", KANDARIN_TILE, "area.league_region_kandarin")
            deps.place("npc.zeah_sandcrab_inactive", KANDARIN_TILE.translateX(1), "area.league_region_kandarin")
            deps.events.publish(GameLifecycle.Startup)
            unlock(0, KANDARIN)

            fun assignable(task: Int): Boolean {
                val row = checkNotNull(SlayerTaskManager.findMasterByNpc(DURADEL))
                val event = PlayerSlayerEvents.AssignPrepare(player, row, task, null)
                deps.events.publish(event)
                return event.assignable
            }

            assertFalse(assignable(ELVES))
            assertTrue(assignable(CRABS))
        }

    private fun GameTestScope.unlock(slot: Int, region: Int) {
        VarPlayerIntMapSetter.set(player, SELECTIONS[slot], region)
    }

    class Deps
    @Inject
    constructor(val areas: AreaIndex, val npcs: NpcList, val events: EventBus) {
        fun place(npc: String, coords: CoordGrid, vararg areaNames: String) {
            val ids = areaNames.map { it.asRSCM(RSCMType.AREA).toShort() }
            if (ids.isNotEmpty()) {
                areas.registerAll(coords, ids.iterator())
            }
            val slot = checkNotNull(npcs.nextFreeSlot())
            npcs[slot] = Npc(checkNotNull(ServerCacheManager.getNpc(npc)), coords)
        }
    }

    private companion object {
        const val DURADEL = "npc.slayer_master_5_duradel"
        const val KRYSTILIA = "npc.slayer_master_7"

        const val ABYSSAL_DEMONS = 42
        const val ELVES = 56
        const val CRABS = 125
        const val OTHERWORLDLY_BEINGS = 55
        const val CAVE_KRAKEN = 92
        const val CUSTODIANS = 126
        val ZULRAH = SlayerTaskKey.of(SlayerTaskKey.BOSS_TASK_ID, 16)

        const val KANDARIN = 4
        const val TIRANNWN = 7
        const val WILDERNESS = 11
        const val VARLAMORE = 21

        val KANDARIN_TILE = CoordGrid(2280, 10016, 0)
        val WILDERNESS_TILE = CoordGrid(3160, 3700, 0)
        val ZANARIS_TILE = CoordGrid(2385, 4425, 0)
        val OPEN_TILE = CoordGrid(1950, 9900, 0)

        val SELECTIONS =
            listOf(
                "varbit.league_area_selection_0",
                "varbit.league_area_selection_1",
                "varbit.league_area_selection_2",
                "varbit.league_area_selection_3",
            )
    }
}

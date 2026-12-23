package org.rsmod.content.raids.toa.integration

import com.google.inject.AbstractModule
import com.google.inject.TypeLiteral
import io.mockk.mockk
import net.rsprot.protocol.api.NetworkService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.rsmod.api.death.PlayerDeathDrops
import org.rsmod.api.testing.GameTestState
import org.rsmod.api.testing.scope.GameTestScope
import org.rsmod.content.other.consumables.potion.toa.ToaPotionEffect
import org.rsmod.content.raids.toa.party.ToaLobbyParty
import org.rsmod.content.raids.toa.party.ToaPartySettings
import org.rsmod.content.raids.toa.raid.ToaRaid
import org.rsmod.content.raids.toa.raid.ToaRaidDeps
import org.rsmod.content.raids.toa.raid.ToaRoom
import org.rsmod.content.raids.toa.raid.encounter.ToaRewardEncounter
import org.rsmod.content.raids.toa.raid.encounter.ToaRewardEncounter.Companion.rewardChest
import org.rsmod.content.raids.toa.raid.encounter.ToaRoomScript
import org.rsmod.content.raids.toa.raid.encounter.het.akkha.AkkhaBoss
import org.rsmod.content.raids.toa.raid.encounter.het.akkha.AkkhaEncounter
import org.rsmod.content.raids.toa.raid.encounter.het.akkha.AkkhaScript
import org.rsmod.game.entity.Player
import org.rsmod.game.world.WorldType

@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock("ServerCacheManager")
class ToaLeagueRulesTest {
    @Test
    fun GameTestState.`every chest holds one unique in a league raid`() =
        runInjectedGameTest(ToaRaidDeps::class, FixtureModule(), ToaRoomScript::class) { deps ->
            val party = party(WorldType.DEMONIC_PACTS_LEAGUE)
            val chests = rewardChests(party, deps)
            assertEquals(List(PARTY_SIZE) { 1 }, chests.map { it.size })
            assertTrue(chests.flatten().all { it in UNIQUES + RAID_MEGARARES })
        }

    @Test
    fun GameTestState.`one chest holds the unique outside leagues`() =
        runInjectedGameTest(ToaRaidDeps::class, FixtureModule(), ToaRoomScript::class) { deps ->
            val chests = rewardChests(party(WorldType.MAIN), deps)
            assertEquals(1, chests.flatten().count { it in UNIQUES })
            assertTrue(chests.flatten().none { it in RAID_MEGARARES })
        }

    @Test
    fun GameTestState.`a raid with a main game player keeps the main game rules`() =
        runInjectedGameTest(ToaRaidDeps::class, FixtureModule(), ToaRoomScript::class) { deps ->
            val party = party(WorldType.DEMONIC_PACTS_LEAGUE)
            party.members.last().worldType = WorldType.MAIN
            val raid = ToaRaid(party, ToaPartySettings(raidLevel = 500), deps)
            assertEquals(false, raid.league)
            assertEquals(false, raid.leagueBuffed)
        }

    @Test
    fun GameTestState.`league enemies are buffed from raid level 500`() =
        runInjectedGameTest(
            ToaRaidDeps::class,
            FixtureModule(),
            ToaRoomScript::class,
            AkkhaBoss::class,
            AkkhaScript::class,
        ) { deps ->
            val main = akkha(WorldType.MAIN, 500, deps)
            val league = akkha(WorldType.DEMONIC_PACTS_LEAGUE, 500, deps)
            assertEquals(
                akkha(WorldType.MAIN, 499, deps),
                akkha(WorldType.DEMONIC_PACTS_LEAGUE, 499, deps),
            )
            assertEquals(100, main.damage)
            assertEquals(125, league.damage)
            assertEquals(main.defence * 5 / 4, league.defence)
            assertEquals(main.hitpoints * 1.5, league.hitpoints.toDouble(), HP_ROUNDING)
        }

    private data class Enemy(val hitpoints: Int, val defence: Int, val damage: Int)

    private fun GameTestScope.akkha(type: WorldType, raidLevel: Int, deps: ToaRaidDeps): Enemy {
        player.worldType = type
        val party = ToaLobbyParty(player, mapClock.cycle)
        val raid = ToaRaid(party, ToaPartySettings(raidLevel = raidLevel), deps)
        try {
            val room = raid.advanceTo(ToaRoom.HET_BOSS) as AkkhaEncounter
            room.start()
            val boss = checkNotNull(room.akkha)
            assertEquals(boss.baseDefenceLvl, boss.defenceLvl)
            return Enemy(boss.hitpoints, boss.defenceLvl, raid.buffDamage(100))
        } finally {
            raid.destroyAll()
        }
    }

    private fun GameTestScope.party(type: WorldType): ToaLobbyParty {
        val party = ToaLobbyParty(player, mapClock.cycle)
        repeat(PARTY_SIZE - 1) { party.addMember(registerPlayer(player.coords)) }
        for (member in party.members) member.worldType = type
        return party
    }

    private fun rewardChests(party: ToaLobbyParty, deps: ToaRaidDeps): List<List<String>> {
        val raid = ToaRaid(party, ToaPartySettings(raidLevel = 300), deps)
        try {
            for (member in party.members) raid.points.setLoot(member, 20_000)
            raid.points.setLoot(party.members.last(), 500)
            val room = raid.advanceTo(ToaRoom.REWARD_ROOM) as ToaRewardEncounter
            room.forceUnique = true
            for (member in party.members) raid.place(member, room)
            return party.members.map { member ->
                member.rewardChest.filterNotNull { true }.map { it.gameval }
            }
        } finally {
            raid.destroyAll()
        }
    }

    private class FixtureModule : AbstractModule() {
        override fun configure() {
            bind(object : TypeLiteral<NetworkService<Player>>() {}).toInstance(mockk())
            bind(PlayerDeathDrops::class.java).toInstance(mockk())
            bind(ToaPotionEffect::class.java).toInstance(mockk())
        }
    }

    private companion object {
        const val PARTY_SIZE = 3
        const val HP_ROUNDING = 15.0

        val UNIQUES =
            setOf(
                "obj.osmumtens_fang",
                "obj.lightbearer",
                "obj.elidinis_ward",
                "obj.masori_mask",
                "obj.masori_body",
                "obj.masori_chaps",
                "obj.tumekens_shadow_uncharged",
            )
        val RAID_MEGARARES = setOf("obj.twisted_bow", "obj.scythe_of_vitur_uncharged")
    }
}

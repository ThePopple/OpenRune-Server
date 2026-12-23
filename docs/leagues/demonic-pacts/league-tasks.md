# League tasks

Simple tasks are runtime TOML under `league_tasks/`: shared ones in
`content/events/leagues-tasks/src/main/resources/league_tasks/generic/`, league-only ones in that
league's module (`content/events/demonic-pacts-league/.../league_tasks/demonic_pacts_league/`).
Files are grouped by the task's area from its `action` row: `<area>.toml`, such as
`kandarin.toml` or `global.toml`, with the same layout in both folders. Within a file, tasks run
combat, skilling, quests, achievements, minigames, then other.
The loader reads every file under a league's folder, so the layout does not change what loads. Tasks that need more than one trigger and its filters are Kotlin handlers in the league's
module (`demonicpacts/tasks/`).

The server logs coverage at boot: for Demonic Pacts, 1,594 tasks of which 349 have no
definition yet. They are listed in
[LEAGUES_PROGRESS.md](LEAGUES_PROGRESS.md).

## Caveats

- Kill a guard in Varlamore underground counts Varlamore guards in the map square the Kualti
  barracks stairs lead into (x 1600-1663, z 9536-9599). The cache has no area for the barracks and
  the box has not been checked in a client.
- Defeat a zombie pirate counts only the five Wilderness zombie pirates.
- Region areas are in `.data/raw-cache/map/area/league_regions.toml`; see
  [league-regions.md](league-regions.md). The smaller areas in that file are placeholder boxes.
- Counters: Jagex's own varbit is used where the cache has one that fits (Fletch 250 redwood logs
  into arrow shafts uses `league_redwood_logs_made_into_arrow_shafts`). Every other counted task
  uses our server-only varbits in `league_task_counters.toml`. Jagex's `league_task_kandarin_longbow`
  holds only 63, so Fletch 100 maple longbow (u) in Kandarin has its own.
- Farming tasks use the `farming_plant`, `farming_check` and `farming_harvest` triggers. Only
  allotments, flowers, herbs and regular trees can be grown, so the fruit tree, cactus, calquat,
  crystal, redwood, spirit tree and hardwood tasks are blocked.
- The `activity` trigger covers actions no other event reports. Content publishes a
  `PlayerActivityEvent`; the task names the activity, with `value` as the least amount in one go.
- The 35 diary tasks watch each diary tier's completion varbit (Karamja uses `atjun_*_done`). There
  is no diary system, so nothing sets those varbits yet and the tasks cannot complete.
- Deep delves count what the game calls a deep delve (`dom_level_8_plus_completions`): the levels
  after 8.
- Craft 200/2,500 essence counts every input of a basic rune craft and leaves out combination runes.
- The pickpocket a Citizen streak resets on a failed pickpocket of any target.
- Restore 75 prayer points counts the altars in `PrayerAltarScript`, not the Ancient altar.
- The Warriors' Guild dummy task uses `interact`, so a swing in the wrong style also counts.
- 100 mahogany planks in Prifddinas uses `obtain`, so planks bought or picked up there count too.
- Burn some coloured logs works, but nothing makes the coloured logs yet.
- Fortis Salute needs 20,000 Colosseum glory, which nothing awards yet.
- Myths' Guild, Lunar Isle bank, Land's End bank, Citharede cabbage patch, Catherby wheat field and
  the Troll Stronghold and Weiss herb patches are small boxes in `league_regions.toml`.

- Of the Shortest Path item requirements, only the Taverley Dungeon dusty key and the hardwood
  grove's 100 trading sticks are enforced (`MapTransportTable`). Other doors that need an item in
  the live game still open for free.
- Unlock a Gate in Taverley Dungeon counts going through the dusty key gate either way, and leaving
  needs no key.
- Several boss kill tasks, such as Giant Mole, Kalphite Queen and Sarachnis, watch the right kill
  count, but those bosses do not raise it yet. The tasks wait on the bosses.
- Barehand catch a Shark needs the bare-handed method itself. Fishing without a harpoon through
  Barbarian Gathering may use the harpoon method, which does not count.
- Defeat Nex Solo needs a private instance with one player in it at the kill, and damage from nobody
  else.
- Activate a prayer near an altar accepts anything with a Pray option within five tiles.
- Yama's Lair for the ashes task is the league lobby's map square, and Hosidius is a box around its
  two altars. Neither has been checked in a client.
- The odds of each bird bath outcome are a guess: the wiki lists the four but gives no rates.
- The `var` trigger takes one varp or a list. A list is added together, which is how the Tombs of
  Amascut tasks (1, 25 and 50 completions) count normal and expert raids. Entry mode does not count.
- Achieve Your First Level Up ignores Herblore and Runecraft, because players start above level 1 in
  both and would complete it straight away.
- The `travel` trigger covers arriving through a shortcut, vehicle or teleport item. Content publishes
  a `PlayerTravelEvent`; so far that is every map transport row, charter ships, carpets, minecarts,
  `teleport_route` boats and Xeric's talisman.
- Selling silk counts at the Fortis stall and with the Ardougne and Kourend merchants. The wiki links
  only the Fortis one.
- Wyson trades only as many mole parts as there is room for nests, because there are no nest boxes.
  100 noted claws take several trips.
- Deposit an item using Peer the Seer needs the easy Fremennik diary, so it waits on the diaries.
- The god spells hit up to 20. Charge is not built, so 30 cannot be reached.
- The amulet of blood fury can be made, but it does not heal, use charges or revert yet.
- Have Drew create 500 buckets counts sandstone as it is ground, in buckets, not buckets collected.

## Next candidates

- Needs a small hook: herring on the mighty tree.
- Ornament kit item needs a list of every ornamented item.
- Awakened Whisperer and Leviathan have no awakened mode.
- Kill tasks still open: snail (no attackable npc of that name found), the echo
  boss tasks, Galvek, and the conditional boss kills.
- Drink a poison chalice: the drink has no consume handler yet.
- Enter tasks need a cache area per place.
- About 100 "complete ..." tasks (agility courses, random events, minigames) and the Hunter
  "catch ..." tasks need systems the server does not have yet.

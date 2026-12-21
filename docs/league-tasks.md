# League tasks

Simple tasks are runtime TOML under `league_tasks/`: shared ones in
`content/events/leagues-tasks/src/main/resources/league_tasks/generic/`, league-only ones in that
league's module (`content/events/demonic-pacts-league/.../league_tasks/demonic_pacts_league/`).
Files are grouped by the task's area from its `action` row: `<area>.toml`, such as
`kandarin.toml` or `global.toml`, with the same layout in both folders. Within a file, tasks run
combat, skilling, quests, achievements, minigames, then other.
The loader reads every file under a league's folder, so the layout does not change what loads. Tasks that need more than one trigger and its filters are Kotlin handlers in the league's
module (`demonicpacts/tasks/`).

The server logs coverage at boot: for Demonic Pacts, 1,594 tasks of which 423 have no
definition yet.

## Caveats

- Kill a guard in Varlamore underground counts Varlamore guards in the map square the Kualti
  barracks stairs lead into (x 1600-1663, z 9536-9599). The cache has no area for the barracks and
  the box has not been checked in a client.
- Defeat a zombie pirate counts only the five Wilderness zombie pirates.
- Region areas are placeholder rectangles (`.data/raw-cache/map/area/league_regions.toml`). Kandarin
  is cut short of Karamja so north Brimhaven no longer counts as both.
- Counters: Jagex's own varbit is used where the cache has one that fits (Fletch 250 redwood logs
  into arrow shafts uses `league_redwood_logs_made_into_arrow_shafts`). Every other counted task
  uses our server-only varbits in `league_task_counters.toml`. Jagex's `league_task_kandarin_longbow`
  holds only 63, so Fletch 100 maple longbow (u) in Kandarin has its own.
- `FletchingTransactionTest` has 4 failing tests (stack at maximum, full inventory, short stack of
  shafts, stale clicked slot). They fail the same way with `main`'s fletching code.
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
- Hardwood Grove, Warriors' Guild dummy and mine cart tasks use `interact`, so leaving the grove, a
  swing in the wrong style or a cancelled cart ride also counts.
- 100 mahogany planks in Prifddinas uses `obtain`, so planks bought or picked up there count too.
- Burn some coloured logs works, but nothing makes the coloured logs yet.
- Fortis Salute needs 20,000 Colosseum glory, which nothing awards yet.
- Myths' Guild, Lunar Isle bank, Land's End bank, Citharede cabbage patch, Catherby wheat field and
  the Troll Stronghold and Weiss herb patches are small boxes in `league_regions.toml`.

## Known bugs to fix

- Corporeal Beast kills are not counted: `npc.corp_beast` has no `param.killcount_varp`
  (`varp.total_corp_kills`) in `.data/raw-cache/server/npcs.toml`. The existing Corporeal Beast task
  cannot complete, and the 50 kills task waits on this.
- The Deep Wilderness Dungeon stairs do nothing. `DwarvenMineLocScript` claims every
  `loc.stairs_cellar` but only handles the Falador one, so the copies at (3044, 3927),
  (2606, 3078) and (2723, 3375) never reach the map transports.
- `AmuletOfChemistry.upgradeOutput` turns `obj.3dose1strength` into `obj.4dose1strength`, which does
  not exist; the item is `obj.strength4`. Add it to the 4-dose potion task once fixed.
- The Taverley Dungeon gate (`loc.deepdungeondoor`) opens without a dusty key.
- The Tai Bwo Wannai hardwood grove does not charge its 100 trading sticks.

## Next candidates

- Needs a success signal from `MapTransportTable.travel`: Shilo Village river and Chaos Temple
  shortcuts. Charter ship, magic carpet, Molch boat and Xeric's Honour tasks need an arrival event.
- Needs a small hook: 500 buckets from Drew, 1,000 minnows, frozen caches, herring on the mighty
  tree, blessed sunfire wine, daeyalt runes, gemstone crab burrow, prayer near an altar, elite clue
  from a hero.
- Tombs of Amascut counts need a requirement that adds two varps (normal and expert).
- Ornament kit item needs a list of every ornamented item.
- Awakened Whisperer and Leviathan have no awakened mode; the god spells cannot be cast.
- Kill tasks still open: snail (no attackable npc of that name found), the echo
  boss tasks, Galvek, and the conditional boss kills.
- Drink tasks (moonlite, lizardkicker, poison chalice): those drinks have no consume handler yet.
- Enter tasks need a cache area per place.
- About 100 "complete ..." tasks (agility courses, random events, minigames) and the Hunter
  "catch ..." tasks need systems the server does not have yet.

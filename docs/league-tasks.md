# League tasks

Simple tasks are runtime TOML under `league_tasks/`: shared ones in
`content/events/leagues-tasks/src/main/resources/league_tasks/generic/`, league-only ones in that
league's module (`content/events/demonic-pacts-league/.../league_tasks/demonic_pacts_league/`).
Files are grouped by the task's area from its `action` row: `<area>.toml`, such as
`kandarin.toml` or `global.toml`, with the same layout in both folders. Within a file, tasks run
combat, skilling, quests, achievements, minigames, then other.
The loader reads every file under a league's folder, so the layout does not change what loads. Tasks that need more than one trigger and its filters are Kotlin handlers in the league's
module (`demonicpacts/tasks/`).

The server logs coverage at boot: for Demonic Pacts, 1,594 tasks of which about 645 have no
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

## Next candidates

- Kill tasks still open: snail and Port Sarim prisoner (no attackable npc of that name found), the
  echo boss tasks, Galvek, and the conditional boss kills.
- Drink tasks (moonlite, lizardkicker, poison chalice): those drinks have no consume handler yet.
- Make some flour, craft 20 silver items.
- Enter tasks need a cache area per place.
- About 100 "complete ..." tasks (agility courses, random events, minigames) and the Hunter
  "catch ..." tasks need systems the server does not have yet.

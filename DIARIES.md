# Achievement diaries: how hard would they be?

Short answer: the framework is easy, finishing the diaries is not. The client and cache already
have everything needed to show and store progress, and the league task code can be reused to detect
most tasks. But 43 of the 48 tiers have at least one task that needs Agility, Hunter, houses or a
minigame the server does not have, and the other five contain tasks tied to quests. Few tiers, if
any, could be completed honestly until more of the game exists.

Counts come from the OSRS wiki's 12 diary pages, all 492 tasks, read on 2026-12-21. The sorting by
blocker was done with keyword rules on the task text, so treat those numbers as estimates.

## What already exists

| Piece | State |
|---|---|
| Completion flags per tier | In the cache (`<area>_diary_<tier>_complete`; Karamja uses `atjun_*_done` for its first three tiers) |
| Task counters per tier | In the cache (`<area>_<tier>_count`); the client reads them for the "3/11" text and bars |
| Started and reward-claimed flags | In the cache (`started_<area>_diary`, `<area>_<tier>_reward`) |
| A bit per task | The cache has varps for them (`<area>_achievement_diary` and `_diary2`), but no names for the single bits, so which bit is which task is not known |
| Journal list | The client draws and colours it by itself from the variables above |
| Task lists in the journal | Not in the cache; the server has to send the text for each area |
| Taskmasters | Most of them are already spawned; nothing lets you claim a diary reward from them |
| Rewards | Around ten features already read the completion flags (farming patches, thieving, Barrows runes, chests, fairy rings, Motherlode shortcuts). The lamps exist as items. The diary armour's own perks have not been checked |
| League tasks | All 35 diary league tasks are written and watch the flags, so they would start working on their own |

Nothing in the server ever sets a completion flag.

## What the tasks need

| | Easy | Medium | Hard | Elite | Total |
|---|---|---|---|---|---|
| Tasks | 135 | 153 | 127 | 77 | 492 |
| No obvious missing system | 100 | 69 | 58 | 44 | 271 |
| Tied to a quest | 16 | 49 | 37 | 19 | 121 |
| Agility courses and shortcuts | 7 | 15 | 10 | 5 | 37 |
| Minigames and raids | 7 | 10 | 11 | 8 | 36 |
| Hunter | 3 | 8 | 5 | 0 | 16 |
| Player-owned house | 2 | 2 | 6 | 1 | 11 |

- "No obvious missing system" is an upper limit. Some of those 271 still need a small feature, for
  example flax buying, organ playing or a specific npc's dialogue.
- "Tied to a quest" means the wiki lists a quest requirement. With quests assumed complete, some of
  these work today (casting Camelot Teleport), while others need quest-only places.
- Some shortcuts already work, so the Agility row is slightly too high.

Best areas to start with, by share of tasks with no obvious blocker:

| Area | No obvious blocker | Tasks |
|---|---|---|
| Wilderness | 32 | 40 |
| Kandarin | 31 | 43 |
| Kourend & Kebos | 28 | 43 |
| Varrock | 26 | 42 |
| Lumbridge & Draynor | 25 | 41 |
| Falador | 25 | 42 |
| Ardougne | 21 | 42 |
| Desert | 21 | 39 |
| Karamja | 21 | 44 |
| Morytania | 18 | 38 |
| Western Provinces | 13 | 44 |
| Fremennik | 10 | 34 |

Five tiers are blocked only by quest-tied tasks: Morytania Easy and Elite, Varrock Elite, and
Wilderness Easy and Elite. They are the closest to being finishable.

## Difficulty by part

| Part | Difficulty | Why |
|---|---|---|
| Storing progress, counting it, setting the flags | Easy | Variables exist and the client reacts to them |
| Journal pages listing the tasks | Easy | The quest journal scroll can be reused; the 492 lines of text have to be entered |
| Detecting the simple tasks | Easy to medium | The league triggers already cover kill, equip, spell, obtain, shop, interact, pickpocket, steal, travel and enter, with area and level filters. They live in the leagues module and only run on league worlds, so they must be moved somewhere shared first |
| Detecting the rest | Medium | Two-step tasks ("chop and burn in Lumbridge"), exact places and dialogue need a hook each |
| Taskmasters, lamps and armour | Medium | 12 npcs, 48 rewards, repeated claiming of lost items |
| Reward perks | Medium | Many small changes across existing content |
| Blocked tasks | Hard | Needs Agility, Hunter, houses, most minigames, raids and about 100 quests' worth of content |

## Suggested order

1. Move the league trigger code into a shared module, so leagues and diaries both use it.
2. Add the diary table, progress storage and journal pages. Tasks the server cannot do yet stay
   listed but unfinished.
3. Do Wilderness and Varrock first: they have the most working tasks and the most finishable tiers.
4. Add taskmasters, lamps and armour, then the remaining areas.
5. Fill in blocked tasks as Agility, Hunter and houses arrive.

## Decisions to make first

- **Tasks that cannot be done yet.** Either leave the tier unfinishable, or skip those tasks when
  working out completion. Skipping makes the rewards and the 35 league tasks reachable now, but
  hands them out for less work than the real game asks.
- **Task bit order.** Jagex's bit positions are not named in the cache. Using our own order is safe
  for the client, which was only seen reading the counters and flags, but saves would not match
  Jagex's layout.

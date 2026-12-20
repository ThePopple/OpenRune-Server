---
type: system
title: World types (gameplay modes)
description: How OpenRune runs several gameplay modes (main, leagues, gridmaster) from one account system — the WorldType set, game.yml world-types, per-mode Postgres schemas and saves, in-place ::worldtype switching, world-type scoped plugin scripts and world-type NPC spawns.
tags: [world-types, leagues, persistence, plugins, game-modes]
verified:
  - by: openwiki/0.9.0
    at: 2026-12-20T13:05:31.973Z
sources:
  - id: openwiki-source-0d97e451ae82ea2cc2e103cf
    resource: repo://api/account/src/main/kotlin/org/rsmod/api/account/AccountManager.kt
  - id: openwiki-source-aa3bd6f18c4bd14cff7eea40
    resource: repo://api/account/src/main/kotlin/org/rsmod/api/account/loader/AccountLoaderService.kt
  - id: openwiki-source-a4529271f8ee049b2dda9fe4
    resource: repo://api/account/src/main/kotlin/org/rsmod/api/account/saver/AccountSavingService.kt
  - id: openwiki-source-b6e69fbf5ccaaffa71771547
    resource: repo://api/db/src/main/kotlin/org/rsmod/api/db/jdbc/GameDatabase.kt
  - id: openwiki-source-ad5b4d376910a44f5c511b4e
    resource: repo://api/game-process/src/main/kotlin/org/rsmod/api/game/process/player/WorldTypeSwitchService.kt
  - id: openwiki-source-84a6d940c533b7570f64678f
    resource: repo://api/player/src/main/kotlin/org/rsmod/api/player/PlayerExtensions.kt
  - id: openwiki-source-497cb9788b560c2b821cd1bf
    resource: repo://api/script/src/main/kotlin/org/rsmod/api/script/WorldTypeScriptContext.kt
  - id: openwiki-source-5d0c13013ac35f9890146d14
    resource: repo://engine/game/src/main/kotlin/org/rsmod/game/world/WorldType.kt
  - id: openwiki-source-46b2c11dbb8c6d3bba621dd1
    resource: repo://engine/plugin/src/main/kotlin/org/rsmod/plugin/scripts/PluginScript.kt
  - id: openwiki-source-43732b2b08462cf50ea3e845
    resource: repo://server/app/src/main/kotlin/org/rsmod/server/app/GameServer.kt
  - id: openwiki-source-3b80057ae58a55f021d007fa
    resource: repo://server/app/src/main/kotlin/org/rsmod/server/app/WorldTypeNpcSpawns.kt
generated: { by: "claude-code", at: "2026-12-20T13:05:31.973Z" }
---

# World types

A **world type** is a gameplay mode. One account system and one database serve every mode; what
changes per mode is the character's **save** (position, levels, xp, items, varps, attrs, run
energy). Identity — the account, its up-to-three characters, display names, friends, ignores,
punishments — is shared across modes.

World types are not realms: a realm is a *world's* settings (xp rate, spawn, dev mode) and a world
has one; a world can serve several world types at once.

The long-form operator and author guides are `docs/world-types.md` and
`docs/world-type-plugins.md`; this page maps the mechanism onto the code.

## The closed set

`WorldType` (`engine/game`, `org.rsmod.game.world`) is a Kotlin enum because every mode needs code
behind it:

| `key` | Label |
|---|---|
| `main` | Main |
| `twisted_league`, `trailblazer_league`, `shattered_relics_league`, `trailblazer_reloaded_league`, `raging_echoes_league` | the leagues |
| `gridmaster` | Gridmaster |

`key` is the identifier everywhere — the `game.yml` entry, the Postgres schema name, and
`accounts.active_world_type` — so it is lower snake case. `isLeague` / `isSeasonalEvent` let
content branch without string matching.

## Configuring a world

`game.yml` lists every mode the world serves:

```yaml
world-types: ["main", "raging_echoes_league"]
```

`WorldType.supportedFrom(config.worldTypes)` resolves the list at boot: entries are trimmed and
de-duplicated, an empty list means `main` only, and an **unknown key fails startup** rather than
silently dropping a mode.

At login `AccountLoaderService.resolveWorldType` picks the mode: a pinned switch request wins;
otherwise the account's stored `active_world_type` if this world serves it, else `main` if
served, else the world's first listed mode. A stored mode the world has stopped serving therefore
falls back predictably and is logged.

## Where saves live

`public` holds identity (`accounts`, `account_characters`, social tables, sessions, punishments,
logs, realms/worlds). Each mode has its own schema named after its `key`, created from one
migration set (`db/world_type`), holding `character_progress`, `character_varps`,
`character_attrs`, `stats`, `inventories`, `inventory_objs`. `GameDatabase` migrates the schemas
for the modes this world serves at connect time; Central migrates `public` and `main`.

The rule: **any query touching a per-mode table runs through `withSchemaTransaction(schema)`** (or
the `schema` overload of `withTransactionBlocking`). That issues
`SET LOCAL search_path TO "<key>", public` for the transaction — so one query can join identity in
`public` with the save — and then verifies `current_schema()`. A mismatch (schema dropped at
runtime, or a connection in autocommit so `SET LOCAL` did not stick) throws instead of silently
reading or writing another mode's save.

Saves are captured, not read live: `AccountManager.capturePendingSaves()` runs on the game thread
after the tick's gameplay mutations and snapshots the account data, every save segment **and**
`player.worldType` into the `AccountSaveRequest`. `AccountSavingService` then writes the snapshot
inside `withSchemaTransaction(request.worldType.key)`, so the data and the schema it lands in always
belong to the same mode, even if the player switches before the saver thread gets to it. A character with no `character_progress` row for a mode loads as a
**first visit**, starting at spawn on the base xp rate.

See [Accounts and database persistence](../persistence/accounts-and-database.md).

## Switching mode in place

`::worldtype` (`content/other/commands/.../WorldTypeCommands.kt`) offers the served modes and calls
`WorldTypeSwitchService.switch`. The player stays connected:

| Step | Thread | What |
|---|---|---|
| Guard | game | refused when a logout would be refused (`Player.isLogoutBlocked()`: `preventLogoutUntil` or `isInCombat()`), or the player is already logging out |
| Save | saver service | current mode written out |
| Load | loader service | target mode loaded (`AccountLoadRequest.WorldTypeSwitch`, pinned) |
| Apply | game | `applySwitch` |

`applySwitch` re-checks the guard (the save/load took cycles), then:

1. sets `persistenceSuspended` so autosave cannot persist half-built state;
2. `clearWorldTypeScopedState` — empties `Perm`-scope inventories and clears `statMap`, `vars`
   and `attr`, because the save appliers merge rather than replace (otherwise items would cross
   modes);
3. applies the loaded transforms, sets `player.worldType`, marks a first visit `newAccount`;
4. telejumps through the engine and forces a scene rebuild (`ClientCycle.forceSceneRebuild`);
5. re-publishes `PrepareLogin` → `Initialize` → `Login` → `EngineLogin`, which performs the full
   client resync;
6. publishes `WorldTypeChangedEvent(from, to)`.

If applying throws, the player is force-disconnected instead of keeping a mix of two saves; the
outgoing save had already landed. Failures reported from the save/load threads are delivered on
the game thread by `processPendingFailures()`, called every tick from `PlayerLoginProcess`.

**Consequence for content:** login handlers re-run on every switch, so one-time grants or welcome
popups in `onPlayerLogin` must be idempotent. Logic that should run only on an actual switch
belongs in `onWorldTypeChanged { ... }`.

## Scoping plugin scripts to a mode

`PluginScript` has `open val worldTypes: Collection<WorldType>` (empty = everywhere) and
`worldTypeDenyMessage`:

- If the world serves none of the listed modes, `GameServer.loadScripts` skips the script —
  `startup()` never runs. The same resolver applies to hot-reloaded external plugins.
- Otherwise `WorldTypeScriptContext.forScript` gives the script a gated `ScriptContext`: handlers
  are stored in the shared event maps but wrapped so player events only fire for players on a
  listed mode; world-level events (startup, map clock, npc spawn) always fire. A denied op click or
  cheat command sends the deny message; login, movement and timers stay silent.
- A scoped script only observes arrivals in `onWorldTypeChanged` (the gate checks the new mode);
  cleanup on leaving a mode needs an unscoped script.

`content/events/raging-echoes-league` is the smallest example. See
[Events, coroutines and ProtectedAccess](../architecture/events-and-coroutines.md) for the gated
bus and [Writing content plugins](../plugins/plugin-scripts.md).

## World-type NPC spawns

NPCs are world-global. Mode-specific spawns go in `.data/world-spawns/<key>/*.toml`:

```toml
[[spawn]]
npc = "npc.relic_keeper"
coords = "0_50_50_0_0"
```

`WorldTypeNpcSpawns.spawnAll` loads the directories of the served modes during script loading and
queues the NPCs through the same delayed flush as cache map spawns (see
[Server boot sequence](../architecture/boot-sequence.md)). A bad entry is logged and skipped. On a
mixed world those NPCs are visible to everyone, which is why denied interactions get a message.

## Operations

| Task | How |
|---|---|
| Add a mode | add its key to `world-types`, restart — schema created and migrated at boot |
| Close a mode | remove it; saves untouched, players stored on it fall back |
| Wipe a season | `DROP SCHEMA <key> CASCADE` (whole schema, so its `flyway_schema_history` goes too), then restart |

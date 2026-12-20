---
type: system
title: League relics
description: How Demonic Pacts League relics are picked, stored and applied in OpenRune, which extension events their effects use, the implementation status of all 23 relics, and the known gaps.
tags: [leagues, relics, demonic-pacts, events, known-gaps]
verified:
  - by: openwiki/0.9.0
    at: 2026-12-20T19:58:45.706Z
sources:
  - id: openwiki-source-600ae22a40d235ae1a328f1a
    resource: repo://api/player/src/main/kotlin/org/rsmod/api/player/events/PlayerHitEvents.kt
  - id: openwiki-source-9e95df26a5a890428e7051bb
    resource: repo://api/player/src/main/kotlin/org/rsmod/api/player/hit/processor/StandardPlayerHitProcessor.kt
  - id: openwiki-source-136295098d6f901afb599366
    resource: repo://content/events/leagues-tasks/src/main/kotlin/org/rsmod/content/events/leaguetasks/relics/effects/UnbuiltRelicsScript.kt
  - id: openwiki-source-fc53402272a8437b3f11e78e
    resource: repo://content/events/leagues-tasks/src/main/kotlin/org/rsmod/content/events/leaguetasks/relics/LeagueRelics.kt
  - id: openwiki-source-9239d9e8be8b3e9218cebdf7
    resource: repo://content/events/leagues-tasks/src/main/kotlin/org/rsmod/content/events/leaguetasks/relics/LeagueRelicsScript.kt
  - id: openwiki-source-fcc2ed51c61715743cca19a4
    resource: repo://docs/league-relics.md
generated: { by: "claude-code", at: "2026-12-20T19:58:45.706Z" }
---

# League relics

Relics are the league's permanent perks: the player picks one per tier, across eight tiers. The
code is in `content/events/leagues-tasks/.../leaguetasks/relics/`, with one script per effect in
`relics/effects/`. Effects only run on league modes; see [World types](world-types.md).

`docs/league-relics.md` is the maintained list of every gap and deviation from the OSRS Wiki.
`PROGRESS.md` repeats its tables. Update that file when a gap closes.

## Picking and storing

- `LeagueRelics` reads each league's tiers from the cache. A pick is stored as the relic's key in
  `varbit.league_relic_selection_<tier>`.
- The client numbers relics in one continuous run over all tiers. Tier 7 has two relics rather than
  three, so `relicAt` counts through the real tier sizes.
- `LeagueRelicsScript` accepts a pick if the tier is unlocked and empty, then publishes
  `LeagueRelicUnlockedEvent`. Effects grant items and set perks from that event.
- Reloaded sets `league_relic_repick_<tier>` on every lower tier. The extra relic is stored in
  `league_relic_selection_other_<tier>` and the flags are cleared.
- `LeagueRelics.has(player, name)` covers both picks, so effects should always use it.

## How effects hook in

Skill and combat modules know nothing about leagues. Effects change them through shared events:

| Hook | Used for |
|---|---|
| `PlayerSkillAttemptEvent` | speed (`cycles`), tools, inventory space, bait, being caught, whole-batch processing |
| `PlayerAttackEvents.DamageRoll` | Executioner's kill below 20% hitpoints |
| `PlayerHitEvents.Land` | Flask of Fervour turning queued hits into 0 as they land |
| `varp.slayer_perks` varbits | Culling Spree's slayer helmet, free rewards and task choice |

A handler that throws inside a world queue action stops the game thread, so run `checkGamevals`
after adding symbols there.

## Status

| Tier | Done | Partial | Item only |
|---|---|---|---|
| 1 | Endless Harvest, Abundance | Barbarian Gathering | |
| 2 | | Hotfoot, Friendly Forager, Woodsman | |
| 3 | | | Bank Heist, Evil Eye, Map of Alacrity |
| 4 | Transmute | Conniving Clues | Butler's Bell |
| 5 | | Nature's Accord, Larcenist, Soul Harvest | |
| 6 | Eternal Sustenance | Grimoire, Culling Spree | |
| 7 | Reloaded | Flow State | |
| 8 | Executioner | Flask of Fervour | Minion |

"Item only" means the item is granted and its options print "Not implemented."

## Known gaps

- Lost relic items cannot be reclaimed. `grantRelicItem` gives an item once, on unlock, and the
  Leagues Tutor retrieval does not exist.
- Teleports from the briefcase, evil eye, map and fairy mushroom need destination coordinates that
  the cache does not hold.
- The butler and the minion are not built. The doc lists their wiki rates and cache symbols.
- There is no Hunter skill, herb sack or Agility course, so the parts of relics that rely on them
  are missing.
- Flow State does not reach minigame actions.
- Flask of Fervour does not hurt players and cannot be drunk at 0 hitpoints.

## Tests

Integration tests are in `content/events/leagues-tasks/src/integration`; run
`gradlew :content:events:leagues-tasks:integration`. `LeagueRelicsTest` covers slot numbering and
the Reloaded pick.

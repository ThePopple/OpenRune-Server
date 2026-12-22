# League regions

A league player can only be in regions they have unlocked. Everything outside a region (Zanaris, the
Abyss, Puro-Puro, Death's Office, instances, open sea) is open to everyone.

- Bounds: `.data/raw-cache/map/area/league_regions.toml`, one area per region. Regions must not
  overlap: a tile in two regions is open as soon as either is unlocked.
- Region id to area: `enum.league_region_areas`.
- Code: `content/events/leagues-tasks/.../regions/`. `LeagueRegions` decides what is locked,
  `LeagueRegionLockScript` refuses teleports and steps, `LeagueRespawnHook` moves the respawn point.

## Behaviour

- Teleports, ladders, doors and shortcuts into a locked region are refused.
- Walking or running stops on the last open tile. The message is shown once.
- A player already inside a locked region can move around and leave.
- Dying sends the player to the league's home (Civitas illa Fortis for Demonic Pacts) when Lumbridge
  is locked. The exact live respawn tile was not found on the wiki.
- `gameplay.leagues.all-regions-unlocked: true` in `game.yml` turns all of this off. It is off by
  default; see `docs/world-types.md`.

## Where the bounds come from

The wiki's league region field and map pins, checked against the transport tables, npc spawns and
cache map. Choices made where the wiki names no region or several:

| Place | Region | Why |
|---|---|---|
| Lithkren and its vault | Fremennik | Wiki says Misthalin and Fremennik, and Misthalin never opens |
| Vampyrium and Sotfa Forest | Morytania | Only way in is Castle Drakan |
| Movario's base | Kandarin | Entrance is under Khazard Battlefield |
| Zemouregal's Fort and tunnels | Asgarnia | Reached from Trollweiss |
| Guardians of the Rift | Desert | Follows the wiki's area page |
| Paterdomus temple, Fossil Island, Isle of Souls | Misthalin | As on the wiki, so closed for the whole league |
| Under Paterdomus | Morytania | As on the wiki |
| White Wolf Tunnel | Open | Both ends are already in a region |
| Death, Nature and Wrath altars | Open | The wiki names a region for them; not applied |
| Sailing-only islands and caves | Open | No region on the wiki |

## Known gaps

- Approximate land borders: White Wolf Mountain, the west bank of the Salve, the coast east of
  Citharede Abbey.
- Not checked: magic carpet destinations and thieving chest trap teleports, which skip the check.
- Admin commands and the world map teleport skip the check on purpose.
- From inside a locked region a player can walk on into the next locked region.
- With all regions open, the client's area map still draws unpicked regions as locked, and the
  Leagues Tutor still says areas are limited.
- The refusal wording is borrowed from the charter ships.

# CurseForge listing (copy/paste when uploading)

Live page: <https://www.curseforge.com/minecraft/mc-mods/lifetotem>

Sign in at <https://authors.curseforge.com/> -> **Create a Project** ->
**Minecraft** -> **Mods**, then copy the fields below.

## General info

- **Name:** LifeTotem
- **Summary:**
  A placeable hearth totem: feed it for aura buffs and soul-fire guardians,
  and it pulls your soul home when you die. Shrines in villages too.
- **Project type / class:** Minecraft -> Mods
- **Logotype:** `docs/item_render.png` (512x512 PNG, square - meets the 400x400 min)
- **License:** CC0 1.0 Universal (Public Domain Dedication) - same as the repo `LICENSE`
- **Source URL:** https://github.com/notsponge7/lifetotem
- **Issue tracker URL:** https://github.com/notsponge7/lifetotem/issues
- **Environment:** Client and Server

## Categories

- Primary: **Adventure and RPG**
- Also: **World Gen**, **Game Mechanics**

## Description (paste into the description editor)

# LifeTotem

A small Fabric mod for Minecraft 1.21.11.

Place the **Life Totem** block and feed it logs, planks, flowers or crops. It
wakes up, glows brighter with every fuel, and protects the area around it:

- Regeneration + Speed aura (12 blocks)
- Resistance at 8+ fuel
- Fire Resistance + Night Vision at 12+
- Absorption + Haste at 16
- Hostile mobs nearby get set on fire (and slowed at high fuel)
- Holding the item draws the aura (12) and guardian (5) ranges as particle rings

It also becomes **your soul anchor**: when you die, it pulls you back to the
totem - even from another dimension - for a fuel cost that grows with distance.
Feed several totems (one per dimension works great) and click one to make it
your home target, with the nearest fuelled totem as fallback. After a pull you
get a short shield + regeneration. The totem binds to whoever feeds it first,
keeps your XP safe from a pull (right-click it to take it back), and spills the
bank back out as XP orbs if you break it.

You can find a **Life Totem shrine** in villages (plains, desert, savanna, snowy
and taiga) with a chest of goodies, and there is a small advancement tree to
follow.

## Crafting (Survival)

4 cobblestone around 1 soul lantern:

```
 .  C  .
 C  S  C
 .  C  .
```

You can also find one already placed in a village shrine.

## Requirements

- Minecraft: Java Edition 1.21.11
- Fabric Loader 0.20.1+
- Fabric API 0.141.7+1.21.11 (required dependency)
- Java 21+

Works in singleplayer and on dedicated servers.

## Links

- Source: https://github.com/notsponge7/lifetotem
- Releases: https://github.com/notsponge7/lifetotem/releases
- Changelog: https://github.com/notsponge7/lifetotem/blob/main/CHANGELOG.md

## Gallery

Upload the real in-game screenshots from `docs/` (1280x720 each):

| File | What it shows |
| ---- | ------------- |
| `docs/hero.png` | Fully fed totem, soul flames and full aura HUD |
| `docs/crafting_ingame.png` | Crafting table with the Life Totem recipe filled in |
| `docs/tiers.png` | The 4 visual tiers: 1, 8, 12, 16 fuel |
| `docs/item.png` | Holding the Life Totem in first person |
| `docs/shrine.png` | Asleep totem in a village shrine |
| `docs/shrine_lit.png` | The shrine totem fed and glowing |
| `docs/advancement.png` | First Nom advancement toast |
| `docs/death.png` | Blue death screen |
| `docs/soul-pull.png` | Soul pull respawn at the totem |

`docs/item_render.png` is an offline render of the item model - use it as the
logotype, not as a gameplay screenshot.

## File upload

- **File:** `lifetotem-2.0.0.jar` (build it with `gradlew build`, it lands in
  `build/libs/`; do NOT upload the `-sources` jar)
- **Display name:** LifeTotem 2.0.0 - V2 remake
- **Release type:** Release
- **Game version:** 1.21.11
- **Mod loader:** Fabric
- **Java version:** 21
- **Environment:** Client and Server
- **Required dependency:** Fabric API

### Changelog (paste into the file changelog)

```
V2 - the remake

- Placeable Life Totem hearth block: feed it logs, planks, flowers or crops (max 16 fuel, 5 min per fuel)
- 4 visual tiers (1 / 8 / 12 / 16 fuel) with animated soul textures and a 3D item model
- Aura tiers: Regeneration + Speed, Resistance (8+), Fire Resistance + Night Vision (12+), Absorption + Haste (16)
- Guardian soul-fire on nearby hostiles (slowed at 12+ fuel)
- Life Source badge effect and aura/guardian ring preview while holding the item
- Soul pull on death: returns you to your totem, even across dimensions, for a distance-based fuel cost
- Totem ownership (first feeder binds it), soul bank (XP kept safe on a pull) and multiple totems (click one to set home)
- Village shrines in all 5 village types with a chest of goodies
- Advancement tree, blue death screen, campfire crackle and feeding sounds

Needs Fabric Loader 0.20.1+ and Fabric API 0.141.7+1.21.11 on Minecraft 1.21.11.
```

## After submitting

1. Uploading the file sends the project to CurseForge moderation (minutes to
   ~3 workdays).
2. Make sure the project is **not Unlisted** once approved, or it won't show in
   search / the CurseForge app.
3. Add the project URL to `README.md` (install section, download links, Known
   limitations) and to `docs/modrinth.md`.

> Reminder: HackCraft's required publish step is **Modrinth**. CurseForge is
> great for CurseForge app players, but it doesn't replace the Modrinth upload -
> the same text is ready in `docs/modrinth.md`.

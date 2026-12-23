# Modrinth listing draft (copy/paste when uploading)

Title: LifeTotem

Summary:
A hearth totem that feeds on wood, guards your base with soul-fire, and pulls
your soul home when you die.

Description:
# LifeTotem

A small Fabric mod for Minecraft 1.21.11.

Place the **Life Totem** block and feed it logs, planks, flowers or crops. It
wakes up, glows brighter with every fuel, and protects the area around it:

- Regeneration + Speed aura (12 blocks)
- Resistance at 8+ fuel
- Fire Resistance + Night Vision at 12+
- Absorption + Haste at 16
- Hostile mobs nearby get set on fire (and slowed at high fuel)

It also becomes **your soul anchor**: when you die, it pulls you back to the
totem - even from another dimension - for a fuel cost that grows with distance.
Feed several totems (one per dimension works great) and the one you click
becomes your home target, with the nearest fuelled totem as fallback. After a
pull you get a short shield + regeneration. The totem binds to whoever feeds it
first, keeps your XP safe from a pull (right-click it to take it back), and
holding the item shows its aura range as a particle ring.

You can find a **Life Totem shrine** in villages (with a chest of goodies), and
there is a small advancement tree to follow.

## Crafting (Survival)
4 cobblestone around 1 soul lantern:

```
 .  C  .
 C  S  C
 .  C  .
```

## Requirements
- Minecraft: Java Edition 1.21.11
- Fabric Loader + Fabric API

## Notes
V2 is out: grab `lifetotem-2.0.0.jar` from the GitHub release:
https://github.com/notsponge7/lifetotem/releases/tag/v2
Works in singleplayer and on dedicated servers.
Source: https://github.com/notsponge7/lifetotem

## Upload settings
- Loader: Fabric
- Game version: 1.21.11
- Environment: Client + Server
- License: CC0-1.0
- File: lifetotem-2.0.0.jar (already attached to the GitHub v2 release)
## Gallery
Real in-game screenshots (Minecraft 1.21.11, Fabric): hero, crafting_ingame,
tiers, item, shrine, shrine_lit, advancement, death and soul-pull. See
docs/shotlist.md - the files are in the repo under docs/ (hero.png,
crafting_ingame.png, tiers.png, item.png, shrine.png, shrine_lit.png,
advancement.png, death.png, soul-pull.png). item_render.png is an offline
render of the item model, not an in-game shot.

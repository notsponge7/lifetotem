# LifeTotem

![Build](https://github.com/notsponge7/lifetotem/actions/workflows/build.yml/badge.svg)
[![Release](https://img.shields.io/github/v/release/notsponge7/lifetotem?label=release)](https://github.com/notsponge7/lifetotem/releases/latest)
[![CurseForge](https://img.shields.io/badge/CurseForge-LifeTotem-F16436)](https://www.curseforge.com/minecraft/mc-mods/lifetotem)
![License](https://img.shields.io/github/license/notsponge7/lifetotem)

A small Minecraft **Fabric** mod for **Minecraft 1.21.11** about a hearth totem
that feeds on wood, guards your base, and pulls your soul home when you die.

<p align="center"><img src="docs/hero.png" width="640" alt="Fully fed Life Totem with soul flames and the full aura HUD"></p>

<p align="center">
  <a href="https://github.com/notsponge7/lifetotem/releases/latest"><b>Download v2</b></a>
  &nbsp;·&nbsp; <a href="https://www.curseforge.com/minecraft/mc-mods/lifetotem">CurseForge</a>
  &nbsp;·&nbsp; <a href="#quick-start">Quick start</a>
  &nbsp;·&nbsp; <a href="#install-players">Install</a>
  &nbsp;·&nbsp; <a href="#screenshots">Screenshots</a>
  &nbsp;·&nbsp; <a href="#faq">FAQ</a>
  &nbsp;·&nbsp; <a href="CHANGELOG.md">Changelog</a>
  &nbsp;·&nbsp; <a href="https://github.com/notsponge7/lifetotem/issues">Issues</a>
</p>

**Platform:** Minecraft: Java Edition 1.21.11 / Fabric Loader 0.20.1 /
Fabric API 0.141.7+1.21.11 / Java 21+ / Client + dedicated server
(`environment: *`)

> **Status:** v2 is out - grab it on
> [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lifetotem) or
> `lifetotem-2.0.0.jar` from the
> [latest release](https://github.com/notsponge7/lifetotem/releases/latest).

## Quick start

1. **Craft** a Life Totem (4 cobblestone around 1 soul lantern) or find one in
   a village shrine.
2. **Place it** where you want to come back to. It starts asleep and dark.
3. **Feed it** by right-clicking with logs, planks, flowers, wheat, carrot,
   potato or beetroot. Each item adds 1 fuel (max 16) and wakes it up. The
   first player to feed a totem owns it.
4. **Right-click with an empty hand** to read its fuel and mood. If you've fed
   several totems, clicking one makes it your **home** target.
5. **Die.** The totem pulls you back instead of your bed or world spawn - even
   from another dimension - and keeps your XP safe in its soul bank.

## What it does

### The hearth

- Place the **Life Totem** block - it starts **asleep** and dark.
- Right-click it with fuel: **logs, planks, flowers, wheat, carrot, potato or
  beetroot**. Each one adds 1 fuel (max **16**) and wakes it up.
- It burns 1 fuel every **5 minutes**, so a full totem lasts 80 minutes.
- The more fuel, the brighter it glows - and the more it unlocks:

| Fuel | Aura (12 blocks) | Guardians (5 blocks) |
| ---- | ---------------- | -------------------- |
| 1+   | Regeneration I, Speed I, Life Source badge | hostiles set on fire |
| 8+   | + Resistance I | |
| 12+  | + Fire Resistance, Night Vision | + Slowness |
| 16   | + Absorption I, Haste I | |

- The **Life Source** status effect is your "totem is working" badge - the
  awake totem icon when it's lit, a sleeping icon when it's off.
- Holding the Life Totem item draws the aura range (12 blocks) and the guardian
  range (5 blocks) as particle rings around you.
- The totem also has **4 visual tiers** (1 / 8 / 12 / 16 fuel) with more glowing
  detail and hotter soul light as it fills up.
- Right-click with an empty hand to read its fuel and mood.

### The soul pull

Feeding a totem makes it **your soul anchor**. When you die, it pulls you back
to the totem instead of your bed or world spawn - even across dimensions.

- Costs fuel: **3 base**, **+2 for another dimension**, **+1 per 1000 blocks
  away** (max +3).
- If it's too hungry, it can't pull you, and it tells you how much it needs.
- After a pull you get Absorption II + Regeneration II so you don't instantly
  die again.
- The first player to feed a totem **binds** it: only its owner gets pulled.
  Sneak + empty hand to unbind it again.
- Feed as many totems as you want - each one is remembered. The one you click
  with an empty hand becomes your **home** target; if it's out of fuel (or
  gone) the nearest totem with enough fuel pulls you instead.
- **Soul bank:** on a pull your XP is kept safe in the totem instead of
  scattering on the ground. Right-click it with an empty hand to take it back
  (breaking the totem spills it back out as XP orbs).

### The village shrine

Villages can generate a small **Life Totem shrine**: a stone-brick platform
with a sleeping totem on a soul-sand pedestal, soul lanterns, and a chest with
Old Cravings, soul torches, soul sand, bread or emeralds. It appears in
plains, desert, savanna, snowy and taiga villages.

### Advancements

A small in-game tree: **Life Totem -> A New Hearth -> First Nom ->
Fully Stuffed** and **Soul Retrieval**.

## Crafting

<p align="center"><img src="docs/crafting_ingame.png" width="640" alt="In-game crafting table with 4 cobblestone around 1 soul lantern showing the Life Totem as the result"></p>

```
 .  C  .
 C  S  C
 .  C  .
```

`C` = cobblestone, `S` = soul lantern. 4 cobblestone around 1 soul lantern
makes 1 Life Totem.

You can also find one already placed in a village shrine.

## Screenshots

All of these are **real in-game screenshots** from the mod running on Minecraft
1.21.11 (Fabric, dev client):

<p align="center">
  <img src="docs/tiers.png" width="400" alt="The 4 visual tiers: 1, 8, 12 and 16 fuel"><br>
  <sub><b>4 visual tiers</b> - 1 / 8 / 12 / 16 fuel, getting brighter as it fills</sub>
</p>

<p align="center">
  <img src="docs/item.png" width="400" alt="Holding the Life Totem in first person"><br>
  <sub><b>In hand</b> - holding the Life Totem with its 3D item model</sub>
</p>

<p align="center">
  <img src="docs/shrine.png" width="400" alt="Asleep Life Totem in a village shrine">
  <img src="docs/shrine_lit.png" width="400" alt="The shrine totem fed and glowing"><br>
  <sub><b>Village shrine</b> - asleep (left) and fed to 16 fuel (right)</sub>
</p>

<p align="center">
  <img src="docs/advancement.png" width="400" alt="First Nom advancement toast">
  <img src="docs/death.png" width="400" alt="Blue death screen"><br>
  <sub><b>Advancements and the blue death screen</b></sub>
</p>

<p align="center">
  <img src="docs/soul-pull.png" width="400" alt="Soul pull respawn at the totem"><br>
  <sub><b>Soul pull</b> - respawning at the totem after dying, with XP kept safe</sub>
</p>

<p align="center">
  <img src="docs/item_render.png" width="200" alt="Life Totem 3D item model (offline render of the real model, not an in-game screenshot)"><br>
  <sub><b>The item model</b> - offline render, not an in-game screenshot</sub>
</p>

The last image is an offline render straight from the item model JSON
(`docs/item_render.png`) - not an in-game screenshot. The rest are real
in-game frames grabbed from the client framebuffer (the same thing F2 does);
see [docs/shotlist.md](docs/shotlist.md) for what each one shows.

## Install (players)

**CurseForge:** <https://www.curseforge.com/minecraft/mc-mods/lifetotem> -
install it straight from the CurseForge app (make sure you have Fabric Loader
for 1.21.11 selected). Fabric API is a required dependency and installs with it.

**Manual install:**

1. Install **Fabric Loader** for Minecraft 1.21.11 -
   <https://fabricmc.net/use/installer>
2. Download **Fabric API** `0.141.7+1.21.11` (<https://modrinth.com/mod/fabric-api>)
   and put the jar in your `mods` folder.
3. Download [`lifetotem-2.0.0.jar`](https://github.com/notsponge7/lifetotem/releases/latest)
   and put it in the same `mods` folder.
4. Launch Minecraft with the `fabric-loader-1.21.11` profile.

Works in singleplayer and on dedicated servers.

The `mods` folder lives at:

- Windows: `%appdata%\.minecraft\mods`
- macOS: `~/Library/Application Support/minecraft/mods`
- Linux: `~/.minecraft/mods`

## FAQ

**Do I need Fabric API?**
Yes. Fabric Loader 0.20.1+, Fabric API 0.141.7+1.21.11 and Java 21+ on
Minecraft 1.21.11.

**Does it work on a multiplayer server?**
Yes - it's a client + server mod, so install it on the server and on the
clients. Totems bind to the player who fed them, so other players can't hijack
your anchor.

**How do I change my home totem?**
Feed it, then right-click it with an empty hand. You get a `home totem set`
message. If the home totem is out of fuel or gone, the nearest totem of yours
with enough fuel pulls you instead.

**What does a pull cost?**
3 fuel, +2 if the totem is in another dimension, +1 per 1000 blocks between
where you died and the totem (max +3). If no totem can pay, chat tells you how
much fuel it needed.

**Where did my XP go when I died?**
Into the totem's **soul bank** (up to 100,000 XP points). Right-click the
totem with an empty hand to take it back. If the bank is full, the rest stays
on you, and breaking the totem spills the bank as XP orbs.

**How do I unbind a totem?**
Sneak + empty hand on it (owner only). It clears the owner and removes it from
your soul list so it can be fed again.

**Is there a config file?**
Not yet - aura radius, burn time, soul pull cost and the other numbers are
constants. See [Known limitations](#known-limitations).

## Build from source

**Requirements:** JDK 21 or newer to compile; the Gradle wrapper is included, so
you don't need Gradle installed. Loom 1.19 (this project's build plugin) is
happiest on **JDK 25**.

```bat
gradlew build          :: jar ends up in build/libs/
gradlew runClient      :: launch the game with the mod loaded
gradlew runServer      :: launch a dedicated test server
gradlew genSources     :: decompile Minecraft for easier reading
```

If Gradle can't find the right JDK, point it at one explicitly in your
user-level `~/.gradle/gradle.properties` (not the project file):

```properties
org.gradle.java.home=C:/path/to/your/jdk-25
```

### IntelliJ IDEA

1. **File -> Open** and pick this folder.
2. Trust the project and let the Gradle import finish.
3. The run configurations **Minecraft Client** / **Minecraft Server** appear in the
   run dropdown (generated by Fabric Loom).

### VS Code

The repo includes shared VS Code tasks and extension recommendations
(`.vscode/tasks.json`, `.vscode/extensions.json`). Per-machine Java runtime
paths belong in local `.vscode/settings.json`, which is not tracked - set your
JDK locations there after opening the folder.

1. Open the folder and accept the **"trust this workspace"** prompt.
2. Install the recommended extensions (**Extension Pack for Java** and
   **Gradle for Java**) when VS Code prompts you.
3. `Ctrl+Shift+B` builds. **Terminal -> Run Task** has `Fabric: build`,
   `Fabric: runClient`, `Fabric: runServer`, and `Fabric: genSources`.

If Java support behaves oddly, two language servers may be fighting - disable any
other Java extension for this workspace.

## Project layout

```
src/
  main/java/dev/lifetotem/              LifeTotem, LifeTotemBlock, LifeTotemBlockEntity,
                                        LifeTotemBlockItem, LifeSourceEffect
  main/resources/assets/lifetotem/       block/item models, textures, lang, effect icons
  main/resources/data/lifetotem/         recipe, block loot, shrine template + loot, advancements
  main/resources/data/minecraft/         village house pool overrides (shrine injection)
  main/resources/fabric.mod.json         mod metadata + client mixin config
  client/java/dev/lifetotem/client/      LifeTotemClient, DeathScreenMixin (blue death screen)
docs/                                    screenshots, Modrinth/CurseForge drafts, shot list
.github/workflows/build.yml              CI build
```

## Versions

| Component     | Version         |
| ------------- | --------------- |
| LifeTotem     | 2.0.0           |
| Minecraft     | 1.21.11         |
| Fabric Loader | 0.20.1          |
| Fabric API    | 0.141.7+1.21.11 |
| Loom          | 1.19.7          |
| Java          | 21+ (25 for Gradle) |

## Roadmap

- [ ] Config file for aura radius, burn time, soul pull cost and soul bank cap
- [ ] Choose which totem pulls you from the death screen
- [ ] Modrinth page
- [x] CurseForge page: <https://www.curseforge.com/minecraft/mc-mods/lifetotem>
- [x] Multiple totems with a home target and nearest-fuelled fallback
- [x] Totem ownership and the soul bank

## Known limitations

- No config file yet - aura radius, burn time and soul pull cost are constants.
- The shrine overrides vanilla village house pools (full copies + our element),
  which can conflict with other mods that override the same files.
- Not on Modrinth yet - CurseForge
  (<https://www.curseforge.com/minecraft/mc-mods/lifetotem>) and the GitHub
  release are where to get it for now.

## References

- Fabric documentation: <https://docs.fabricmc.net/develop/>
- Version picker: <https://fabricmc.net/develop/>
- Fabric API: <https://github.com/FabricMC/fabric>

## License

CC0 1.0 Universal - see [LICENSE](LICENSE).

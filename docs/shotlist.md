# Screenshot shot list

All screenshots in `docs/` are real in-game shots from the mod on Minecraft
1.21.11 (Fabric dev client, 1280x720, staged with server commands). `hero.png`,
`tiers.png`, `item.png`, `shrine.png`, `shrine_lit.png`, `advancement.png`,
`death.png`, `soul-pull.png` and `crafting_ingame.png` were captured that way
and copied straight from `run/screenshots/`.

`crafting_ingame.png` shows the crafting table GUI with the recipe filled in
(4 cobblestone around 1 soul lantern -> Life Totem in the result slot).

`item_render.png` is **not** a game screenshot - it is an offline render of the
real item model JSON.

## 1. `hero.png` - the fully fed totem

- **16 fuel** Life Totem (max tier) at dusk, first person, HUD on.
- Shows the soul flames, the burning ring, the full aura HUD (Life Source,
  Regeneration, Speed, Resistance, Fire Resistance, Night Vision, Absorption,
  Haste, plus the 2 absorption hearts) and the lit block model with all glow
  details.

## 2. `tiers.png` - the 4 visual tiers

- Four totems side by side at **1 / 8 / 12 / 16 fuel**, spectator view, HUD
  hidden, particles on minimal so the model details read clearly.
- The glow details, rim lights and top ornaments fill in from left to right.

## 3. `item.png` - the item in hand

- Holding the Life Totem in first person (its dedicated 3D item model) with the
  item name tooltip up, the hotbar icon, the aura HUD and a fed totem in the
  world behind.

## 4. `shrine.png` and `shrine_lit.png` - the village shrine

- The `lifetotem:village/shrine` template placed on a test platform, viewed
  from the open side: oak log pillars with soul lanterns, soul torches, the
  soul sand pedestal with the **asleep** totem and the chest.
- `shrine_lit.png` is the same view after feeding the shrine totem to 16 fuel
  so it wakes up and lights up.

## 5. `advancement.png` - the toast

- The **First Nom** advancement toast ("Advancement Made!") fully slid in,
  with the aura HUD and a fed totem in view.

## 6. `death.png` - the blue death screen

- The mod's blue-tinted death screen ("You Died!", score, Respawn / Title
  Screen buttons) over the dusk platform.

## 7. `soul-pull.png` - the respawn

- The player died after feeding the totem (soul anchor) and got pulled back to
  it: shows the chat lines (`da totem pulled ur soul home.. (-3 fuel)` and the
  **Soul Retrieval** challenge) with the totem and pull particles in view.

## Re-shooting tips

- The aura pulses every 40 ticks and effects last 60 ticks, so the HUD icons
  blink/dim if you shoot just before a pulse - shoot right after one (or with
  `/effect give` if you don't care about the HUD icons).
- `/gamemode spectator` while teleporting to a far spot, or you fall through
  unloaded chunks.
- `run/options.txt`: `overrideWidth:1280` / `overrideHeight:720` gives clean
  1280x720 framebuffer shots with the toast landing fully on screen.
- Screenshots were captured by a temporary dev-only helper (`AutoShot`) that
  was deleted before the commit; it only sent normal server commands and saved
  the framebuffer - no gameplay code was changed for the shots.

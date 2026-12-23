# Changelog

## 2.0.0 - V2 remake (2026-12-23)

### Added

- Placeable **Life Totem** hearth block with a block entity, fuel (max 16) and
  a 5-minute burn per fuel.
- Fuel gauge: item tooltip, right-click readout, and light level that scales
  with fuel.
- **4 visual tiers** (1 / 8 / 12 / 16 fuel) with extra glow detail, animated
  soul textures and a dedicated 3D item model.
- Aura tiers: Regeneration + Speed, then Resistance (8+), Fire Resistance +
  Night Vision (12+), Absorption + Haste (16).
- Guardian effect: nearby hostiles burn, with visible soul beams; they are
  slowed at 12+ fuel.
- **Life Source** status effect (awake/sleeping badge) with tiered particles.
- **Soul pull** on death: returns you to your anchored totem, even across
  dimensions, for a distance-based fuel cost. Post-pull Absorption II +
  Regeneration II.
- **Totem ownership**: the first feeder binds it, only its owner gets soul
  pulled, sneak + empty hand unbinds.
- **Multiple totems**: every totem you feed is saved, clicking one makes it
  your home pull target, and a hungry home falls back to the nearest totem
  with fuel (dead ones get pruned from the list).
- **Soul bank**: the XP you had when a pull saves you is kept in the totem and
  handed back when you right-click it.
- **Aura ring preview**: holding the Life Totem item draws the aura (12) and
  guardian (5) range around you.
- **Village shrine** worldgen in all 5 village types, with a chest of Old
  Cravings, soul torches, soul sand, bread and emeralds.
- **Advancement tree**: Life Totem -> A New Hearth -> First Nom ->
  Fully Stuffed / Soul Retrieval.
- Blue death screen instead of red.
- Campfire crackle ambience, feeding sounds and tier-up effects.

### Changed

- The mod is now built around a block instead of only a held item.
- Crafting is 4 cobblestone around a soul lantern.

### Fixed

- Soul pull now force-loads the anchor chunk, only fires on real deaths, and
  clears a stale anchor if the totem is gone.
- Soul pull fuel cost is measured from where u died, not from ur spawn point
  (it used to undercharge long-distance deaths).
- A corrupt soul anchor string cant break respawning anymore.
- Breakin da totem spills da soul bank as xp orbs instead of losin it, n a
  full bank hands da rest back to u.
- Soul anchor is copied to the respawned player (`copyOnDeath`) and the pull
  reads it from da old player too, so it triggers no matter which respawn
  listener runs first (it used to get lost on respawn).
- Shrine chest loot can no longer roll empty.
- Placed totem no longer culls the ground face below it (`nonOpaque`).
- Life Source flames and sparkles now lick around your feet instead of your
  head, so first person view isn't flooded with huge particles.
- Held Life Totem first-person display no longer cuts off the top of the item.

## V1

- Held Life Totem item: steal life from grass, store charges, cleanse negative
  effects. Crafted from flowers, planks and Old Cravings.

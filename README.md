# SoulProgress

An RPG character progression mod for Minecraft 1.18.2 using Minecraft Forge.

## Requirements
- Minecraft 1.18.2
- Minecraft Forge 40.2.21
- Java 17

## Character progression
- Separate Soul XP counter; vanilla Minecraft experience is not replaced.
- Mob kill reward: 10 Soul XP (the player who lands the killing blow receives it).
- Level requirement: `baseXp + xpPerLevel * currentLevel` (defaults: 100 + 50 × level).
- Every new Soul level grants 5 character attribute points by default.
- Players freely distribute unspent points between Strength, Agility, Endurance, and Intelligence.
- Strength: +1% damage per point.
- Agility: +0.5% movement speed per point.
- Endurance: +1% maximum health per point.
- Intelligence: +5 maximum mana per point.
- Maximum mana: 100 base + 5 per Intelligence point (both values are configurable).
- Mana is saved with player progression and persists after death.
- Mana regenerates naturally; the default is 1 mana per second and can be changed or disabled in the common config.
- The public `PlayerProgress` API exposes `getMana`, `getMaxMana`, `hasMana`, `consumeMana`, and `restoreMana` for compatible mods.
- Press O to open the Character Attributes menu.

## Mana API for other mods
Other Forge mods can depend on SoulProgress and call the public methods in
`com.soulprogress.PlayerProgress` from server-side code:

- `getMana(Player)` and `getMaxMana(Player)` read the current and maximum mana.
- `hasMana(Player, amount)` checks whether the player can afford a skill.
- `consumeMana(Player, amount)` safely spends mana and syncs the HUD.
- `restoreMana(Player, amount)` restores mana up to the maximum and syncs the HUD.

The skill mod should check that SoulProgress is loaded before invoking this API.

## Configuration
The common config controls the XP curve, attribute points, mana base, mana gained per Intelligence point,
mana regeneration per second, hit chance, and critical-hit settings.

## Build locally
```bash
gradle --no-daemon build
```
The JAR will be in build/libs/.

## Build on GitHub
Open Actions, select Build SoulProgress, and download the SoulProgress-1.0.0 artifact from a successful run.

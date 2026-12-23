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
- Intelligence is reserved for future magic mechanics.
- Progress and allocated attributes persist after death.
- Press O to open the Character Attributes menu.

## Configuration
The common config allows changing the XP curve, points awarded per level, and the maximum points invested in each attribute (0 means unlimited).

## Build locally
```bash
gradle --no-daemon build
```
The JAR will be in build/libs/.

## Build on GitHub
Open Actions, select Build SoulProgress, and download the SoulProgress-1.0.0 artifact from a successful run.

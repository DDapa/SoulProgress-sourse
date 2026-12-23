# SoulProgress

An RPG progression mod for Minecraft 1.18.2 using Minecraft Forge.

## Requirements
- Minecraft 1.18.2
- Minecraft Forge 40.2.21
- Java 17

## Current prototype
- Separate Soul XP counter stored in player persistent data.
- Mob kill reward: 10 Soul XP (last-hit player receives the reward).
- Level requirement: baseXp + xpPerLevel * currentLevel (defaults: 100 + 50 × level).
- 5 skill points per level.
- Persistent attributes: Strength, Endurance, Intelligence, Speed.
- Configurable XP curve, points per level, and per-attribute point cap.
- O key opens the initial client-side menu shell.
- GitHub Actions builds the JAR and uploads it as an artifact.

## Build locally
```bash
gradle --version
gradle --no-daemon build
```
The JAR will be in build/libs/.

## Build on GitHub
Open Actions, select Build SoulProgress, and download the SoulProgress-1.0.0 artifact from a successful run.

## Planned next
- Server-authoritative skill allocation packets and functional + buttons.
- Attribute modifiers and client synchronization.
- Configurable per-mob Soul XP rewards.
- Finished RPG menu layout.

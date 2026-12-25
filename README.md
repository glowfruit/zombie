# ZERO HOUR: Infection Protocol (Fabric 26.3)

A survival-horror mod and companion data/resource packs for Minecraft Java 26.3.

## Current package
The build creates:
- `build/libs/zero-hour-*.jar` — Fabric mod
- `build/distributions/ZeroHour_26.3_Complete_Pack.zip` — install bundle
- `build/distributions/ZeroHour_Resource_Pack.zip` — 64×64 texture pack
- `build/distributions/ZeroHour_World_Pack.zip` — world template datapack

## Build
Requires Java 25 and Gradle 9.6:
`gradle build`

## Install
1. Install Fabric Loader for Minecraft 26.3 and Fabric API.
2. Put the mod JAR in `.minecraft/mods`.
3. Put the resource pack ZIP in `.minecraft/resourcepacks` and enable it.
4. Create a new world, open its world folder, and copy the contents of `world-template/datapacks` into `<world>/datapacks`.
5. Run `/reload`, then `/function zombie:setup/start`.

## Scope and world generation
The included starter datapack creates a compact playable safe-house / starter settlement and establishes the 15-city route registry and quest records. The 30,000,000 × 30,000,000 world border is a playable boundary, not a claim that 900 trillion blocks are pre-generated. Terrain and distant regions generate normally as players explore; the included map pack does not pre-render the entire world.

This repository is an actively evolving project. Read `docs/FEATURE_STATUS.md` for implemented vs planned mechanics.

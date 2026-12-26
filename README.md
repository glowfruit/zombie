# ZERO HOUR: Infection Protocol

Target: Minecraft Java 26.4.1 · Fabric Loader 0.20.1+ · Fabric API 0.170.1+26.4.1 · Java 25.

## Build outputs

- `zero-hour-0.2.1.jar`: ZERO HOUR gameplay mod.
- `fabric-api-0.170.1+26.4.1.jar`: required Fabric API library.
- `ZeroHour_Resource_Pack_26.4.1.zip`: 64×64 ZERO HOUR item and infected-zombie textures.
- `ZeroHour_Data_Pack_26.4.1.zip`: functions, quests, recipes and world-generation data.
- `ZeroHour_26.4.1_Base_Pack.zip`: base installation bundle; it intentionally does not contain a generated world.
- `ZeroHour_26.4.1_Complete_Pack.zip`: created by the Windows full-build script after a real world save has been generated and checked.
- `ZERO_HOUR_26.4.1_SAVES_INSTALL.zip`: world save laid out for direct extraction into `.minecraft/saves`.

The GitHub Actions artifact is named `ZERO-HOUR-26.4.1-BASE-PACK-NO-WORLD`. It is a code/resource/data-pack verification artifact, not the final playable world bundle. The large Minecraft save is generated locally by the Windows build script because the earlier hosted world-generation job exhausted its heap.

## Full Windows build

1. Extract the repository source ZIP (not the GitHub Actions artifact).
2. Install Java 25 and Python 3.
3. Run `tools/build_world_windows.bat`.
4. Wait until the console prints `BUILD COMPLETE`. On failure, keep the error text from the console and inspect `build/world-server/` logs.
5. The final bundle is `build/distributions/ZeroHour_26.4.1_Complete_Pack.zip`.

The script compiles the mod and resource/data packs, generates and saves a real Fabric world, validates the compressed `level.dat`, non-empty Overworld region chunks and embedded datapack, then builds and integrity-checks the complete ZIP. It does not claim success based only on the server process closing.

## Install the completed bundle

Extract `ZeroHour_26.4.1_Complete_Pack.zip` once.

1. Copy both JAR files from `mods` into `.minecraft/mods`.
2. Copy `resourcepacks/ZeroHour_Resource_Pack_26.4.1.zip` into `.minecraft/resourcepacks`, then enable it in Options → Resource Packs.
3. Extract `worlds/ZERO_HOUR_26.4.1_SAVES_INSTALL.zip` directly into `.minecraft/saves`.
4. Confirm that this exact file exists: `.minecraft/saves/ZERO_HOUR_Ashfall/level.dat`.
5. Launch Minecraft 26.4.1 with Fabric Loader 0.20.1 or newer and Java 25.

Do not leave the world ZIP itself inside `.minecraft/saves`. Extract it so that `level.dat` is directly inside the `ZERO_HOUR_Ashfall` folder.

## Dawn launcher

Dawn offers profiles both **With Dawn** and **Without Dawn**. For compatibility diagnosis, use a **Without Dawn** Fabric profile first, with Minecraft 26.4.1, Fabric Loader 0.20.1+ and Java 25. The mod's client-only rendering mixins are optional now, so an unsupported rendering injection should not prevent the rest of the mod from loading. This does not prove compatibility with every third-party renderer; a Dawn startup warning still needs its exact text to identify the remaining cause.

## Texture scope and limitations

The current mod registers custom items but no standalone custom block registry. The supplied ZERO HOUR item icons and zombie-family replacement skins are 64×64 PNGs. Vanilla Minecraft block and item textures are not globally replaced by this pack. Do not mistake the existing 64×64 custom-item textures for a complete photorealistic overhaul of every vanilla block and item; that broader texture project is not included yet.

## Gameplay controls

- Left click / hold: fire. Magazine count, fire rate, range, wall collision, damage and durability are server-authoritative.
- R: reload the held firearm from universal ammo in the inventory.
- Right click: aim. Non-sniper firearms use a red-dot reticle; sniper rifles use a 4× sight.
- Right click the city map item to open the route map; press Esc to close it.
- While riding the motorcycle, H toggles the horn and L toggles the headlights. Fuel is consumed while moving.
- The motorcycle is a single-seat, horse-based rideable prototype with a custom visual, not a custom-physics vehicle.

## World scope

The generated region contains 15 hubs, 396 building shells with generated interiors, roads and regional landmarks. The world border is the normal Minecraft world border; only the described playable region is pre-generated. The campaign includes five facility records, five bosses and the staged THE LAST FLIGHT title/radio/sound ending. The ending is not a pre-rendered cinematic.

See `docs/FEATURE_STATUS.md` for implementation and prototype status.

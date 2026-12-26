# ZERO HOUR: Infection Protocol

Minecraft Java **26.4.1** / Fabric Loader 0.20.1 / Fabric API 0.170.1+26.4.1 / Java 25.

## Build outputs
- `zero-hour-0.2.0.jar`: Fabric mod
- `fabric-api-0.170.1+26.4.1.jar`: required Fabric API library (bundled in Complete Pack)
- `ZeroHour_Resource_Pack_26.4.1.zip`: 64×64 item textures and gloomy zombie-family skin replacements
- `ZeroHour_Data_Pack_26.4.1.zip`: datapack only
- `ZERO_HOUR_Ashfall_World_26.4.1.zip`: real Minecraft world save with `level.dat`, region files and the datapack installed
- `ZERO_HOUR_26.4.1_SAVES_INSTALL.zip`: convenience archive whose root contains `ZERO_HOUR_Ashfall/level.dat`
- `ZeroHour_26.4.1_Complete_Pack.zip`: combined install bundle, including both world archives

## Make the world appear in Singleplayer
1. Download the GitHub Actions artifact and extract it once.
2. Find `ZERO_HOUR_26.4.1_SAVES_INSTALL.zip`.
3. Extract that ZIP directly into `.minecraft/saves`.
4. Confirm this exact path exists: `.minecraft/saves/ZERO_HOUR_Ashfall/level.dat`.
5. Install `zero-hour-0.2.0.jar` and `fabric-api-0.170.1+26.4.1.jar` into `.minecraft/mods`.
6. Put `ZeroHour_Resource_Pack_26.4.1.zip` into `.minecraft/resourcepacks`, enable it in Options → Resource Packs, and launch the Fabric 26.4.1 profile.
7. The world should now appear in Singleplayer as **ZERO_HOUR_Ashfall**.

Do not put either world ZIP directly inside `.minecraft/saves`. Minecraft lists folders containing `level.dat`, not ZIP files. The convenience ZIP is intentionally arranged to create the required folder in one extraction.

## Build
Requires Java 25 and Gradle 9.9.4:
`gradle --no-daemon clean build`

The GitHub Actions pipeline starts a temporary Fabric 26.4.1 server, runs the world setup and city-generation functions, saves the world, and verifies the save archive structure before publishing the artifacts.

## Story and ending
- Five facility investigation records reveal the collapse and the final treatment formula. Defeat all five bosses to unlock the last objective.
- Craft and use the final cure, then reach the Airport Metro beacon to trigger the one-time extraction ending, **THE LAST FLIGHT**. The ending is a text/title/sound sequence, not a full cinematic.

## World scope
The world border is 30,000,000 × 30,000,000. Fifteen named city/village hubs (2 villages, 6 small, 4 medium, 3 large) contain 396 accessible buildings with role-based rooms, searchable supplies and furnished rooftops. Streetlights, crossings, planters and benches detail each centre. Regional landmarks include a river bridge, fishing lake and pier, airport runway and wreck, harbor, quarry, farm, forest, chemical spill, rail yard, evacuation square and quarantine gate. This is the complete generated playable region; the full 30-million-block square is not pre-generated.

## In-game controls
- Left click / hold: fire. The server checks magazine ammo, fire rate, range, walls, damage and durability.
- R: reload the current firearm from universal ammo in the inventory. Reload takes time; each firearm has its own magazine capacity.
- Right click: aim (red-dot reticle on regular firearms, 4× scope on sniper rifles).
- Firearms now use low-poly 3D item meshes, per-class muzzle sounds, view recoil/recovery, muzzle flash, casing particles and 8-pellet shotgun spread.
- Right click city map: open the city-route screen. Press Esc to close.
- Use the motorcycle item to spawn/board the bike. Reuse the item to dismount or reboard a nearby parked bike. Fuel is consumed while moving; a fuel can refills it. Press H for the horn and L for headlights. A fuel gauge appears while riding.

See `docs/FEATURE_STATUS.md` for the precise implemented/prototype status. The motorcycle is a horse-based rideable prototype with a custom visual, not a custom physics vehicle. Zombie-system changes are checked by the Java 25 / Fabric 26.4.1 CI build before a new install bundle is published.

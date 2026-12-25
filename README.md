# ZERO HOUR: Infection Protocol

Minecraft Java **26.4.1** / Fabric Loader 0.20.1 / Fabric API 0.170.1+26.4.1 / Java 25.

## Build outputs
- `zero-hour-0.2.0.jar`: Fabric mod
- `fabric-api-0.170.1+26.4.1.jar`: required Fabric API library (bundled in Complete Pack)
- `ZeroHour_Resource_Pack_26.4.1.zip`: 64×64 items and gloomy zombie-family textures
- `ZeroHour_Data_Pack_26.4.1.zip`: datapack only
- `ZERO_HOUR_Ashfall_World_26.4.1.zip`: real Minecraft world save with `level.dat`, region files and the datapack already installed
- `ZeroHour_26.4.1_Complete_Pack.zip`: combined install bundle, including the real save ZIP

## Important: install the actual save
The world ZIP must be extracted. Put the resulting `ZERO_HOUR_Ashfall` folder inside `.minecraft/saves`; the final path must be `.minecraft/saves/ZERO_HOUR_Ashfall/level.dat`. Do not put the ZIP itself into `saves`. The datapack-only ZIP is not a world save and will not appear in the world list.

## Build
Requires Java 25 and Gradle 9.9.4:
`gradle --no-daemon clean build`

The GitHub Actions pipeline then starts a temporary Fabric 26.4.1 server, runs the world setup function, saves the world, and verifies the ZIP structure.

## World scope
The world border is 30,000,000 × 30,000,000. The 15 named city/village hubs, 435 building shells, road connections, river/bridge, mountain outskirt and five story facilities are generated as the first playable region. This does not pre-generate the entire 30-million-block square.

See `docs/FEATURE_STATUS.md` for the exact implementation limits. 

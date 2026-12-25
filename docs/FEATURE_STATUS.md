# ZERO HOUR feature status

## Included in this foundation build
- Minecraft Java 26.3 / Fabric Loader 0.20.1 / Fabric API 0.170.0+26.3 / Java 25 toolchain.
- Registered item identifiers for nine firearm concepts, universal ammunition, survival food, medical and research materials, engineering workbench, engine and motorcycle.
- Build-time generation of original dark 64×64 item textures and modern item model definitions.
- Resource-pack ZIP, world-datapack ZIP, combined installation ZIP and GitHub Actions artifact.
- World setup function with 30,000,000 world border, night/rain atmosphere, disabled vanilla natural mob spawning and a compact starter shelter.
- Datapack tick timer and ten named zombie-family spawn templates.
- Five named boss summon functions and bossbar setup commands.
- Starter research text and city-location register.

## Not implemented yet
- Weapon firing, hit detection, shared ammo consumption, red-dot/4× scope behavior, recoil, reload-free firing, weapon durability and balanced weapon stats.
- Custom 3D gun models, first-person animations, shell ejection and custom firing sounds.
- Ten grotesque zombie entity models/textures, distinct stat/AI/attack/drop logic and custom sounds. Current templates use vanilla zombie-family entities with names; several types are only visual proxies.
- Five unique boss AI phase systems, add waves, arena barriers, sealed doors, reward rooms and health-synchronised boss bars.
- Infection probability, contamination meter, 200-minute progression, suppressant logic, 7-day respawn and infected player replacement.
- Fifteen fully generated cities, dense interiors, loot per building, rural areas, rivers, broken bridges, wrecked vehicles and city-map crafting.
- Cure recipe flow, engineered workbench crafting validation, tower beam, NPC transformation sequence and ending cutscene.
- Motorcycle entity, steering, passenger handling, fuel and speed logic.
- Full replacement soundscape.

The border defines the playable boundary only. Minecraft generates terrain as it is explored; the requested 30-million-square-block region is not pre-generated.

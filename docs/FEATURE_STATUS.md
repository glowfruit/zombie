# ZERO HOUR feature status — Fabric 26.4.1

## Implemented in this build
- Java 25 / Minecraft 26.4.1 / Fabric Loader 0.20.1 / Fabric API 0.170.1+26.4.1 build.
- Nine registered firearm item IDs with generated low-poly 3D meshes and first-/third-person display transforms.
- Server-authoritative firing supports four automatic weapons and five semi-automatic / manual-action weapons; magazines, reload timers and universal reserve ammunition are validated on the server.
- The weapon HUD displays the current magazine, reserve count, fire mode and reload progress. Server updates also drive a brief hit marker.
- Shotguns fire eight separately scattered hitscan pellets per shell. Ray-vs-hitbox intersection selects the nearest target, applies weapon-specific upper-body/headshot multipliers, and stops at solid block collision.
- A short visible tracer line, impact particles, muzzle smoke/flash and brass-coloured casing particles are emitted when firing.
- Client view recoil is weapon-specific, reduced while aiming, and settles back after each shot. Hip-fire spread is wider than optic-aimed fire.
- Right-click aiming uses the SpyglassItem use state. Regular firearms show a red-dot reticle; sniper rifles use a 4× FOV and graduated scope reticle.
- Food values: canned tomatoes 5 hunger/3 saturation, canned meat 8/6, hardtack 2/1 with fast eating, stew 9/10. Bandage heals 2 hearts.
- Empty syringe can be used on a zombie to obtain an infected blood sample. Suppressant pauses contamination but leaves symptoms. Cure item removes infection status/effects.
- Zombie infection: only confirmed damage from a zombie bite adds exposure; each infected subtype has its own infection chance and special bite effect. Infection progresses through four escalating symptom stages and reaches transformation at 200 Minecraft minutes unless suppressed. Suppressant pauses progression for 30 Minecraft minutes but does not remove symptoms; the final cure removes infection.
- Special infected behavior: acid infected use medium-range toxic spit; climbers push up walls when blocked; brutes use a close-range slam; bloaters emit warning spores and burst into toxic clouds on death; howlers call reinforcements; ambushers conceal themselves until players approach. Soldiers and brutes retain armor-based roles.
- Map item with route coordinates and a 3×3 map recipe.
- Datapack-driven zombie encounter templates for ten named types, with distinct vanilla entity bases for some variants.
- Five story bosses: Iron Company Commander, Cultivation Mother, Specimen 00, Agitator and Surgery Supervisor. Each arena activates its boss on entry, shows an arena-local boss bar tied to current HP, and uses a distinct cooldown-based attack pattern. Low-health phases intensify attacks; periodic reinforcements are locally capped. Victory removes arena adds, opens the sealed reward room and grants boss-specific loot.
- The Windows full-build script creates a real Minecraft world save with level.dat, non-empty Overworld region chunks and the datapack in the correct world/datapacks folder. The GitHub Actions artifact is intentionally base-only and does not contain the world save.
- Fifteen settlement/metro hubs (2 villages, 6 small, 4 medium, 3 large) and all 396 generated building shells. Every building now receives role-based room furniture, a searchable supply barrel, a roof safety edge, rooftop service equipment and an antenna; each hub also receives lit corners, pedestrian crossings, planters and benches. Regional landmarks add a Riverbend flood channel and bridge, Lakeside fishing pier, Airport Metro runway and aircraft wreck, Port Garrison harbor, Quarrytown pit, Redfield farm, Pinecrest forest, industrial spill, Dry Creek camp, West Metro rail yard, Central Metro evacuation square and East Metro quarantine gate.
- Build-time 64×64 textures for all registered ZERO HOUR item icons and zombie/husk/drowned/villager-zombie family overrides. The current mod registers no standalone custom blocks, and vanilla block/item textures are not globally replaced.

## Zombie combat and behaviour pass

- Server-side special-infected AI now runs in loaded player areas: climbers gain upward movement when colliding with walls; acid infected perform a visible medium-range toxic spit with a cooldown; brutes use a close-range slam that slows and knocks back; bloaters emit warning spores before their existing toxic death cloud; howlers issue periodic calls while the datapack spawns reinforcements; ambushers reveal themselves near players and re-hide after disengaging; crawlers use a prone movement pose and lunge at close range; groups of common infected gain a horde rush; runners gain a short chase sprint.
- Acid, bloater, climber and howler spawn templates now use distinct head/body equipment silhouettes. Existing runner, brute, soldier and crawler templates retain their class gear and baby/vanilla entity base.
- This pass improves combat behaviours and silhouettes, but it does **not** add custom animated mesh rigs or original recorded sound files. Those remain separate visual/audio work.

## Boss combat and visual pass

- Five bosses now have separate 3D add-on geometry and class-specific poses: the Iron Company Commander (armour plates and medals), Cultivation Mother (swollen body and tendrils), Specimen 00 (growth crest and elongated claws), the Agitator (crown and heraldic collar), and the Surgery Supervisor (surgical mask, chest strap and blade).
- Boss render state carries a second-phase flag and a brief damage-reaction flag. The model adds an enrage stance and a short hit flinch.
- Each boss transitions once at half health into a named second phase with an arena announcement, effects and stronger attack cadence. Phase-two attacks have boss-specific patterns and reinforcements.

## Prototype limitations / not complete
- Bullets remain server-side hitscan traces with visible particle tracers, not physical moving projectile entities. Magazine counts are stored per player and weapon type, not per individual copy of a weapon.
- Firearms use low-poly cuboid 3D item meshes, not detailed skinned weapon rigs. Reload timing and ammunition are visible in the HUD, but there is no articulated hand/weapon reload or inspect animation.
- Recoil is a client view kick with recovery; it is not a full animated weapon/arm rig. Brass casing ejection is currently a short-lived item particle, not a dedicated casing entity/model.
- Weapon classes currently use different vanilla sound events/pitches. Custom-recorded firearm sound assets and layered indoor/outdoor sound attenuation are not complete.
- Ten infected types remain based on vanilla zombie-family entities. Named variants now have client-side pose and body-part scale offsets plus lazily attached 3D details (spiked shoulders, acid tendrils, a bloater belly, climbing/crawling claws, a howler throat sac and an ambusher dorsal ridge) (runner lean, brute shoulders, acid aiming, bloater slump, climber reach, crawler prone, howler call, ambusher hunch) in addition to their server-side special behaviours. Common and elite infected share a population tag; nearby horde waves count tagged entities before spawning and cap the local group at 18. Howlers call one local reinforcement at a time. Original per-variant mesh geometry and final balance tuning remain incomplete.
- Boss bodies still use the vanilla zombie/husk/drowned humanoid rig, but now receive boss-specific 3D geometry, custom poses, second-phase stance and brief hit reactions. Fully independent skeletal rigs and cinematic cutscenes are not included.
- The 396 generated buildings now have accessible interiors with role-based furnishing, supplies and rooftop equipment. Their layouts are procedural variants rather than individually hand-sculpted room plans; the 15 key buildings still carry the most specialized layouts.
- The map is a 15-hub playable region, not a pre-generated 30,000,000 × 30,000,000 city map. The boundary is set to the requested size; unvisited terrain remains vanilla-generated.
- Motorcycle: one rideable motorcycle only. It has a generated low-poly model on a hidden horse mount, speed tuning, fuel that drains only while moving, refuelling cans, speed reduction when empty, parking/reboarding, an H-key horn, L-key headlights with a visible particle beam, and an on-screen fuel gauge. It remains a single-seat horse-based prototype rather than a custom wheel-physics entity.
- Story progression: a first-entry prologue introduces the outbreak and five targets. Five one-time facility logs reveal the cover-up and the cure formula; each boss has a localized entrance warning and arena-specific phase transition, while each victory triggers a secured-area sequence. Five boss-clear flags unlock the final objective. After the final cure is crafted and used, reaching the Airport Metro beacon starts a one-time, four-stage ending (signal confirmation, boarding, takeoff, survivor epilogue) with title cards, radio dialogue, sound and particles.
- Ending presentation is a staged four-part title, radio, sound and particle sequence. It is not a pre-rendered movie/camera animation.
- Original ambient, weapon and zombie sound library is not complete; current weapon sound is a vanilla crossbow sound.


## Current world and building pass
- Fifteen connected settlement/metro hubs contain 396 shell buildings. Every shell receives an accessible two-block entrance, internal ladder shaft, ceiling lighting, multiple role-based furniture clusters, a searchable supply barrel, roof safety railing, rooftop service equipment and an antenna. The city centres receive street lamps, crosswalks, planters and benches.
- Eleven regional landmarks add a river and damaged bridge, fishing lake and pier, runway and aircraft wreck, port basin and container yard, quarry pit, irrigated farm, evergreen forest, chemical spill site, dry creek camp, rail yard, evacuation square and quarantine gate.
- The world-save build is split into four road commands and eighteen interior batches, each flushed to disk during generation, to avoid the previous long-running RCON road command timeout.


## CI verification notes
- Java/Gradle compilation must succeed before a fresh install bundle is published.
- GitHub Actions compiles and verifies the mod, resource pack, datapack and base installation bundle. It does not create the large world save. Run tools/build_world_windows.bat on Windows to create and verify the world, then combine it with the base bundle as ZeroHour_26.4.1_Complete_Pack.zip.
- In-game behavior has not been play-tested by the project owner yet. The build checks are compile/archive/structure checks, not a substitute for the final in-game test.

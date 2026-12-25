# ZERO HOUR feature status — Fabric 26.4.1

## Implemented in this build
- Java 25 / Minecraft 26.4.1 / Fabric Loader 0.20.1 / Fabric API 0.170.1+26.4.1 build.
- Nine registered weapon item IDs. Left-click sends a server-validated firing request; server checks inventory ammo, rate limits, approximate aim ray, damage, range and durability. All weapons consume the same ammo item.
- Right-click aiming uses the native SpyglassItem behavior. Sniper items have higher damage/range and tighter hit cone; exact 4× optics vs red-dot HUD is not yet customized.
- Food values: canned tomatoes 5 hunger/3 saturation, canned meat 8/6, hardtack 2/1 with fast eating, stew 9/10. Bandage heals 2 hearts.
- Empty syringe can be used on a zombie to obtain an infected blood sample. Suppressant pauses contamination but leaves symptoms. Cure item removes infection status/effects.
- Infection prototype: damage taken near zombies increases exposure chance by a random 1–4%; if infected, darkness is repeatedly applied, per-minute nausea/poison chance is checked, contamination increases by one per Minecraft minute. At 200, a named zombie is created and the player is held in spectator mode for seven Minecraft days before return.
- Map item with route coordinates and a 3×3 map recipe.
- Datapack-driven zombie encounter templates for ten named types, with distinct vanilla entity bases for some variants.
- Five story facilities. Entering each arena starts its named boss; simple boss-specific debuffs/teleport patterns and periodic minion waves run. A bedrock-sealed side room opens after the boss entity is gone. Facility rooms contain loot/report chests.
- A real generated Minecraft world save is created in CI with a level.dat, region chunks and datapack already in the correct world/datapacks folder.
- Fifteen settlement/metro hubs (2 villages, 6 small, 4 medium, 3 large), 435 generated building shells with floor slabs/windows/chests, asphalt links, rivers, a broken iron bridge, a rocky ridge and abandoned vehicle props.
- Build-time 64×64 item icons and zombie/husk/drowned/villager-zombie family texture overrides.

## Prototype limitations / not complete
- Guns are hitscan ray checks, not physical projectiles. The client uses SpyglassItem zoom for right-click; the requested red-dot reticle and true 4× sniper scope UI are not implemented separately. The three shotgun pellets/spread pattern is not simulated as a real multi-pellet cone.
- Weapon models are generated 2D inventory icons, not custom animated first-person 3D models; reload/inspect/recoil/shell ejection animations and custom gunshot audio are absent.
- Ten zombies are still mostly named vanilla entities, not ten original 3D mesh/texture/AI packages. Spawn templates are a functional first encounter pass, not final balanced creature behaviors.
- Boss health bars are simple named bars, not yet synchronized to actual remaining HP. Boss encounters use the vanilla zombie/husk/drowned entities with potion effects; attack patterns are intentionally lightweight prototypes.
- Generated buildings have exterior shells, repeated floor plates, glass windows and loot containers. They are not fully furnished interiors and every chest is not yet matched to a detailed shop/room-specific loot table.
- The map is a 15-hub playable region, not a pre-generated 30,000,000 × 30,000,000 city map. The boundary is set to the requested size; unvisited terrain remains vanilla-generated.
- The motorcycle item and recipes exist, but the two-seat vehicle entity, fuel use, speed control and passenger interactions are not implemented.
- There is no full cure-tower beam/cinematic ending yet. The cure can be crafted and used directly.
- Original ambient, weapon and zombie sound library is not complete; current weapon sound is a vanilla crossbow sound.

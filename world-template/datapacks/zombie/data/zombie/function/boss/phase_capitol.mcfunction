tag @s add zh_phase_two
effect give @s minecraft:strength 999999 2 true
effect give @s minecraft:speed 999999 1 true
effect give @s minecraft:resistance 999999 0 true
bossbar set zombie:capitol name {"text":"선동자 — 군중 폭동","color":"gold","bold":true}
particle minecraft:sonic_boom ~ ~1 ~ 1.0 0.5 1.0 0 2 force
playsound minecraft:entity.evoker.prepare_summon hostile @a[distance=..32] ~ ~ ~ 1.4 0.6
title @a[distance=..32] title {"text":"PHASE II","color":"gold","bold":true}
title @a[distance=..32] subtitle {"text":"군중 폭동","color":"yellow"}

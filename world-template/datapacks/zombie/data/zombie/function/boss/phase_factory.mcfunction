tag @s add zh_phase_two
effect give @s minecraft:strength 999999 2 true
effect give @s minecraft:resistance 999999 1 true
effect give @s minecraft:speed 999999 0 true
bossbar set zombie:factory name {"text":"배양 모체 — 폭주","color":"dark_purple","bold":true}
particle minecraft:large_smoke ~ ~1 ~ 1.8 1.1 1.8 0.05 90 force
playsound minecraft:entity.warden.roar hostile @a[distance=..32] ~ ~ ~ 1.2 0.7
title @a[distance=..32] title {"text":"PHASE II","color":"dark_purple","bold":true}
title @a[distance=..32] subtitle {"text":"변이 폭주","color":"light_purple"}

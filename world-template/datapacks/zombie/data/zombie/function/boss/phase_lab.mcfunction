tag @s add zh_phase_two
effect give @s minecraft:speed 999999 3 true
effect give @s minecraft:strength 999999 1 true
effect give @s minecraft:jump_boost 999999 2 true
bossbar set zombie:lab name {"text":"실험체 00 — 봉인 해제","color":"dark_purple","bold":true}
particle minecraft:reverse_portal ~ ~1 ~ 1.3 1.1 1.3 0.03 90 force
playsound minecraft:entity.enderman.scream hostile @a[distance=..32] ~ ~ ~ 1.2 0.6
title @a[distance=..32] title {"text":"PHASE II","color":"dark_purple","bold":true}
title @a[distance=..32] subtitle {"text":"봉인 해제","color":"light_purple"}

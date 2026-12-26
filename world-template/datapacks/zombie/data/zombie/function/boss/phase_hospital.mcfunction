tag @s add zh_phase_two
effect give @s minecraft:speed 999999 3 true
effect give @s minecraft:strength 999999 3 true
effect give @s minecraft:resistance 999999 1 true
bossbar set zombie:hospital name {"text":"수술 감독관 — 응급 절개","color":"red","bold":true}
particle minecraft:poof ~ ~1 ~ 1.2 0.7 1.2 0.05 64 force
playsound minecraft:entity.ravager.roar hostile @a[distance=..32] ~ ~ ~ 1.4 0.75
title @a[distance=..32] title {"text":"PHASE II","color":"red","bold":true}
title @a[distance=..32] subtitle {"text":"응급 절개","color":"dark_red"}

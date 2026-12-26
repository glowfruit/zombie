tag @s add zh_phase_two
effect give @s minecraft:strength 999999 2 true
effect give @s minecraft:speed 999999 1 true
effect give @s minecraft:resistance 999999 1 true
bossbar set zombie:army name {"text":"철갑 중대장 — 최후의 저항","color":"dark_red","bold":true}
particle minecraft:explosion_emitter ~ ~1 ~ 1.3 0.5 1.3 0 3 force
playsound minecraft:entity.warden.roar hostile @a[distance=..32] ~ ~ ~ 1.3 0.55
title @a[distance=..32] title {"text":"PHASE II","color":"dark_red","bold":true}
title @a[distance=..32] subtitle {"text":"최후의 저항","color":"red"}

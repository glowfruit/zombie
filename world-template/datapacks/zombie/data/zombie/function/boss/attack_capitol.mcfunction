scoreboard players set #capitol_cd zh_clock 120
playsound minecraft:entity.evoker.prepare_summon hostile @a[distance=..30] ~ ~ ~ 1 0.7
particle minecraft:sonic_boom ~ ~1 ~ 0.7 0.2 0.7 0 1 force
damage @a[distance=..13,gamemode=survival] 4 minecraft:magic by @s
effect give @a[distance=..16,gamemode=survival] minecraft:levitation 2 0 true
effect give @a[distance=..16,gamemode=survival] minecraft:weakness 4 0 true
execute unless entity @e[tag=zh_boss_add,distance=..18,limit=1] run summon minecraft:zombie ~2 ~ ~2 {CustomName:'{"text":"광신 감염자","color":"red"}',Tags:["zh_boss_add"],PersistenceRequired:1b}

scoreboard players set #capitol_cd zh_clock 120
execute if entity @s[tag=zh_phase_two] run scoreboard players set #capitol_cd zh_clock 80
playsound minecraft:entity.evoker.prepare_summon hostile @a[distance=..30] ~ ~ ~ 1 0.7
particle minecraft:sonic_boom ~ ~1 ~ 0.7 0.2 0.7 0 1 force
execute as @a[distance=..13,gamemode=survival] at @s run damage @s 4 minecraft:magic by @e[tag=zh_boss_capitol,limit=1]
effect give @a[distance=..16,gamemode=survival] minecraft:levitation 2 0 true
effect give @a[distance=..16,gamemode=survival] minecraft:weakness 4 0 true
execute unless entity @e[tag=zh_boss_add,distance=..18,limit=1] run summon minecraft:zombie ~2 ~ ~2 {CustomName:'{"text":"광신 감염자","color":"red"}',Tags:["zh_boss_add"],PersistenceRequired:1b}

execute if entity @s[tag=zh_phase_two] run particle minecraft:sonic_boom ~ ~1 ~ 1.1 0.25 1.1 0 2 force
execute if entity @s[tag=zh_phase_two] as @a[distance=..17,gamemode=survival] at @s run damage @s 5 minecraft:magic by @e[tag=zh_boss_capitol,limit=1]
execute if entity @s[tag=zh_phase_two] run effect give @a[distance=..17,gamemode=survival] minecraft:weakness 5 1 true
execute if entity @s[tag=zh_phase_two] unless entity @e[tag=zh_capitol_zealot,distance=..20,limit=1] run summon minecraft:zombie ~-2 ~ ~2 {CustomName:'{"text":"광신 수호자","color":"red"}',Tags:["zh_boss_add","zh_capitol_zealot"],PersistenceRequired:1b}

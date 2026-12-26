scoreboard players set #hospital_cd zh_clock 130
execute if entity @s[tag=zh_phase_two] run scoreboard players set #hospital_cd zh_clock 88
playsound minecraft:entity.ravager.roar hostile @a[distance=..22] ~ ~ ~ 1 0.8
particle minecraft:poof ~ ~1 ~ 0.9 0.5 0.9 0.04 35 force
execute as @a[distance=..7,gamemode=survival] at @s run damage @s 5 minecraft:mob_attack by @e[tag=zh_boss_hospital,limit=1]
effect give @a[distance=..7,gamemode=survival] minecraft:wither 4 0 true
effect give @a[distance=..9,gamemode=survival] minecraft:slowness 3 1 true
execute if score #hospital_hp zh_clock matches ..26 run effect give @s minecraft:instant_health 1 1 true

execute if entity @s[tag=zh_phase_two] run particle minecraft:poof ~ ~1 ~ 1.2 0.6 1.2 0.05 48 force
execute if entity @s[tag=zh_phase_two] as @a[distance=..10,gamemode=survival] at @s run damage @s 6 minecraft:mob_attack by @e[tag=zh_boss_hospital,limit=1]
execute if entity @s[tag=zh_phase_two] run effect give @a[distance=..10,gamemode=survival] minecraft:wither 5 1 true
execute if entity @s[tag=zh_phase_two] run effect give @s minecraft:resistance 3 1 true

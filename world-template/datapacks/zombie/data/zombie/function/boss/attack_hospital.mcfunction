scoreboard players set #hospital_cd zh_clock 130
playsound minecraft:entity.ravager.roar hostile @a[distance=..22] ~ ~ ~ 1 0.8
particle minecraft:effect ~ ~1 ~ 0.9 0.5 0.9 0.04 35 force
damage @a[distance=..7,gamemode=survival] 5 minecraft:mob_attack by @s
effect give @a[distance=..7,gamemode=survival] minecraft:wither 4 0 true
effect give @a[distance=..9,gamemode=survival] minecraft:slowness 3 1 true
execute if score #hospital_hp zh_clock matches ..26 run effect give @s minecraft:instant_health 1 1 true

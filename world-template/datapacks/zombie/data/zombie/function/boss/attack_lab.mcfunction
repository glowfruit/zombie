scoreboard players set #lab_cd zh_clock 110
execute if entity @s[tag=zh_phase_two] run scoreboard players set #lab_cd zh_clock 76
playsound minecraft:entity.enderman.teleport hostile @a[distance=..30] ~ ~ ~ 1 0.7
tp @s @p[distance=..28,gamemode=survival,sort=nearest,limit=1]
spreadplayers ~ ~ 2 5 false @s
particle minecraft:reverse_portal ~ ~1 ~ 0.8 0.8 0.8 0.02 60 force
effect give @p[distance=..7,gamemode=survival,sort=nearest,limit=1] minecraft:darkness 3 0 true
effect give @p[distance=..7,gamemode=survival,sort=nearest,limit=1] minecraft:weakness 4 1 true
execute if score #lab_hp zh_clock matches ..26 run effect give @s minecraft:invisibility 3 0 true

execute if entity @s[tag=zh_phase_two] run particle minecraft:reverse_portal ~ ~1 ~ 1.2 1.0 1.2 0.03 90 force
execute if entity @s[tag=zh_phase_two] run effect give @a[distance=..12,gamemode=survival] minecraft:darkness 4 0 true
execute if entity @s[tag=zh_phase_two] unless entity @e[tag=zh_lab_clone_a,distance=..16,limit=1] run summon minecraft:husk ~3 ~ ~2 {CustomName:'{"text":"불안정한 복제체","color":"dark_purple"}',Tags:["zh_boss_add","zh_lab_clone_a"],PersistenceRequired:1b}
execute if entity @s[tag=zh_phase_two] unless entity @e[tag=zh_lab_clone_b,distance=..16,limit=1] run summon minecraft:husk ~-3 ~ ~-2 {CustomName:'{"text":"불안정한 복제체","color":"dark_purple"}',Tags:["zh_boss_add","zh_lab_clone_b"],PersistenceRequired:1b}

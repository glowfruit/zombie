scoreboard players set #factory_cd zh_clock 140
execute if entity @s[tag=zh_phase_two] run scoreboard players set #factory_cd zh_clock 95
playsound minecraft:entity.slime.squish hostile @a[distance=..24] ~ ~ ~ 1 0.55
particle minecraft:large_smoke ~ ~1 ~ 1.5 0.7 1.5 0.03 55 force
execute as @a[distance=..10,gamemode=survival] at @s run damage @s 3 minecraft:magic by @e[tag=zh_boss_factory,limit=1]
effect give @a[distance=..12,gamemode=survival] minecraft:poison 5 1 true
effect give @a[distance=..12,gamemode=survival] minecraft:nausea 4 0 true
execute unless entity @e[tag=zh_boss_add,distance=..16,limit=1] run summon minecraft:zombie ~2 ~ ~2 {IsBaby:1b,Tags:["zh_boss_add"],PersistenceRequired:1b}
execute if score #factory_hp zh_clock matches ..40 run effect give @s minecraft:resistance 4 1 true

execute if entity @s[tag=zh_phase_two] run particle minecraft:large_smoke ~ ~1 ~ 2.2 0.9 2.2 0.04 80 force
execute if entity @s[tag=zh_phase_two] as @a[distance=..13,gamemode=survival] at @s run damage @s 4 minecraft:magic by @e[tag=zh_boss_factory,limit=1]
execute if entity @s[tag=zh_phase_two] run effect give @a[distance=..13,gamemode=survival] minecraft:poison 6 1 true
execute if entity @s[tag=zh_phase_two] unless entity @e[tag=zh_factory_spawn,distance=..18,limit=1] run summon minecraft:zombie ~3 ~ ~-2 {IsBaby:1b,Tags:["zh_boss_add","zh_factory_spawn"],PersistenceRequired:1b}

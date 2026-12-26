scoreboard players set #factory_cd zh_clock 140
playsound minecraft:entity.slime.squish hostile @a[distance=..24] ~ ~ ~ 1 0.55
particle minecraft:large_smoke ~ ~1 ~ 1.5 0.7 1.5 0.03 55 force
damage @a[distance=..10,gamemode=survival] 3 minecraft:magic by @s
effect give @a[distance=..12,gamemode=survival] minecraft:poison 5 1 true
effect give @a[distance=..12,gamemode=survival] minecraft:nausea 4 0 true
execute unless entity @e[tag=zh_boss_add,distance=..16,limit=1] run summon minecraft:zombie ~2 ~ ~2 {IsBaby:1b,Tags:["zh_boss_add"],PersistenceRequired:1b}
execute if score #factory_hp zh_clock matches ..40 run effect give @s minecraft:resistance 4 1 true

scoreboard players add #bossclock zh_clock 1
execute if score #bossclock zh_clock matches 600.. run function zombie:boss/add_wave
execute if score #army zh_quest matches 0 as @a[x=-4470,y=63,z=-2470,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/army
execute if score #factory zh_quest matches 0 as @a[x=2530,y=63,z=6030,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/factory
execute if score #lab zh_quest matches 0 as @a[x=-470,y=63,z=-7470,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/lab
execute if score #capitol zh_quest matches 0 as @a[x=130,y=63,z=130,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/capitol
execute if score #hospital zh_quest matches 0 as @a[x=6030,y=63,z=130,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/hospital
execute as @e[tag=zh_boss_army,limit=1] store result bossbar zombie:army value run data get entity @s Health 1
execute as @e[tag=zh_boss_factory,limit=1] store result bossbar zombie:factory value run data get entity @s Health 1
execute as @e[tag=zh_boss_lab,limit=1] store result bossbar zombie:lab value run data get entity @s Health 1
execute as @e[tag=zh_boss_capitol,limit=1] store result bossbar zombie:capitol value run data get entity @s Health 1
execute as @e[tag=zh_boss_hospital,limit=1] store result bossbar zombie:hospital value run data get entity @s Health 1
execute if score #army zh_quest matches 1 unless entity @e[tag=zh_boss_army] run function zombie:boss/unlock_army
execute if score #factory zh_quest matches 1 unless entity @e[tag=zh_boss_factory] run function zombie:boss/unlock_factory
execute if score #lab zh_quest matches 1 unless entity @e[tag=zh_boss_lab] run function zombie:boss/unlock_lab
execute if score #capitol zh_quest matches 1 unless entity @e[tag=zh_boss_capitol] run function zombie:boss/unlock_capitol
execute if score #hospital zh_quest matches 1 unless entity @e[tag=zh_boss_hospital] run function zombie:boss/unlock_hospital
execute as @e[tag=zh_boss_army] at @s if entity @p[distance=..5] run effect give @p[distance=..5,sort=nearest,limit=1] minecraft:slowness 2 1 true
execute as @e[tag=zh_boss_factory] at @s if entity @p[distance=..12] run effect give @p[distance=..12,sort=nearest,limit=1] minecraft:poison 2 0 true
execute as @e[tag=zh_boss_lab] at @s if entity @p[distance=..30] run tp @s @p[distance=..30,sort=nearest,limit=1]
execute as @e[tag=zh_boss_capitol] at @s if entity @p[distance=..16] run effect give @p[distance=..16,sort=nearest,limit=1] minecraft:levitation 1 1 true
execute as @e[tag=zh_boss_hospital] at @s if entity @p[distance=..5] run effect give @p[distance=..5,sort=nearest,limit=1] minecraft:wither 2 0 true

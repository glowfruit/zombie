scoreboard players add #bossclock zh_clock 1
scoreboard players add #army_cd zh_clock 0
scoreboard players add #factory_cd zh_clock 0
scoreboard players add #lab_cd zh_clock 0
scoreboard players add #capitol_cd zh_clock 0
scoreboard players add #hospital_cd zh_clock 0
execute if score #bossclock zh_clock matches 600.. if entity @e[tag=zh_boss] run function zombie:boss/add_wave
execute if score #bossclock zh_clock matches 600.. run scoreboard players set #bossclock zh_clock 0

execute if score #army_cd zh_clock matches 1.. run scoreboard players remove #army_cd zh_clock 1
execute if score #factory_cd zh_clock matches 1.. run scoreboard players remove #factory_cd zh_clock 1
execute if score #lab_cd zh_clock matches 1.. run scoreboard players remove #lab_cd zh_clock 1
execute if score #capitol_cd zh_clock matches 1.. run scoreboard players remove #capitol_cd zh_clock 1
execute if score #hospital_cd zh_clock matches 1.. run scoreboard players remove #hospital_cd zh_clock 1

execute if score #army zh_quest matches 0 as @a[x=-4470,y=63,z=-2470,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/army
execute if score #factory zh_quest matches 0 as @a[x=2530,y=63,z=6030,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/factory
execute if score #lab zh_quest matches 0 as @a[x=-470,y=63,z=-7470,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/lab
execute if score #capitol zh_quest matches 0 as @a[x=130,y=63,z=130,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/capitol
execute if score #hospital zh_quest matches 0 as @a[x=6030,y=63,z=130,dx=40,dy=24,dz=40,limit=1] run function zombie:boss/hospital

execute if score #army zh_quest matches 1 run bossbar set zombie:army players @a[x=-4470,y=63,z=-2470,dx=40,dy=24,dz=40]
execute if score #factory zh_quest matches 1 run bossbar set zombie:factory players @a[x=2530,y=63,z=6030,dx=40,dy=24,dz=40]
execute if score #lab zh_quest matches 1 run bossbar set zombie:lab players @a[x=-470,y=63,z=-7470,dx=40,dy=24,dz=40]
execute if score #capitol zh_quest matches 1 run bossbar set zombie:capitol players @a[x=130,y=63,z=130,dx=40,dy=24,dz=40]
execute if score #hospital zh_quest matches 1 run bossbar set zombie:hospital players @a[x=6030,y=63,z=130,dx=40,dy=24,dz=40]

execute as @e[tag=zh_boss_army,limit=1] store result bossbar zombie:army value run data get entity @s Health 1
execute as @e[tag=zh_boss_factory,limit=1] store result bossbar zombie:factory value run data get entity @s Health 1
execute as @e[tag=zh_boss_lab,limit=1] store result bossbar zombie:lab value run data get entity @s Health 1
execute as @e[tag=zh_boss_capitol,limit=1] store result bossbar zombie:capitol value run data get entity @s Health 1
execute as @e[tag=zh_boss_hospital,limit=1] store result bossbar zombie:hospital value run data get entity @s Health 1

execute as @e[tag=zh_boss_army,limit=1] store result score #army_hp zh_clock run data get entity @s Health 1
execute as @e[tag=zh_boss_factory,limit=1] store result score #factory_hp zh_clock run data get entity @s Health 1
execute as @e[tag=zh_boss_lab,limit=1] store result score #lab_hp zh_clock run data get entity @s Health 1
execute as @e[tag=zh_boss_capitol,limit=1] store result score #capitol_hp zh_clock run data get entity @s Health 1
execute as @e[tag=zh_boss_hospital,limit=1] store result score #hospital_hp zh_clock run data get entity @s Health 1
execute as @e[tag=zh_boss_army,tag=!zh_phase_two,limit=1] if score #army_hp zh_clock matches ..30 run function zombie:boss/phase_army
execute as @e[tag=zh_boss_factory,tag=!zh_phase_two,limit=1] if score #factory_hp zh_clock matches ..40 run function zombie:boss/phase_factory
execute as @e[tag=zh_boss_lab,tag=!zh_phase_two,limit=1] if score #lab_hp zh_clock matches ..26 run function zombie:boss/phase_lab
execute as @e[tag=zh_boss_capitol,tag=!zh_phase_two,limit=1] if score #capitol_hp zh_clock matches ..30 run function zombie:boss/phase_capitol
execute as @e[tag=zh_boss_hospital,tag=!zh_phase_two,limit=1] if score #hospital_hp zh_clock matches ..26 run function zombie:boss/phase_hospital

execute if score #army zh_quest matches 1 unless entity @e[tag=zh_boss_army] run function zombie:boss/unlock_army
execute if score #factory zh_quest matches 1 unless entity @e[tag=zh_boss_factory] run function zombie:boss/unlock_factory
execute if score #lab zh_quest matches 1 unless entity @e[tag=zh_boss_lab] run function zombie:boss/unlock_lab
execute if score #capitol zh_quest matches 1 unless entity @e[tag=zh_boss_capitol] run function zombie:boss/unlock_capitol
execute if score #hospital zh_quest matches 1 unless entity @e[tag=zh_boss_hospital] run function zombie:boss/unlock_hospital

execute as @e[tag=zh_boss_army,limit=1] at @s if entity @p[distance=..7,gamemode=survival] if score #army_cd zh_clock matches 0 run function zombie:boss/attack_army
execute as @e[tag=zh_boss_factory,limit=1] at @s if entity @p[distance=..12,gamemode=survival] if score #factory_cd zh_clock matches 0 run function zombie:boss/attack_factory
execute as @e[tag=zh_boss_lab,limit=1] at @s if entity @p[distance=..28,gamemode=survival] if score #lab_cd zh_clock matches 0 run function zombie:boss/attack_lab
execute as @e[tag=zh_boss_capitol,limit=1] at @s if entity @p[distance=..16,gamemode=survival] if score #capitol_cd zh_clock matches 0 run function zombie:boss/attack_capitol
execute as @e[tag=zh_boss_hospital,limit=1] at @s if entity @p[distance=..7,gamemode=survival] if score #hospital_cd zh_clock matches 0 run function zombie:boss/attack_hospital

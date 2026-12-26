scoreboard players set #army_cd zh_clock 100
execute if entity @s[tag=zh_phase_two] run scoreboard players set #army_cd zh_clock 72
playsound minecraft:entity.iron_golem.attack master @a[distance=..18] ~ ~ ~ 1 0.65
particle minecraft:explosion_emitter ~ ~1 ~ 0.8 0.2 0.8 0 1 force
execute as @a[distance=..6,gamemode=survival] at @s run damage @s 6 minecraft:mob_attack by @e[tag=zh_boss_army,limit=1]
effect give @a[distance=..8,gamemode=survival] minecraft:slowness 2 1 true
execute if score #army_hp zh_clock matches ..30 as @a[distance=..9,gamemode=survival] at @s run damage @s 3 minecraft:mob_attack by @e[tag=zh_boss_army,limit=1]
execute if score #army_hp zh_clock matches ..30 run particle minecraft:explosion_emitter ~ ~1 ~ 1.2 0.25 1.2 0 2 force

execute if entity @s[tag=zh_phase_two] run particle minecraft:explosion_emitter ~ ~0.4 ~ 1.8 0.25 1.8 0 2 force
execute if entity @s[tag=zh_phase_two] as @a[distance=..9,gamemode=survival] at @s run damage @s 4 minecraft:mob_attack by @e[tag=zh_boss_army,limit=1]
execute if entity @s[tag=zh_phase_two] run effect give @a[distance=..9,gamemode=survival] minecraft:slowness 2 1 true
execute if entity @s[tag=zh_phase_two] unless entity @e[tag=zh_army_guard,distance=..16,limit=1] run summon minecraft:zombie ~2 ~ ~2 {CustomName:'{"text":"최후의 호위병","color":"dark_red"}',Tags:["zh_boss_add","zh_army_guard"],PersistenceRequired:1b}

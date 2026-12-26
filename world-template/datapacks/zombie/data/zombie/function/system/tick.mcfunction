scoreboard players add #spawn zh_clock 1
execute if score #spawn zh_clock matches 1200.. run function zombie:system/spawn_wave
execute if score #spawn zh_clock matches 1200.. run scoreboard players set #spawn zh_clock 0
function zombie:boss/tick
scoreboard players add #howlerclock zh_clock 1
execute if score #howlerclock zh_clock matches 200.. as @e[tag=zh_howler] at @s if entity @p[distance=..18] unless entity @e[tag=zh_howler_add,distance=..24] run summon minecraft:zombie ~2 ~ ~2 {CustomName:'{"text":"울부짖음에 이끌린 감염자","color":"dark_red"}',Tags:["zh_howler_add","zh_infected_mob"],PersistenceRequired:1b}
execute if score #howlerclock zh_clock matches 200.. run scoreboard players set #howlerclock zh_clock 0
function zombie:story/tick

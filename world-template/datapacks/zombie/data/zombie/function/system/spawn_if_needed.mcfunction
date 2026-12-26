scoreboard players set #near zh_clock 0
execute as @e[tag=zh_infected_mob,distance=..48] run scoreboard players add #near zh_clock 1
execute if score #near zh_clock matches ..17 run function zombie:system/spawn_one

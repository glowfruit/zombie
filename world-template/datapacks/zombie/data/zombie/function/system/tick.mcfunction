scoreboard players add #spawn zh_clock 1
execute if score #spawn zh_clock matches 1200.. run function zombie:system/spawn_wave
execute if score #spawn zh_clock matches 1200.. run scoreboard players set #spawn zh_clock 0
function zombie:boss/tick

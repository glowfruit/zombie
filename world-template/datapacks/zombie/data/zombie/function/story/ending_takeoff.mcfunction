title @s times 8 45 20
title @s title {"text":"THE LAST FLIGHT","color":"gold","bold":true}
title @s subtitle {"text":"ASHFALL — EVACUATION","color":"white"}
playsound minecraft:entity.ender_dragon.flap master @s ~ ~ ~ 1 0.75
particle minecraft:firework ~ ~2 ~ 1 0.4 1 0.02 36
tellraw @s {"text":"[관제탑] 엔진 출력 정상. 수송기가 활주로를 벗어났다.","color":"gold"}

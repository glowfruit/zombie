title @s times 8 35 12
title @s title {"text":"SIGNAL CONFIRMED","color":"green","bold":true}
title @s subtitle {"text":"구조기가 접근 중이다","color":"white"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 1 1.2
particle minecraft:happy_villager ~ ~2 ~ 0.5 0.6 0.5 0.1 18
tellraw @s {"text":"[관제탑] 비콘 신호 수신. 활주로에 접근하는 수송기를 확인했다.","color":"green"}

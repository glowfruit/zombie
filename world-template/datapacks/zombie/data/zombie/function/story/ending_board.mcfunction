title @s times 8 35 12
title @s title {"text":"BOARDING","color":"gold","bold":true}
title @s subtitle {"text":"최종 탑승 절차 진행","color":"white"}
playsound minecraft:block.iron_door.open master @s ~ ~ ~ 0.9 1
particle minecraft:cloud ~ ~1 ~ 0.7 0.2 0.7 0.04 20
tellraw @s {"text":"[구조 사령부] 치료제 확인 완료. 탑승 구역으로 이동하라. 이륙까지 남은 시간이 얼마 없다.","color":"gold"}

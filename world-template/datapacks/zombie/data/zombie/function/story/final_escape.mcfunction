tag @s add zh_ending_complete
tag @s add zh_ending_sequence
scoreboard players set @s zh_story 0
title @s times 15 70 20
title @s title {"text":"EVACUATION LOCKED","color":"gold","bold":true}
title @s subtitle {"text":"신호가 확인되었다. 수송기가 응답한다.","color":"white"}
playsound minecraft:block.beacon.activate master @s ~ ~ ~ 1 0.8
tellraw @s {"text":"[구조 사령부] 치료 확인. 생존자 신호를 포착했다. 활주로를 확보하고 이륙 절차를 시작한다.","color":"gold"}

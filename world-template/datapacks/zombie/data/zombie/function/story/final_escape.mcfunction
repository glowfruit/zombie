tag @s add zh_ending_complete
title @s times 20 100 40
title @s title {"text":"ZERO HOUR","color":"gold","bold":true}
title @s subtitle {"text":"ASHFALL — EVACUATION COMPLETE","color":"white"}
playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 1
tellraw @s {"text":"[구조 사령부] 치료 확인 완료. 생존자 명단에 등록되었다. 수송기가 이륙한다. 오늘은 살아남았다.","color":"gold"}
tellraw @s {"text":"ENDING 01 — THE LAST FLIGHT","color":"dark_red","bold":true}

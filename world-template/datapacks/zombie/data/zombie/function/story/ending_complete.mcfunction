tag @s remove zh_ending_sequence
scoreboard players set @s zh_story 0
title @s times 10 120 30
title @s title {"text":"SURVIVOR","color":"green","bold":true}
title @s subtitle {"text":"오늘은 살아남았다.","color":"white"}
playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 1
tellraw @s {"text":"ENDING 01 — THE LAST FLIGHT","color":"dark_red","bold":true}
tellraw @s {"text":"하늘 아래 도시는 아직 무너져 있다. 하지만 치료제와 생존 기록은 세상 밖으로 나갔다.","color":"gray"}

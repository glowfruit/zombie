tag @s add zh_record_army
title @s times 10 55 20
title @s title {"text":"MILITARY LOG 09","color":"dark_red","bold":true}
title @s subtitle {"text":"봉쇄 명령의 진실","color":"gray"}
playsound minecraft:block.note_block.bell master @s ~ ~ ~ 0.8 0.7
tellraw @s {"text":"[군사기지 / 작전일지 09] 도시 봉쇄는 구조 작전이 아니었다. 감염 구역을 지도에서 지우고, 생존자 통신을 차단하라는 명령이 내려왔다.","color":"gray"}
tellraw @s {"text":"[작전일지] 중대장은 마지막 수송대를 지키다 감염되었다. 그의 보급창고에는 아직 무기와 탄약이 남아 있다.","color":"dark_red"}
tellraw @s {"text":"기록 수집 1/5 — 군사기지 지휘망이 아직 작동하고 있다.","color":"gold"}

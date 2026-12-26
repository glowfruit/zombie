tag @s add zh_record_capitol
title @s times 10 55 20
title @s title {"text":"EMERGENCY BROADCAST 03","color":"gold","bold":true}
title @s subtitle {"text":"시청 비상 방송 기록","color":"yellow"}
playsound minecraft:block.note_block.bell master @s ~ ~ ~ 0.8 0.8
tellraw @s {"text":"[시청 / 비상 방송 03] 시민 대피 명령은 이미 내려졌지만, 고위 지휘부는 감염 사실을 숨기기 위해 통신을 끊었다.","color":"gray"}
tellraw @s {"text":"[비상 방송] 억제제는 변이를 늦출 뿐이다. 완전한 치료에는 감염체 조직과 안정화제가 추가로 필요하다.","color":"dark_red"}
tellraw @s {"text":"기록 수집 4/5 — 대피 명령은 의도적으로 중단되었다.","color":"gold"}

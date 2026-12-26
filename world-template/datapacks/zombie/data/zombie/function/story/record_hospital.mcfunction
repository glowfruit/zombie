tag @s add zh_record_hospital
title @s times 10 55 20
title @s title {"text":"SURGERY LOG 22","color":"dark_red","bold":true}
title @s subtitle {"text":"격리 병동 최종 기록","color":"red"}
playsound minecraft:block.note_block.bell master @s ~ ~ ~ 0.8 0.7
tellraw @s {"text":"[병원 / 수술 기록 22] 의료진은 감염 환자를 살리려 했지만, 수술 감독관은 격리 병동을 봉쇄하고 환자들을 실험 대상으로 바꾸었다.","color":"gray"}
tellraw @s {"text":"[수술 기록] 최종 치료제의 조합은 혈액 주사기, 억제제, 변이 조직, 확장제다. 공학 제작대에서 조합하라.","color":"dark_red"}
tellraw @s {"text":"기록 수집 5/5 — 최종 치료제 제작법을 확보했다.","color":"gold"}

worldborder center 0 0
worldborder set 30000000 1
difficulty normal
gamerule spawn_mobs false
time set midnight
weather rain 600000
setworldspawn -8000 66 2000
function zombie:quests/records
tellraw @a {"text":"[ZERO HOUR / 06:40] 통신이 끊겼다. Start Haven 임시 대피소에서 구조 요청 신호를 찾았다.","color":"dark_red"}
tellraw @a {"text":"1차 목표: 도시의 통신 거점과 군사기지에서 감염 확산의 흔적을 수집하라.","color":"gold"}
tellraw @a {"text":"2차 목표: 군사기지, 공장, 연구소, 시청, 병원의 지휘 개체를 제거하라.","color":"gray"}
tellraw @a {"text":"최종 목표: 혈액 주사기, 억제제, 변이 조직, 확장제로 최종 치료제를 만들고 공항 메트로에서 탈출하라.","color":"gray"}

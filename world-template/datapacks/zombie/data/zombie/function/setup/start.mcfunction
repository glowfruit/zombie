worldborder center 0 0
worldborder set 30000000 1
difficulty normal
gamerule doMobSpawning false
gamerule doDaylightCycle true
gamerule doWeatherCycle true
gamerule commandBlockOutput false
time set midnight
weather rain 600000
setworldspawn -8000 66 2000
execute unless score #mapbuilt zh_quest matches 1 run function zombie:world/build_all
function zombie:quests/records
tellraw @a {"text":"[ZERO HOUR] 대피소 Start Haven에 도착했다. 주변을 수색하고 보급품을 확보하라.","color":"dark_red"}
tellraw @a {"text":"목표: 마을 외곽 통신 흔적을 찾고 도시로 향할 준비를 하라.","color":"gray"}

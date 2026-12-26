kill @e[tag=zh_boss_add,x=130,y=63,z=130,dx=40,dy=24,dz=40]
scoreboard players set #capitol zh_quest 2
fill 167 64 147 167 70 153 minecraft:air
bossbar remove zombie:capitol
tellraw @a {"text":"선동자 처치 완료. 격리실 잠금이 해제되었다. 보급품을 확보하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 167 66 150 1 0.8

title @a times 10 55 20
title @a title {"text":"AREA SECURED","color":"green","bold":true}
title @a subtitle {"text":"CITY HALL SECURED","color":"gold"}
tellraw @a {"text":"비상 통신 기록 확보. 억제제를 찾아라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 167 66 150 0.9 0.9

kill @e[tag=zh_boss_add,x=6030,y=63,z=130,dx=40,dy=24,dz=40]
scoreboard players set #hospital zh_quest 2
fill 6067 64 147 6067 70 153 minecraft:air
bossbar remove zombie:hospital
tellraw @a {"text":"수술 감독관 처치 완료. 격리실 잠금이 해제되었다. 보급품을 확보하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 6067 66 150 1 0.8

title @a times 10 55 20
title @a title {"text":"AREA SECURED","color":"green","bold":true}
title @a subtitle {"text":"HOSPITAL SECURED","color":"gold"}
tellraw @a {"text":"의료 봉쇄 해제. 최종 치료 준비를 완료하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 6067 66 150 0.9 0.9

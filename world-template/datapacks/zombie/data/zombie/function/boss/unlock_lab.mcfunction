kill @e[tag=zh_boss_add,x=-470,y=63,z=-7470,dx=40,dy=24,dz=40]
scoreboard players set #lab zh_quest 2
fill -433 64 -7453 -433 70 -7447 minecraft:air
bossbar remove zombie:lab
tellraw @a {"text":"실험체 00 처치 완료. 격리실 잠금이 해제되었다. 보급품을 확보하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a -433 66 -7450 1 0.8

title @a times 10 55 20
title @a title {"text":"AREA SECURED","color":"green","bold":true}
title @a subtitle {"text":"LABORATORY SECURED","color":"gold"}
tellraw @a {"text":"실험체 격리실 해제. 확장제를 회수하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a -433 66 -7450 0.9 0.9

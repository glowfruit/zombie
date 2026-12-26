kill @e[tag=zh_boss_add,x=2530,y=63,z=6030,dx=40,dy=24,dz=40]
scoreboard players set #factory zh_quest 2
fill 2567 64 6047 2567 70 6053 minecraft:air
bossbar remove zombie:factory
tellraw @a {"text":"배양 모체 처치 완료. 격리실 잠금이 해제되었다. 보급품을 확보하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 2567 66 6050 1 0.8

title @a times 10 55 20
title @a title {"text":"AREA SECURED","color":"green","bold":true}
title @a subtitle {"text":"FACTORY SECURED","color":"gold"}
tellraw @a {"text":"배양실 봉쇄 해제. 변이 샘플을 확보하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 2567 66 6050 0.9 0.9

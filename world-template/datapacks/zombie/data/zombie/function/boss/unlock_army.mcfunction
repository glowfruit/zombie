kill @e[tag=zh_boss_add,x=-4470,y=63,z=-2470,dx=40,dy=24,dz=40]
scoreboard players set #army zh_quest 2
fill -4433 64 -2453 -4433 70 -2447 minecraft:air
bossbar remove zombie:army
tellraw @a {"text":"철갑 중대장 처치 완료. 격리실 잠금이 해제되었다. 보급품을 확보하라.","color":"gold"}
playsound minecraft:block.iron_door.open master @a -4433 66 -2450 1 0.8

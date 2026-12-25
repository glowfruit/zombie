scoreboard players set #lab zh_quest 2
fill -433 64 -7453 -433 70 -7447 minecraft:air
bossbar remove zombie:lab
tellraw @a {"text":"실험체 00 처치 완료. 격리실 잠금이 해제되었다.","color":"gold"}
playsound minecraft:block.iron_door.open master @a -433 66 -7450 1 0.8

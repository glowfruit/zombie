scoreboard players set #factory zh_quest 2
fill 2567 64 6047 2567 70 6053 minecraft:air
bossbar remove zombie:factory
tellraw @a {"text":"배양 모체 처치 완료. 격리실 잠금이 해제되었다.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 2567 66 6050 1 0.8

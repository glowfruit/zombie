scoreboard players set #hospital zh_quest 2
fill 6067 64 147 6067 70 153 minecraft:air
bossbar remove zombie:hospital
tellraw @a {"text":"수술 감독관 처치 완료. 격리실 잠금이 해제되었다.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 6067 66 150 1 0.8

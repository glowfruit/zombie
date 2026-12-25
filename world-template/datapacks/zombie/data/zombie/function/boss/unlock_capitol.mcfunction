scoreboard players set #capitol zh_quest 2
fill 167 64 147 167 70 153 minecraft:air
bossbar remove zombie:capitol
tellraw @a {"text":"선동자 처치 완료. 격리실 잠금이 해제되었다.","color":"gold"}
playsound minecraft:block.iron_door.open master @a 167 66 150 1 0.8

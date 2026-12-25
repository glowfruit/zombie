scoreboard players set #capitol zh_quest 1
summon minecraft:zombie 150 66 150 {CustomName:'{"text":"선동자","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_capitol"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:health_boost 999999 2 true
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:resistance 999999 0 true
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:absorption 999999 4 true
item replace entity @e[tag=zh_boss_capitol,limit=1] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_boss_capitol,limit=1] armor.chest with minecraft:iron_chestplate
bossbar add zombie:capitol {"text":"선동자"}
bossbar set zombie:capitol players @a
bossbar set zombie:capitol max 100
bossbar set zombie:capitol value 100
bossbar set zombie:capitol color yellow
bossbar set zombie:capitol style progress
playsound minecraft:entity.warden.roar master @a 150 66 150 1 0.7

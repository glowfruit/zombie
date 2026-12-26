scoreboard players set #capitol zh_quest 1
summon minecraft:zombie 150 66 150 {CustomName:'{"text":"선동자","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_capitol"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:health_boost 999999 9 true
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:resistance 999999 0 true
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:strength 999999 0 true
effect give @e[tag=zh_boss_capitol,limit=1] minecraft:absorption 999999 4 true
data merge entity @e[tag=zh_boss_capitol,limit=1] {Health:60f}
item replace entity @e[tag=zh_boss_capitol,limit=1] armor.head with minecraft:golden_helmet
item replace entity @e[tag=zh_boss_capitol,limit=1] armor.chest with minecraft:chainmail_chestplate
item replace entity @e[tag=zh_boss_capitol,limit=1] weapon.mainhand with minecraft:golden_sword
bossbar add zombie:capitol {"text":"선동자"}
bossbar set zombie:capitol players @a
bossbar set zombie:capitol max 60
bossbar set zombie:capitol value 60
bossbar set zombie:capitol color yellow
bossbar set zombie:capitol style progress
playsound minecraft:entity.warden.roar master @a 150 66 150 1 0.7

title @a[x=150,y=66,z=150,distance=..48] times 10 70 20
title @a[x=150,y=66,z=150,distance=..48] title {"text":"BOSS ALERT","color":"gold","bold":true}
title @a[x=150,y=66,z=150,distance=..48] subtitle {"text":"시청 선동자","color":"white"}
playsound minecraft:entity.evoker.prepare_summon hostile @a[x=150,y=66,z=150,distance=..48] 150 66 150 1.35 0.65

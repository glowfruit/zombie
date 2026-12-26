scoreboard players set #factory zh_quest 1
summon minecraft:zombie 2550 66 6050 {CustomName:'{"text":"배양 모체","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_factory"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_factory,limit=1] minecraft:health_boost 999999 14 true
effect give @e[tag=zh_boss_factory,limit=1] minecraft:strength 999999 1 true
effect give @e[tag=zh_boss_factory,limit=1] minecraft:resistance 999999 0 true
effect give @e[tag=zh_boss_factory,limit=1] minecraft:absorption 999999 4 true
effect give @e[tag=zh_boss_factory,limit=1] minecraft:slowness 999999 0 true
data merge entity @e[tag=zh_boss_factory,limit=1] {Health:80f}
item replace entity @e[tag=zh_boss_factory,limit=1] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_boss_factory,limit=1] armor.chest with minecraft:chainmail_chestplate
item replace entity @e[tag=zh_boss_factory,limit=1] weapon.mainhand with minecraft:iron_hoe
bossbar add zombie:factory {"text":"배양 모체"}
bossbar set zombie:factory players @a
bossbar set zombie:factory max 80
bossbar set zombie:factory value 80
bossbar set zombie:factory color red
bossbar set zombie:factory style progress
playsound minecraft:entity.warden.roar master @a 2550 66 6050 1 0.7

title @a[x=2550,y=66,z=6050,distance=..48] times 10 70 20
title @a[x=2550,y=66,z=6050,distance=..48] title {"text":"BOSS ALERT","color":"dark_purple","bold":true}
title @a[x=2550,y=66,z=6050,distance=..48] subtitle {"text":"공장 배양 모체","color":"white"}
playsound minecraft:entity.warden.roar hostile @a[x=2550,y=66,z=6050,distance=..48] 2550 66 6050 1.35 0.65

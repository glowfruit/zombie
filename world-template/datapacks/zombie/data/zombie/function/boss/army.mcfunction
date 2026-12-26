scoreboard players set #army zh_quest 1
summon minecraft:zombie -4450 66 -2450 {CustomName:'{"text":"철갑 중대장","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_army"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_army,limit=1] minecraft:health_boost 999999 9 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:resistance 999999 1 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:strength 999999 1 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:speed 999999 0 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:absorption 999999 4 true
data merge entity @e[tag=zh_boss_army,limit=1] {Health:60f}
item replace entity @e[tag=zh_boss_army,limit=1] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_boss_army,limit=1] armor.chest with minecraft:iron_chestplate
item replace entity @e[tag=zh_boss_army,limit=1] armor.legs with minecraft:iron_leggings
item replace entity @e[tag=zh_boss_army,limit=1] armor.feet with minecraft:iron_boots
item replace entity @e[tag=zh_boss_army,limit=1] weapon.mainhand with minecraft:iron_axe
item replace entity @e[tag=zh_boss_army,limit=1] weapon.offhand with minecraft:shield
bossbar add zombie:army {"text":"철갑 중대장"}
bossbar set zombie:army players @a
bossbar set zombie:army max 60
bossbar set zombie:army value 60
bossbar set zombie:army color red
bossbar set zombie:army style progress
playsound minecraft:entity.warden.roar master @a -4450 66 -2450 1 0.7

title @a[x=-4450,y=66,z=-2450,distance=..48] times 10 70 20
title @a[x=-4450,y=66,z=-2450,distance=..48] title {"text":"BOSS ALERT","color":"dark_red","bold":true}
title @a[x=-4450,y=66,z=-2450,distance=..48] subtitle {"text":"군사기지 지휘관","color":"white"}
playsound minecraft:entity.warden.roar hostile @a[x=-4450,y=66,z=-2450,distance=..48] -4450 66 -2450 1.35 0.65

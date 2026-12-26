scoreboard players set #hospital zh_quest 1
summon minecraft:drowned 6050 66 150 {CustomName:'{"text":"수술 감독관","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_hospital"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_hospital,limit=1] minecraft:health_boost 999999 7 true
effect give @e[tag=zh_boss_hospital,limit=1] minecraft:speed 999999 2 true
effect give @e[tag=zh_boss_hospital,limit=1] minecraft:strength 999999 2 true
effect give @e[tag=zh_boss_hospital,limit=1] minecraft:absorption 999999 4 true
data merge entity @e[tag=zh_boss_hospital,limit=1] {Health:52f}
item replace entity @e[tag=zh_boss_hospital,limit=1] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_boss_hospital,limit=1] armor.chest with minecraft:iron_chestplate
item replace entity @e[tag=zh_boss_hospital,limit=1] weapon.mainhand with minecraft:trident
effect give @e[tag=zh_boss_hospital,limit=1] minecraft:water_breathing 999999 0 true
bossbar add zombie:hospital {"text":"수술 감독관"}
bossbar set zombie:hospital players @a
bossbar set zombie:hospital max 52
bossbar set zombie:hospital value 52
bossbar set zombie:hospital color red
bossbar set zombie:hospital style progress
playsound minecraft:entity.warden.roar master @a 6050 66 150 1 0.7

title @a[x=6050,y=66,z=150,distance=..48] times 10 70 20
title @a[x=6050,y=66,z=150,distance=..48] title {"text":"BOSS ALERT","color":"red","bold":true}
title @a[x=6050,y=66,z=150,distance=..48] subtitle {"text":"병원 수술 감독관","color":"white"}
playsound minecraft:entity.ravager.roar hostile @a[x=6050,y=66,z=150,distance=..48] 6050 66 150 1.35 0.65

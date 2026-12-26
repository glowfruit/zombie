summon minecraft:husk ~ ~ ~ {CustomName:'{"text":"거대 감염자","color":"dark_red"}',Tags:["zh_brute","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_brute,limit=1,sort=nearest] minecraft:health_boost 999999 5 true
effect give @e[tag=zh_brute,limit=1,sort=nearest] minecraft:strength 999999 2 true
effect give @e[tag=zh_brute,limit=1,sort=nearest] minecraft:resistance 999999 1 true
effect give @e[tag=zh_brute,limit=1,sort=nearest] minecraft:slowness 999999 0 true
item replace entity @e[tag=zh_brute,limit=1,sort=nearest] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_brute,limit=1,sort=nearest] armor.chest with minecraft:iron_chestplate

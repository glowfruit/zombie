summon minecraft:zombie_villager ~ ~ ~ {CustomName:'{"text":"군용 감염자","color":"gray"}',Tags:["zh_soldier","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_soldier,limit=1,sort=nearest] minecraft:health_boost 999999 2 true
effect give @e[tag=zh_soldier,limit=1,sort=nearest] minecraft:resistance 999999 0 true
item replace entity @e[tag=zh_soldier,limit=1,sort=nearest] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_soldier,limit=1,sort=nearest] armor.chest with minecraft:iron_chestplate
item replace entity @e[tag=zh_soldier,limit=1,sort=nearest] armor.legs with minecraft:chainmail_leggings
item replace entity @e[tag=zh_soldier,limit=1,sort=nearest] armor.feet with minecraft:iron_boots
item replace entity @e[tag=zh_soldier,limit=1,sort=nearest] weapon.mainhand with minecraft:iron_sword

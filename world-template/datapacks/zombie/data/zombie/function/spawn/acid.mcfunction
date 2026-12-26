summon minecraft:drowned ~ ~ ~ {CustomName:'{"text":"산성 감염자","color":"dark_aqua"}',Tags:["zh_acid","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_acid,limit=1,sort=nearest] minecraft:health_boost 999999 1 true
effect give @e[tag=zh_acid,limit=1,sort=nearest] minecraft:strength 999999 0 true
effect give @e[tag=zh_acid,limit=1,sort=nearest] minecraft:water_breathing 999999 0 true
item replace entity @e[tag=zh_acid,limit=1,sort=nearest] armor.head with minecraft:turtle_helmet
item replace entity @e[tag=zh_acid,limit=1,sort=nearest] armor.chest with minecraft:chainmail_chestplate

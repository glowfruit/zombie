summon minecraft:zombie ~ ~ ~ {CustomName:'{"text":"팽창 감염자","color":"dark_purple"}',Tags:["zh_bloater","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_bloater,limit=1,sort=nearest] minecraft:health_boost 999999 4 true
effect give @e[tag=zh_bloater,limit=1,sort=nearest] minecraft:strength 999999 1 true
effect give @e[tag=zh_bloater,limit=1,sort=nearest] minecraft:slowness 999999 0 true
effect give @e[tag=zh_bloater,limit=1,sort=nearest] minecraft:resistance 999999 0 true
item replace entity @e[tag=zh_bloater,limit=1,sort=nearest] armor.chest with minecraft:chainmail_chestplate
item replace entity @e[tag=zh_bloater,limit=1,sort=nearest] armor.legs with minecraft:iron_leggings

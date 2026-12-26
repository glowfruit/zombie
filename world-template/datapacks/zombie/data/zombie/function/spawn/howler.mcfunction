summon minecraft:zombie ~ ~ ~ {CustomName:'{"text":"울부짖는 감염자","color":"red"}',Tags:["zh_howler","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_howler,limit=1,sort=nearest] minecraft:health_boost 999999 1 true
effect give @e[tag=zh_howler,limit=1,sort=nearest] minecraft:weakness 999999 0 true
item replace entity @e[tag=zh_howler,limit=1,sort=nearest] armor.head with minecraft:skeleton_skull

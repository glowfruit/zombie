summon minecraft:zombie ~ ~ ~ {CustomName:'{"text":"잠복 감염자","color":"dark_gray"}',Tags:["zh_ambusher","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_ambusher,limit=1,sort=nearest] minecraft:invisibility 999999 0 true
effect give @e[tag=zh_ambusher,limit=1,sort=nearest] minecraft:speed 999999 1 true

summon minecraft:spider ~ ~ ~ {CustomName:'{"text":"벽타기 감염자","color":"dark_blue"}',Tags:["zh_climber","zh_infected_mob"],PersistenceRequired:1b}
effect give @e[tag=zh_climber,limit=1,sort=nearest] minecraft:speed 999999 1 true
effect give @e[tag=zh_climber,limit=1,sort=nearest] minecraft:resistance 999999 0 true
effect give @e[tag=zh_climber,limit=1,sort=nearest] minecraft:strength 999999 0 true

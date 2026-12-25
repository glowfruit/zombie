scoreboard players set #army zh_quest 1
summon minecraft:zombie -4450 66 -2450 {CustomName:'{"text":"철갑 중대장","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_army"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_army,limit=1] minecraft:resistance 999999 1 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:strength 999999 1 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:speed 999999 0 true
effect give @e[tag=zh_boss_army,limit=1] minecraft:absorption 999999 4 true
item replace entity @e[tag=zh_boss_army,limit=1] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_boss_army,limit=1] armor.chest with minecraft:iron_chestplate
bossbar add zombie:army {"text":"철갑 중대장"}
bossbar set zombie:army players @a
bossbar set zombie:army max 100
bossbar set zombie:army value 100
bossbar set zombie:army color red
bossbar set zombie:army style progress
playsound minecraft:entity.warden.roar master @a -4450 66 -2450 1 0.7

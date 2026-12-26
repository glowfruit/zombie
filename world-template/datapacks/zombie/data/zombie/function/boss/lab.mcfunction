scoreboard players set #lab zh_quest 1
summon minecraft:enderman -450 66 -7450 {CustomName:'{"text":"실험체 00","color":"dark_red","bold":true}',CustomNameVisible:1b,Tags:["zh_boss","zh_boss_lab"],PersistenceRequired:1b}
effect give @e[tag=zh_boss_lab,limit=1] minecraft:health_boost 999999 7 true
effect give @e[tag=zh_boss_lab,limit=1] minecraft:speed 999999 2 true
effect give @e[tag=zh_boss_lab,limit=1] minecraft:jump_boost 999999 1 true
item replace entity @e[tag=zh_boss_lab,limit=1] weapon.mainhand with minecraft:iron_sword
effect give @e[tag=zh_boss_lab,limit=1] minecraft:absorption 999999 4 true
data merge entity @e[tag=zh_boss_lab,limit=1] {Health:52f}
item replace entity @e[tag=zh_boss_lab,limit=1] armor.head with minecraft:iron_helmet
item replace entity @e[tag=zh_boss_lab,limit=1] armor.chest with minecraft:iron_chestplate
bossbar add zombie:lab {"text":"실험체 00"}
bossbar set zombie:lab players @a
bossbar set zombie:lab max 52
bossbar set zombie:lab value 52
bossbar set zombie:lab color purple
bossbar set zombie:lab style progress
playsound minecraft:entity.warden.roar master @a -450 66 -7450 1 0.7

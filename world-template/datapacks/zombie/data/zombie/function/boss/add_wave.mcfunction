scoreboard players set #bossclock zh_clock 0
execute at @e[tag=zh_boss_army,limit=1] run summon minecraft:zombie ~2 ~ ~2 {CustomName:'{"text":"군용 지원병","color":"gray"}',Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_army,limit=1] run summon minecraft:zombie ~-2 ~ ~-2 {CustomName:'{"text":"군용 지원병","color":"gray"}',Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_factory,limit=1] run summon minecraft:zombie ~2 ~ ~2 {IsBaby:1b,Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_factory,limit=1] run summon minecraft:zombie ~-2 ~ ~-2 {IsBaby:1b,Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_lab,limit=1] run summon minecraft:husk ~2 ~ ~2 {Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_capitol,limit=1] run summon minecraft:zombie ~2 ~ ~2 {CustomName:'{"text":"광신 감염자","color":"red"}',Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_capitol,limit=1] run summon minecraft:zombie ~-2 ~ ~-2 {CustomName:'{"text":"광신 감염자","color":"red"}',Tags:["zh_boss_add"],PersistenceRequired:1b}
execute at @e[tag=zh_boss_hospital,limit=1] run summon minecraft:drowned ~2 ~ ~2 {Tags:["zh_boss_add"],PersistenceRequired:1b}

# ZERO HOUR initial setup. Run once in a new world.
worldborder center 0 0
worldborder set 30000000 1
difficulty normal
gamerule doMobSpawning false
gamerule doDaylightCycle true
gamerule doWeatherCycle true
time set midnight
weather rain 6000
scoreboard objectives add zh_clock dummy
scoreboard objectives add zh_boss dummy
scoreboard objectives add zh_quest dummy
scoreboard players set #spawn zh_clock 0
scoreboard players set #city zh_quest 0
fill ~-8 ~-1 ~-8 ~8 ~-1 ~8 minecraft:stone_bricks
fill ~-7 ~ ~-7 ~7 ~3 ~7 minecraft:air
fill ~-6 ~ ~-6 ~6 ~2 ~6 minecraft:oak_planks hollow
fill ~-6 ~3 ~-6 ~6 ~3 ~6 minecraft:dark_oak_planks
fill ~-6 ~ ~-6 ~6 ~2 ~-6 minecraft:cracked_stone_bricks
fill ~-6 ~ ~6 ~6 ~2 ~6 minecraft:cracked_stone_bricks
fill ~-6 ~ ~-5 ~-6 ~2 ~5 minecraft:cracked_stone_bricks
fill ~6 ~ ~-5 ~6 ~2 ~5 minecraft:cracked_stone_bricks
fill ~-1 ~ ~-6 ~1 ~2 ~-6 minecraft:air
setblock ~-3 ~ ~-3 minecraft:barrel
setblock ~3 ~ ~-3 minecraft:crafting_table
setblock ~-3 ~ ~3 minecraft:lantern
setblock ~3 ~ ~3 minecraft:campfire[lit=true]
fill ~-10 ~-1 ~-2 ~-9 ~-1 ~2 minecraft:gravel
fill ~9 ~-1 ~-2 ~10 ~-1 ~2 minecraft:gravel
spawnpoint @s ~ ~ ~
tellraw @s {"text":"[ZERO HOUR] 대피소에 도착했다. 주변을 수색하고 보급품을 확보하라.","color":"dark_red"}
tellraw @s {"text":"퀘스트: 마을 외곽의 통신 흔적을 찾아라. 생존이 최우선이다.","color":"gray"}
tellraw @s {"text":"월드 경계 30,000,000 × 30,000,000 설정 완료. 자연 스폰은 차단되었다.","color":"dark_gray"}

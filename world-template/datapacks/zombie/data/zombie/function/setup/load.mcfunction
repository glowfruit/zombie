scoreboard objectives add zh_clock dummy
scoreboard objectives add zh_quest dummy
scoreboard objectives add zh_story dummy
execute unless score #init zh_quest matches 1 run function zombie:setup/initialize

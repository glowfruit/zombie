execute store result score #roll zh_clock run random value 1..10
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 1 run function zombie:spawn/common
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 2 run function zombie:spawn/crawler
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 3 run function zombie:spawn/runner
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 4 run function zombie:spawn/brute
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 5 run function zombie:spawn/soldier
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 6 run function zombie:spawn/acid
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 7 run function zombie:spawn/bloater
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 8 run function zombie:spawn/howler
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 9 run function zombie:spawn/ambusher
execute as @a at @s positioned ^12 ^ ^12 if score #roll zh_clock matches 10 run function zombie:spawn/climber

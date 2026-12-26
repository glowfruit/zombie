execute store result score #roll zh_clock run random value 1..10
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 1 run function zombie:spawn/common
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 2 run function zombie:spawn/crawler
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 3 run function zombie:spawn/runner
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 4 run function zombie:spawn/brute
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 5 run function zombie:spawn/soldier
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 6 run function zombie:spawn/acid
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 7 run function zombie:spawn/bloater
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 8 run function zombie:spawn/howler
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 9 run function zombie:spawn/ambusher
execute positioned ^12 ^ ^12 if score #roll zh_clock matches 10 run function zombie:spawn/climber

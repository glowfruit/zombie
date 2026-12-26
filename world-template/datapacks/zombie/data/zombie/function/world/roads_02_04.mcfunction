forceload add 4492 -5908 4508 -4992
fill 4496 63 -5900 4504 63 -5000 minecraft:gray_concrete
fill 4500 64 -5900 4500 64 -5000 minecraft:yellow_concrete
forceload remove 4492 -5908 4508 -4992
# Main river and secondary waterway are generated in small chunks to stay inside forceload limits.
forceload add 992 -2516 1040 -2356
fill 1000 58 -2500 1028 62 -2373 minecraft:water
forceload remove 992 -2516 1040 -2356
forceload add 992 -2388 1040 -2228
fill 1000 58 -2372 1028 62 -2245 minecraft:water
forceload remove 992 -2388 1040 -2228

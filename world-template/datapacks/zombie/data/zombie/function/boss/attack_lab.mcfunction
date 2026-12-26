scoreboard players set #lab_cd zh_clock 110
playsound minecraft:entity.enderman.teleport hostile @a[distance=..30] ~ ~ ~ 1 0.7
tp @s @p[distance=..28,gamemode=survival,sort=nearest,limit=1]
spreadplayers ~ ~ 2 5 false @s
particle minecraft:reverse_portal ~ ~1 ~ 0.8 0.8 0.8 0.02 60 force
effect give @p[distance=..7,gamemode=survival,sort=nearest,limit=1] minecraft:darkness 3 0 true
effect give @p[distance=..7,gamemode=survival,sort=nearest,limit=1] minecraft:weakness 4 1 true
execute if score #lab_hp zh_clock matches ..26 run effect give @s minecraft:invisibility 3 0 true

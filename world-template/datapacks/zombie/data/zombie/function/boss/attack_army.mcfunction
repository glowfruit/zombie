scoreboard players set #army_cd zh_clock 100
playsound minecraft:entity.iron_golem.attack master @a[distance=..18] ~ ~ ~ 1 0.65
particle minecraft:explosion_emitter ~ ~1 ~ 0.8 0.2 0.8 0 1 force
damage @a[distance=..6,gamemode=survival] 6 minecraft:mob_attack by @s
effect give @a[distance=..8,gamemode=survival] minecraft:slowness 2 1 true
execute if score #army_hp zh_clock matches ..30 run damage @a[distance=..9,gamemode=survival] 3 minecraft:mob_attack by @s
execute if score #army_hp zh_clock matches ..30 run particle minecraft:explosion_emitter ~ ~1 ~ 1.2 0.25 1.2 0 2 force

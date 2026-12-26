execute as @a[tag=!zh_story_started] at @s run function zombie:story/prologue
execute as @a[x=-4470,y=63,z=-2470,dx=40,dy=24,dz=40,tag=!zh_record_army] run function zombie:story/record_army
execute as @a[x=2530,y=63,z=6030,dx=40,dy=24,dz=40,tag=!zh_record_factory] run function zombie:story/record_factory
execute as @a[x=-470,y=63,z=-7470,dx=40,dy=24,dz=40,tag=!zh_record_lab] run function zombie:story/record_lab
execute as @a[x=130,y=63,z=130,dx=40,dy=24,dz=40,tag=!zh_record_capitol] run function zombie:story/record_capitol
execute as @a[x=6030,y=63,z=130,dx=40,dy=24,dz=40,tag=!zh_record_hospital] run function zombie:story/record_hospital
execute if score #ending_notice zh_quest matches 0 if score #army zh_quest matches 2 if score #factory zh_quest matches 2 if score #lab zh_quest matches 2 if score #capitol zh_quest matches 2 if score #hospital zh_quest matches 2 run function zombie:story/final_objective
execute as @a[tag=zh_cure_used] if score #army zh_quest matches 2 if score #factory zh_quest matches 2 if score #lab zh_quest matches 2 if score #capitol zh_quest matches 2 if score #hospital zh_quest matches 2 run tag @s add zh_ending_ready
execute as @a[tag=zh_ending_ready,tag=!zh_ending_complete,x=4410,y=60,z=-5090,dx=100,dy=50,dz=80] at @s run function zombie:story/final_escape
execute as @a[tag=zh_ending_sequence] run scoreboard players add @s zh_story 1
execute as @a[tag=zh_ending_sequence,scores={zh_story=20}] at @s run function zombie:story/ending_signal
execute as @a[tag=zh_ending_sequence,scores={zh_story=60}] at @s run function zombie:story/ending_board
execute as @a[tag=zh_ending_sequence,scores={zh_story=100}] at @s run function zombie:story/ending_takeoff
execute as @a[tag=zh_ending_sequence,scores={zh_story=140}] at @s run function zombie:story/ending_complete

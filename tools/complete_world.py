#!/usr/bin/env python3
"""Deterministically complete ZERO HOUR city interiors, rooftops and regional landmarks."""

from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORLD = ROOT / "world-template" / "datapacks" / "zombie" / "data" / "zombie" / "function" / "world"

CITY_SPECS = [
    ("start_haven", 1, ["residential", "storage", "security"]),
    ("maple_junction", 2, ["clinic", "residential", "office"]),
    ("riverbend", 3, ["market", "residential", "fishery"]),
    ("quarrytown", 4, ["workshop", "storage", "residential"]),
    ("pinecrest", 5, ["residential", "survival", "workshop"]),
    ("redfield", 6, ["civic", "residential", "market"]),
    ("lakeside", 7, ["fishery", "residential", "market"]),
    ("dry_creek", 8, ["survival", "storage", "residential"]),
    ("industrial_district", 9, ["industrial", "workshop", "storage"]),
    ("port_garrison", 10, ["logistics", "security", "storage"]),
    ("airport_metro", 11, ["terminal", "office", "logistics"]),
    ("west_borough", 12, ["retail", "residential", "office"]),
    ("central_metro", 13, ["office", "civic", "security"]),
    ("west_metro", 14, ["transit", "office", "residential"]),
    ("east_metro", 15, ["residential", "clinic", "retail"]),
]

SHELL_RE = re.compile(
    r"^fill (-?\d+) (-?\d+) (-?\d+) (-?\d+) (-?\d+) (-?\d+) minecraft:([a-z0-9_]+) hollow$"
)
SETBLOCK_RE = re.compile(r"^setblock\s+(-?\d+)\s+(-?\d+)\s+(-?\d+)\s+")
CITY_BEGIN = "# BEGIN ZERO_HOUR_AUTOGEN_CITY_DECOR"
CITY_END = "# END ZERO_HOUR_AUTOGEN_CITY_DECOR"
BUILDING_BEGIN = "# BEGIN ZERO_HOUR_AUTOGEN_BUILDING_DETAIL"
BUILDING_END = "# END ZERO_HOUR_AUTOGEN_BUILDING_DETAIL"

THEME_BLOCKS = {
    "residential": [
        "minecraft:bookshelf", "minecraft:barrel", "minecraft:flower_pot",
        "minecraft:smoker", "minecraft:composter"
    ],
    "storage": [
        "minecraft:barrel", "minecraft:chest", "minecraft:cartography_table",
        "minecraft:crafting_table", "minecraft:iron_bars"
    ],
    "security": [
        "minecraft:barrel", "minecraft:target", "minecraft:iron_bars",
        "minecraft:lectern", "minecraft:chest"
    ],
    "clinic": [
        "minecraft:brewing_stand", "minecraft:cauldron", "minecraft:barrel",
        "minecraft:lectern", "minecraft:white_wool"
    ],
    "office": [
        "minecraft:bookshelf", "minecraft:lectern", "minecraft:cartography_table",
        "minecraft:barrel", "minecraft:lantern"
    ],
    "market": [
        "minecraft:smoker", "minecraft:barrel", "minecraft:composter",
        "minecraft:crafting_table", "minecraft:bookshelf"
    ],
    "fishery": [
        "minecraft:smoker", "minecraft:barrel", "minecraft:cauldron",
        "minecraft:cartography_table", "minecraft:bookshelf"
    ],
    "workshop": [
        "minecraft:blast_furnace", "minecraft:anvil", "minecraft:smithing_table",
        "minecraft:crafting_table", "minecraft:barrel"
    ],
    "survival": [
        "minecraft:smoker", "minecraft:barrel", "minecraft:campfire",
        "minecraft:crafting_table", "minecraft:cauldron"
    ],
    "industrial": [
        "minecraft:blast_furnace", "minecraft:hopper", "minecraft:barrel",
        "minecraft:anvil", "minecraft:iron_bars"
    ],
    "logistics": [
        "minecraft:barrel", "minecraft:cartography_table", "minecraft:chest",
        "minecraft:lectern", "minecraft:crafting_table"
    ],
    "terminal": [
        "minecraft:cartography_table", "minecraft:lectern", "minecraft:barrel",
        "minecraft:bookshelf", "minecraft:bell"
    ],
    "retail": [
        "minecraft:barrel", "minecraft:bookshelf", "minecraft:smoker",
        "minecraft:lectern", "minecraft:composter"
    ],
    "civic": [
        "minecraft:lectern", "minecraft:bookshelf", "minecraft:bell",
        "minecraft:cartography_table", "minecraft:barrel"
    ],
    "transit": [
        "minecraft:barrel", "minecraft:cartography_table", "minecraft:lever",
        "minecraft:lectern", "minecraft:iron_bars"
    ],
}

LOOT = {
    "residential": ("minecraft:bread", 3),
    "storage": ("zombie:ammo", 4),
    "security": ("minecraft:arrow", 8),
    "clinic": ("zombie:bandage", 2),
    "office": ("minecraft:paper", 4),
    "market": ("zombie:tomato_can", 2),
    "fishery": ("minecraft:cooked_cod", 3),
    "workshop": ("zombie:iron_shard", 3),
    "survival": ("zombie:hardtack", 4),
    "industrial": ("zombie:ammo", 6),
    "logistics": ("zombie:ammo", 5),
    "terminal": ("zombie:city_map", 1),
    "retail": ("zombie:meat_can", 2),
    "civic": ("minecraft:paper", 5),
    "transit": ("zombie:ammo", 3),
}


def strip_generated(text: str) -> str:
    for begin, end in ((CITY_BEGIN, CITY_END), (BUILDING_BEGIN, BUILDING_END)):
        pattern = re.compile(rf"(?ms)^{re.escape(begin)}\n.*?^{re.escape(end)}\n?")
        text = pattern.sub("", text)
    return text.rstrip() + "\n"


def insert_before_unload(text: str, block: str, begin: str, end: str) -> str:
    text = strip_generated(text)
    lines = text.splitlines()
    unload_index = max(
        (index for index, line in enumerate(lines) if line.startswith("forceload remove ")),
        default=len(lines)
    )
    generated = [begin, *block.rstrip().splitlines(), end]
    lines[unload_index:unload_index] = generated
    return "\n".join(lines).rstrip() + "\n"


def parse_shells(city_text: str):
    buildings = []
    for line in city_text.splitlines():
        match = SHELL_RE.match(line.strip())
        if not match:
            continue
        x1, y1, z1, x2, y2, z2 = map(int, match.groups()[:6])
        buildings.append({
            "x1": min(x1, x2), "y1": min(y1, y2), "z1": min(z1, z2),
            "x2": max(x1, x2), "y2": max(y1, y2), "z2": max(z1, z2),
            "material": match.group(7),
        })
    return buildings


def occupied_positions():
    occupied = set()
    for path in WORLD.glob("*.mcfunction"):
        text = strip_generated(path.read_text(encoding="utf-8"))
        for line in text.splitlines():
            match = SETBLOCK_RE.match(line.strip())
            if match:
                occupied.add(tuple(map(int, match.groups())))
    return occupied


def add_setblock(lines, occupied, x, y, z, block):
    point = (int(x), int(y), int(z))
    if point in occupied:
        return False
    occupied.add(point)
    lines.append(f"setblock {point[0]} {point[1]} {point[2]} {block}")
    return True


def building_detail(building, index, theme, occupied):
    x1, x2 = building["x1"], building["x2"]
    y1, y2 = building["y1"], building["y2"]
    z1, z2 = building["z1"], building["z2"]
    lines = []

    # Furnish every second storey with a usable table, seat and a themed work area.
    floor_levels = list(range(y1, y2 - 3, 8))
    for floor_index, floor_y in enumerate(floor_levels):
        add_setblock(lines, occupied, x1 + 4, floor_y + 1, z1 + 10,
                     "minecraft:oak_slab[type=bottom]")
        add_setblock(lines, occupied, x1 + 5, floor_y + 1, z1 + 10,
                     "minecraft:oak_stairs[facing=west,half=bottom,shape=straight]")
        add_setblock(lines, occupied, x1 + 3, floor_y + 1, z1 + 10,
                     "minecraft:oak_stairs[facing=east,half=bottom,shape=straight]")

        blocks = THEME_BLOCKS[theme]
        offset = (index + floor_index) % len(blocks)
        theme_blocks = [blocks[(offset + n) % len(blocks)] for n in range(3)]
        add_setblock(lines, occupied, x1 + 10, floor_y + 1, z1 + 4, theme_blocks[0])
        add_setblock(lines, occupied, x1 + 11, floor_y + 1, z1 + 4, theme_blocks[1])
        add_setblock(lines, occupied, x1 + 10, floor_y + 1, z1 + 5, theme_blocks[2])

        # Small sleeping/rest corner every other decorated floor.
        if floor_index % 2 == 0:
            foot = (x1 + 8, floor_y + 1, z1 + 11)
            head = (x1 + 9, floor_y + 1, z1 + 11)
            if foot not in occupied and head not in occupied:
                add_setblock(lines, occupied, *foot,
                             "minecraft:white_bed[facing=east,part=foot,occupied=false]")
                add_setblock(lines, occupied, *head,
                             "minecraft:white_bed[facing=east,part=head,occupied=false]")
            add_setblock(lines, occupied, x1 + 10, floor_y + 1, z1 + 11,
                         "minecraft:barrel")

    # Every shell receives a roof safety edge, service equipment and an antenna.
    roof_y = y2 + 1
    lines.extend([
        f"fill {x1 + 2} {roof_y} {z1 + 2} {x2 - 2} {roof_y} {z1 + 2} minecraft:iron_bars",
        f"fill {x1 + 2} {roof_y} {z2 - 2} {x2 - 2} {roof_y} {z2 - 2} minecraft:iron_bars",
        f"fill {x1 + 2} {roof_y} {z1 + 3} {x1 + 2} {roof_y} {z2 - 3} minecraft:iron_bars",
        f"fill {x2 - 2} {roof_y} {z1 + 3} {x2 - 2} {roof_y} {z2 - 3} minecraft:iron_bars",
    ])
    add_setblock(lines, occupied, x1 + 4, roof_y, z1 + 4, "minecraft:light_gray_concrete")
    add_setblock(lines, occupied, x1 + 5, roof_y, z1 + 4, "minecraft:light_gray_concrete")
    add_setblock(lines, occupied, x1 + 4, roof_y, z1 + 5, "minecraft:light_gray_concrete")
    add_setblock(lines, occupied, x1 + 5, roof_y, z1 + 5, "minecraft:light_gray_concrete")
    add_setblock(lines, occupied, x1 + 4, roof_y + 1, z1 + 4, "minecraft:iron_bars")
    add_setblock(lines, occupied, x1 + 4, roof_y + 2, z1 + 4, "minecraft:lightning_rod")
    add_setblock(lines, occupied, x1 + 9, roof_y, z1 + 9, "minecraft:cauldron")
    add_setblock(lines, occupied, x1 + 10, roof_y, z1 + 9, "minecraft:barrel")
    add_setblock(lines, occupied, x1 + 8, roof_y, z1 + 8, "minecraft:sea_lantern")
    return lines


def city_streetscape(city_text: str, occupied):
    roads = []
    for line in city_text.splitlines():
        match = re.match(
            r"^fill (-?\d+) 63 (-?\d+) (-?\d+) 63 (-?\d+) minecraft:gray_concrete$",
            line.strip()
        )
        if match:
            x1, z1, x2, z2 = map(int, match.groups())
            roads.append(((x1 + x2) // 2, (z1 + z2) // 2))
        if len(roads) == 2:
            break
    if not roads:
        return []
    cx = sum(point[0] for point in roads) // len(roads)
    cz = sum(point[1] for point in roads) // len(roads)
    lines = []

    # Four lit corners frame the crossing and give each hub a readable night-time centre.
    for dx in (-10, 10):
        for dz in (-10, 10):
            x, z = cx + dx, cz + dz
            add_setblock(lines, occupied, x, 63, z, "minecraft:stone_bricks")
            for y in range(64, 67):
                add_setblock(lines, occupied, x, y, z, "minecraft:iron_bars")
            add_setblock(lines, occupied, x, 67, z, "minecraft:lantern")
            add_setblock(lines, occupied, x + (1 if dx > 0 else -1), 66, z,
                         "minecraft:redstone_lamp")

    # High-contrast pedestrian crossings on all four road approaches.
    lines.extend([
        f"fill {cx - 7} 64 {cz - 4} {cx - 6} 64 {cz + 4} minecraft:white_concrete",
        f"fill {cx + 6} 64 {cz - 4} {cx + 7} 64 {cz + 4} minecraft:white_concrete",
        f"fill {cx - 4} 64 {cz - 7} {cx + 4} 64 {cz - 6} minecraft:white_concrete",
        f"fill {cx - 4} 64 {cz + 6} {cx + 4} 64 {cz + 7} minecraft:white_concrete",
    ])

    # Four small planted islands soften the junction without blocking the roadway.
    for dx in (-1, 1):
        for dz in (-1, 1):
            px = cx + dx * 13
            pz = cz + dz * 13
            lines.append(f"fill {px} 63 {pz} {px + 3} 63 {pz + 3} minecraft:moss_block")
            add_setblock(lines, occupied, px + 1, 64, pz + 1, "minecraft:azalea_leaves[persistent=true,distance=1]")
            add_setblock(lines, occupied, px + 2, 64, pz + 2, "minecraft:flower_pot")
            add_setblock(lines, occupied, px, 64, pz, "minecraft:stone_brick_wall")
            add_setblock(lines, occupied, px + 3, 64, pz + 3, "minecraft:stone_brick_wall")

    # Benches and waste bins turn the road shoulders into usable pedestrian space.
    add_setblock(lines, occupied, cx - 13, 64, cz + 8,
                 "minecraft:oak_stairs[facing=south,half=bottom,shape=straight]")
    add_setblock(lines, occupied, cx - 12, 64, cz + 8, "minecraft:oak_slab[type=bottom]")
    add_setblock(lines, occupied, cx - 11, 64, cz + 8, "minecraft:oak_stairs[facing=north,half=bottom,shape=straight]")
    add_setblock(lines, occupied, cx + 13, 64, cz - 8, "minecraft:barrel")
    return lines


def build_landmarks():
    lines = []

    def begin(name, bounds):
        lines.append(f"# {name}")
        lines.append("forceload add " + " ".join(str(v) for v in bounds))

    def end(bounds):
        lines.append("forceload remove " + " ".join(str(v) for v in bounds))

    # Riverbend: a real water channel passes beneath a damaged but traversable road bridge.
    bounds = (-6176, 272, -5824, 336)
    begin("RIVERBEND — flood channel and damaged bridge", bounds)
    lines.extend([
        "fill -6170 59 300 -5830 59 312 minecraft:gravel",
        "fill -6170 60 300 -6006 62 312 minecraft:water",
        "fill -5994 60 300 -5830 62 312 minecraft:water",
        "fill -6170 63 296 -6006 63 299 minecraft:sand",
        "fill -5994 63 313 -5830 63 316 minecraft:sand",
        "fill -6005 63 280 -5995 63 334 minecraft:gray_concrete",
        "fill -6000 64 280 -6000 64 334 minecraft:yellow_concrete",
        "fill -6006 64 280 -6006 65 300 minecraft:iron_bars",
        "fill -6006 64 307 -6006 65 334 minecraft:iron_bars",
        "fill -5994 64 280 -5994 65 302 minecraft:iron_bars",
        "fill -5994 64 309 -5994 65 334 minecraft:iron_bars",
        "setblock -6006 64 304 minecraft:iron_bars",
        "setblock -6006 64 305 minecraft:iron_bars",
        "setblock -5994 64 306 minecraft:iron_bars",
        "setblock -6006 66 307 minecraft:lantern",
        "setblock -5994 66 300 minecraft:lantern",
        "setblock -6010 63 292 minecraft:cracked_stone_bricks",
        "setblock -5990 63 318 minecraft:cracked_stone_bricks",
    ])
    end(bounds)

    # Lakeside: a shore, fishing pier, storage hut and working light points.
    bounds = (5520, 3408, 5760, 3552)
    begin("LAKESIDE — lake and fishing pier", bounds)
    lines.extend([
        "fill 5650 59 3440 5750 59 3540 minecraft:gravel",
        "fill 5650 60 3440 5750 62 3540 minecraft:water",
        "fill 5644 63 3438 5756 63 3442 minecraft:sand",
        "fill 5644 63 3538 5756 63 3542 minecraft:sand",
        "fill 5552 64 3484 5654 64 3490 minecraft:spruce_planks",
        "fill 5552 63 3484 5552 64 3484 minecraft:spruce_log[axis=y]",
        "fill 5580 60 3484 5580 63 3484 minecraft:spruce_log[axis=y]",
        "fill 5610 60 3490 5610 63 3490 minecraft:spruce_log[axis=y]",
        "fill 5640 60 3484 5640 63 3484 minecraft:spruce_log[axis=y]",
        "setblock 5570 65 3487 minecraft:lantern",
        "setblock 5600 65 3487 minecraft:lantern",
        "setblock 5630 65 3487 minecraft:lantern",
        "setblock 5560 65 3486 minecraft:barrel",
        "setblock 5590 65 3488 minecraft:smoker",
        "setblock 5620 65 3486 minecraft:barrel",
        "fill 5560 64 3460 5572 68 3472 minecraft:oak_planks hollow",
        "fill 5561 65 3461 5571 67 3471 minecraft:air",
        "setblock 5562 65 3462 minecraft:chest",
        "item replace block 5562 65 3462 container.0 with minecraft:fishing_rod 1",
        "item replace block 5562 65 3462 container.1 with minecraft:cooked_salmon 4",
    ])
    end(bounds)

    # Airport Metro: a proper runway, edge lights and a damaged service aircraft.
    bounds = (4608, -5056, 4928, -4968)
    begin("AIRPORT METRO — runway and aircraft wreck", bounds)
    lines.extend([
        "fill 4620 63 -5012 4900 63 -4988 minecraft:gray_concrete",
        "fill 4620 64 -5001 4900 64 -4999 minecraft:white_concrete",
        "fill 4620 64 -5014 4900 64 -5014 minecraft:white_concrete",
        "fill 4620 64 -4986 4900 64 -4986 minecraft:white_concrete",
        "fill 4630 64 -5008 4638 64 -4992 minecraft:white_concrete",
        "fill 4882 64 -5008 4890 64 -4992 minecraft:white_concrete",
    ])
    for x in range(4640, 4900, 20):
        lines.append(f"setblock {x} 64 -5016 minecraft:sea_lantern")
        lines.append(f"setblock {x} 64 -4984 minecraft:sea_lantern")
    lines.extend([
        "fill 4750 64 -5030 4790 64 -5028 minecraft:iron_block",
        "fill 4766 65 -5033 4774 67 -5025 minecraft:light_gray_concrete hollow",
        "fill 4738 64 -5027 4788 64 -5023 minecraft:iron_block",
        "fill 4760 64 -5050 4764 64 -5008 minecraft:gray_concrete",
        "fill 4768 64 -5050 4772 64 -5008 minecraft:gray_concrete",
        "setblock 4758 65 -5030 minecraft:light_blue_stained_glass",
        "setblock 4780 65 -5026 minecraft:fire",
        "setblock 4782 64 -5027 minecraft:campfire[lit=true]",
        "setblock 4758 64 -5026 minecraft:iron_trapdoor",
    ])
    end(bounds)

    # Port Garrison: the dock basin, container stacks and loading crane.
    bounds = (-384, -7600, -113, -7400)
    begin("PORT GARRISON — harbor and container yard", bounds)
    lines.extend([
        "fill -280 59 -7600 -120 59 -7400 minecraft:gravel",
        "fill -280 60 -7600 -120 62 -7551 minecraft:water",
        "fill -280 60 -7550 -120 62 -7501 minecraft:water",
        "fill -280 60 -7500 -120 62 -7451 minecraft:water",
        "fill -280 60 -7450 -120 62 -7400 minecraft:water",
        "fill -370 63 -7560 -280 63 -7548 minecraft:stone_bricks",
        "fill -370 64 -7560 -280 64 -7548 minecraft:spruce_planks",
        "fill -370 63 -7452 -280 63 -7440 minecraft:stone_bricks",
        "fill -370 64 -7452 -280 64 -7440 minecraft:spruce_planks",
        "fill -350 65 -7558 -342 69 -7550 minecraft:red_concrete hollow",
        "fill -350 65 -7548 -342 69 -7540 minecraft:blue_concrete hollow",
        "fill -338 65 -7558 -330 69 -7550 minecraft:green_concrete hollow",
        "fill -338 65 -7548 -330 69 -7540 minecraft:orange_concrete hollow",
        "fill -320 64 -7550 -320 80 -7550 minecraft:iron_bars",
        "fill -320 80 -7550 -294 80 -7550 minecraft:iron_bars",
        "fill -294 64 -7550 -294 80 -7550 minecraft:iron_bars",
        "fill -320 79 -7550 -294 79 -7550 minecraft:iron_bars",
        "setblock -307 78 -7550 minecraft:lantern",
        "setblock -350 65 -7550 minecraft:barrel",
        "setblock -338 65 -7540 minecraft:barrel",
        "setblock -300 65 -7550 minecraft:chest",
        "item replace block -300 65 -7550 container.0 with zombie:ammo 12",
        "item replace block -300 65 -7550 container.1 with zombie:fuel_can 2",
    ])
    end(bounds)

    # Quarrytown: stepped extraction pit, ore stockpiles and a small loading spur.
    bounds = (-4384, 4528, -4160, 4736)
    begin("QUARRYTOWN — open quarry and loading yard", bounds)
    lines.extend([
        "fill -4330 45 4570 -4220 45 4680 minecraft:tuff",
        "fill -4330 46 4570 -4327 62 4680 minecraft:tuff_bricks",
        "fill -4223 46 4570 -4220 62 4680 minecraft:tuff_bricks",
        "fill -4327 46 4570 -4223 62 4573 minecraft:tuff_bricks",
        "fill -4327 46 4677 -4223 62 4680 minecraft:tuff_bricks",
        "fill -4318 46 4582 -4232 46 4668 minecraft:gravel",
        "fill -4308 47 4592 -4242 47 4658 minecraft:stone",
        "fill -4300 48 4600 -4250 48 4650 minecraft:andesite",
        "fill -4310 63 4692 -4230 63 4692 minecraft:gravel",
        "fill -4310 64 4692 -4230 64 4692 minecraft:rail",
        "setblock -4300 64 4692 minecraft:blast_furnace",
        "setblock -4288 64 4692 minecraft:barrel",
        "setblock -4260 64 4692 minecraft:anvil",
        "fill -4310 63 4552 -4230 63 4552 minecraft:gravel",
        "setblock -4300 64 4552 minecraft:campfire[lit=true]",
    ])
    end(bounds)

    # Redfield: irrigated crop plots, fenced orchard and a stocked barn.
    bounds = (2592, 5920, 2784, 6112)
    begin("REDFIELD — farmstead and food fields", bounds)
    lines.extend([
        "fill 2630 62 5960 2720 62 6040 minecraft:dirt",
        "fill 2630 63 5960 2720 63 6040 minecraft:farmland[moisture=7]",
        "fill 2630 62 5998 2720 62 6000 minecraft:water",
        "fill 2630 63 5998 2720 63 6000 minecraft:water",
        "fill 2628 63 5958 2722 63 5958 minecraft:oak_fence",
        "fill 2628 63 6042 2722 63 6042 minecraft:oak_fence",
        "fill 2628 63 5958 2628 63 6042 minecraft:oak_fence",
        "fill 2722 63 5958 2722 63 6042 minecraft:oak_fence",
    ])
    for x in range(2632, 2720, 4):
        for z in list(range(5964, 5996, 4)) + list(range(6004, 6038, 4)):
            lines.append(f"setblock {x} 64 {z} minecraft:wheat[age=7]")
    lines.extend([
        "fill 2734 63 5980 2762 70 6010 minecraft:oak_planks hollow",
        "fill 2735 64 5981 2761 69 6009 minecraft:air",
        "fill 2735 64 5981 2761 64 6009 minecraft:spruce_planks",
        "fill 2734 70 5980 2762 70 6010 minecraft:spruce_planks",
        "fill 2737 71 5980 2759 71 6010 minecraft:hay_block",
        "fill 2746 64 5980 2750 66 5980 minecraft:air",
        "setblock 2738 64 5984 minecraft:barrel",
        "setblock 2742 64 5984 minecraft:smoker",
        "setblock 2754 64 5984 minecraft:chest",
        "item replace block 2754 64 5984 container.0 with zombie:meat_can 8",
        "item replace block 2754 64 5984 container.1 with zombie:tomato_can 8",
        "setblock 2748 64 6000 minecraft:hay_block",
        "setblock 2752 64 6000 minecraft:hay_block",
    ])
    end(bounds)

    # Pinecrest: a real evergreen belt and ranger lookout beyond the settlement.
    bounds = (-2752, -4704, -2544, -4464)
    begin("PINECREST — evergreen forest and ranger lookout", bounds)
    trees = [
        (-2718, -4660, 8), (-2698, -4642, 10), (-2678, -4672, 7),
        (-2658, -4630, 9), (-2638, -4660, 11), (-2618, -4628, 8),
        (-2708, -4596, 9), (-2682, -4578, 7), (-2652, -4592, 10),
        (-2624, -4570, 8), (-2700, -4520, 9), (-2668, -4500, 11),
        (-2636, -4528, 8), (-2608, -4502, 10), (-2580, -4540, 7),
    ]
    for x, z, height in trees:
        top = 64 + height
        lines.append(f"fill {x} 64 {z} {x} {top} {z} minecraft:spruce_log[axis=y]")
        lines.append(f"fill {x - 2} {top - 2} {z - 2} {x + 2} {top} {z + 2} minecraft:spruce_leaves[persistent=true,distance=1]")
        lines.append(f"fill {x - 1} {top + 1} {z - 1} {x + 1} {top + 2} {z + 1} minecraft:spruce_leaves[persistent=true,distance=1]")
    lines.extend([
        "fill -2580 63 -4610 -2558 69 -4588 minecraft:spruce_planks hollow",
        "fill -2579 64 -4609 -2559 68 -4589 minecraft:air",
        "fill -2580 69 -4610 -2558 69 -4588 minecraft:spruce_planks",
        "fill -2572 64 -4590 -2572 76 -4590 minecraft:spruce_log[axis=y]",
        "setblock -2572 77 -4590 minecraft:lantern",
        "setblock -2574 64 -4594 minecraft:chest",
        "item replace block -2574 64 -4594 container.0 with minecraft:crossbow 1",
        "item replace block -2574 64 -4594 container.1 with zombie:ammo 8",
    ])
    end(bounds)

    # Industrial District: chemical runoff pond, tanks and a contaminated service yard.
    bounds = (-4416, -2608, -4240, -2416)
    begin("INDUSTRIAL DISTRICT — chemical spill", bounds)
    lines.extend([
        "fill -4380 59 -2560 -4300 59 -2480 minecraft:clay",
        "fill -4380 60 -2560 -4300 62 -2480 minecraft:water",
        "fill -4382 63 -2562 -4298 63 -2558 minecraft:lime_concrete",
        "fill -4382 63 -2482 -4298 63 -2478 minecraft:lime_concrete",
        "fill -4368 63 -2548 -4352 74 -2532 minecraft:iron_block hollow",
        "fill -4367 64 -2547 -4353 73 -2533 minecraft:air",
        "fill -4332 63 -2548 -4316 70 -2532 minecraft:iron_block hollow",
        "fill -4331 64 -2547 -4317 69 -2533 minecraft:air",
        "setblock -4360 64 -2540 minecraft:barrel",
        "setblock -4324 64 -2540 minecraft:barrel",
        "setblock -4340 63 -2520 minecraft:campfire[lit=true]",
        "setblock -4340 64 -2520 minecraft:iron_bars",
        "setblock -4372 64 -2500 minecraft:blast_furnace",
    ])
    end(bounds)

    # Dry Creek: a dry wash, abandoned roadside shelter and signal fire.
    bounds = (6560, -2640, 6784, -2416)
    begin("DRY CREEK — washout and survivor camp", bounds)
    lines.extend([
        "fill 6620 60 -2580 6700 60 -2460 minecraft:gravel",
        "fill 6620 61 -2580 6700 61 -2460 minecraft:coarse_dirt",
        "fill 6620 62 -2580 6700 62 -2577 minecraft:orange_terracotta",
        "fill 6620 62 -2463 6700 62 -2460 minecraft:orange_terracotta",
        "fill 6640 63 -2530 6660 68 -2510 minecraft:dead_bush replace",
        "fill 6668 63 -2524 6688 68 -2504 minecraft:dead_bush replace",
        "fill 6630 63 -2498 6650 67 -2480 minecraft:oak_planks hollow",
        "fill 6631 64 -2497 6649 66 -2481 minecraft:air",
        "fill 6630 67 -2498 6650 67 -2480 minecraft:dark_oak_planks",
        "setblock 6634 64 -2494 minecraft:barrel",
        "setblock 6644 64 -2494 minecraft:smoker",
        "setblock 6654 63 -2490 minecraft:campfire[lit=true]",
        "setblock 6656 64 -2490 minecraft:lantern",
    ])
    end(bounds)

    # West Metro: maintenance sidings and a derailed carriage.
    bounds = (-7680, -4352, -7377, -4176)
    begin("WEST METRO — rail yard and derailed carriage", bounds)
    lines.extend([
        "fill -7660 63 -4300 -7380 63 -4300 minecraft:gravel",
        "fill -7660 64 -4300 -7380 64 -4300 minecraft:rail",
        "fill -7660 63 -4288 -7380 63 -4288 minecraft:gravel",
        "fill -7660 64 -4288 -7380 64 -4288 minecraft:rail",
        "fill -7660 63 -4312 -7380 63 -4312 minecraft:gravel",
        "fill -7660 64 -4312 -7380 64 -4312 minecraft:rail",
        "fill -7510 64 -4320 -7480 67 -4280 minecraft:gray_concrete hollow",
        "fill -7509 65 -4319 -7481 66 -4281 minecraft:air",
        "fill -7512 64 -4318 -7482 64 -4282 minecraft:iron_block",
        "fill -7500 68 -4324 -7490 68 -4276 minecraft:iron_block",
        "fill -7504 65 -4322 -7502 66 -4322 minecraft:light_blue_stained_glass",
        "fill -7488 65 -4278 -7486 66 -4278 minecraft:light_blue_stained_glass",
        "setblock -7500 64 -4300 minecraft:lever",
        "setblock -7480 64 -4312 minecraft:barrel",
        "setblock -7460 64 -4288 minecraft:lantern",
    ])
    end(bounds)

    # Central Metro: fortified evacuation square and a radio command post.
    bounds = (128, 128, 320, 320)
    begin("CENTRAL METRO — evacuation square and radio post", bounds)
    lines.extend([
        "fill 176 63 176 256 63 256 minecraft:gray_concrete",
        "fill 216 64 176 216 64 256 minecraft:yellow_concrete",
        "fill 176 64 216 256 64 216 minecraft:yellow_concrete",
        "fill 188 64 188 244 64 190 minecraft:polished_andesite",
        "fill 188 64 242 244 64 244 minecraft:polished_andesite",
        "fill 188 64 190 190 64 242 minecraft:polished_andesite",
        "fill 242 64 190 244 64 242 minecraft:polished_andesite",
        "fill 202 64 202 230 68 230 minecraft:stone_bricks hollow",
        "fill 203 65 203 229 67 229 minecraft:air",
        "fill 202 68 202 230 68 230 minecraft:iron_block",
        "setblock 216 65 216 minecraft:beacon",
        "setblock 212 65 216 minecraft:respawn_anchor",
        "setblock 220 65 216 minecraft:respawn_anchor",
        "setblock 206 65 206 minecraft:chest",
        "item replace block 206 65 206 container.0 with zombie:ammo 16",
        "item replace block 206 65 206 container.1 with zombie:bandage 4",
        "setblock 226 65 226 minecraft:barrel",
        "setblock 216 69 216 minecraft:lightning_rod",
        "fill 184 64 184 196 66 184 minecraft:iron_bars",
        "fill 236 64 236 248 66 236 minecraft:iron_bars",
    ])
    end(bounds)

    # West Borough: a bus depot and a damaged public transport shelter.
    bounds = (6112, -64, 6320, 64)
    begin("WEST BOROUGH — bus depot", bounds)
    lines.extend([
        "fill 6128 63 -56 6320 63 56 minecraft:gray_concrete",
        "fill 6132 64 -48 6132 64 48 minecraft:white_concrete",
        "fill 6200 64 -44 6214 67 -30 minecraft:blue_concrete hollow",
        "fill 6201 65 -43 6213 66 -31 minecraft:air",
        "fill 6202 65 -31 6212 66 -31 minecraft:light_blue_stained_glass",
        "fill 6208 63 -24 6210 63 32 minecraft:gray_concrete",
        "fill 6208 64 -24 6210 64 32 minecraft:rail",
        "fill 6230 64 -44 6244 67 -30 minecraft:yellow_concrete hollow",
        "fill 6231 65 -43 6243 66 -31 minecraft:air",
        "fill 6232 65 -31 6242 66 -31 minecraft:light_blue_stained_glass",
        "setblock 6190 64 0 minecraft:barrel",
        "setblock 6194 64 0 minecraft:lantern",
        "setblock 6248 64 0 minecraft:chest",
        "item replace block 6248 64 0 container.0 with zombie:hardtack 6",
    ])
    end(bounds)

    # East Metro: a controlled road gate with inspection booths and barriers.
    bounds = (7632, 6400, 7856, 6640)
    begin("EAST METRO — quarantine gate", bounds)
    lines.extend([
        "fill 7690 63 6420 7700 63 6600 minecraft:gray_concrete",
        "fill 7695 64 6420 7695 64 6600 minecraft:yellow_concrete",
        "fill 7682 63 6480 7708 63 6540 minecraft:polished_deepslate",
        "fill 7684 64 6482 7706 64 6538 minecraft:gray_concrete",
        "fill 7680 64 6492 7680 68 6528 minecraft:iron_bars",
        "fill 7710 64 6492 7710 68 6528 minecraft:iron_bars",
        "fill 7686 64 6490 7704 67 6500 minecraft:stone_bricks hollow",
        "fill 7687 65 6491 7703 66 6499 minecraft:air",
        "fill 7686 67 6490 7704 67 6500 minecraft:iron_block",
        "setblock 7690 65 6494 minecraft:barrel",
        "setblock 7700 65 6494 minecraft:chest",
        "item replace block 7700 65 6494 container.0 with zombie:ammo 8",
        "setblock 7695 68 6495 minecraft:lantern",
        "fill 7688 64 6520 7702 64 6522 minecraft:iron_bars",
    ])
    end(bounds)

    return "\n".join(lines).rstrip() + "\n"


def main():
    WORLD.mkdir(parents=True, exist_ok=True)

    # Strip old generated regions first so reruns never duplicate furniture.
    city_texts = {}
    all_shells = []
    for city, index, themes in CITY_SPECS:
        city_path = WORLD / f"city_{city}.mcfunction"
        building_path = WORLD / f"buildings_{index:02d}.mcfunction"
        if not city_path.is_file() or not building_path.is_file():
            raise FileNotFoundError(f"Missing city/building function for {city}")
        city_text = strip_generated(city_path.read_text(encoding="utf-8"))
        building_text = strip_generated(building_path.read_text(encoding="utf-8"))
        city_path.write_text(city_text, encoding="utf-8")
        building_path.write_text(building_text, encoding="utf-8")
        city_texts[city] = city_text
        shells = parse_shells(city_text)
        if not shells:
            raise RuntimeError(f"No building shells found in city_{city}.mcfunction")
        for shell in shells:
            shell["city"] = city
        all_shells.extend(shells)

    if len(all_shells) != 396:
        raise RuntimeError(f"Expected 396 generated building shells, found {len(all_shells)}")

    occupied = occupied_positions()
    street_count = 0
    building_detail_count = 0

    # Add lit corners, crossings and pedestrian furnishing to all fifteen hubs.
    for city, index, themes in CITY_SPECS:
        city_path = WORLD / f"city_{city}.mcfunction"
        detail = city_streetscape(city_texts[city], occupied)
        city_path.write_text(
            insert_before_unload(city_texts[city], "\n".join(detail), CITY_BEGIN, CITY_END),
            encoding="utf-8"
        )
        street_count += len(detail)

    # Every one of the 396 shells receives a role-specific room layout and rooftop service kit.
    for city, index, themes in CITY_SPECS:
        building_path = WORLD / f"buildings_{index:02d}.mcfunction"
        city_buildings = [b for b in all_shells if b["city"] == city]
        details = []
        for number, building in enumerate(city_buildings):
            theme = themes[number % len(themes)]
            details.append(f"# {city} building {number + 1}: {theme} floor plan")
            details.extend(building_detail(building, number, theme, occupied))
            loot_item, loot_count = LOOT[theme]
            x, y, z = building["x1"] + 3, building["y1"] + 1, building["z1"] + 12
            if add_setblock(details, occupied, x, y, z, "minecraft:barrel"):
                details.append(f"item replace block {x} {y} {z} container.0 with {loot_item} {loot_count}")
            building_detail_count += 1

        original = strip_generated(building_path.read_text(encoding="utf-8"))
        building_path.write_text(
            insert_before_unload(original, "\n".join(details), BUILDING_BEGIN, BUILDING_END),
            encoding="utf-8"
        )

    landmark_path = WORLD / "landmarks.mcfunction"
    landmark_path.write_text(build_landmarks(), encoding="utf-8")

    print(
        f"Completed world detail generation: {len(all_shells)} buildings, "
        f"{street_count} streetscape commands, 15 role-based building sets, "
        f"and 13 regional landmarks.",
        flush=True
    )


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generate city-role loot tables and inject randomized loot into secondary buildings."""
from __future__ import annotations

import json
import re
import shutil
import sys
from pathlib import Path

CITY_TABLES = {
    "buildings_01": "provisions",
    "buildings_02": "medical",
    "buildings_03": "fishing",
    "buildings_04": "quarry",
    "buildings_05": "residential",
    "buildings_06": "military",
    "buildings_07": "lakeside",
    "buildings_08": "fuel",
    "buildings_09": "industrial",
    "buildings_10": "garrison",
    "buildings_11": "transit",
    "buildings_12": "residential",
    "buildings_13": "metro",
    "buildings_14": "metro_military",
    "buildings_15": "east_metro",
}

# (item id, weight, minimum stack, maximum stack)
LOOT = {
    "provisions": [
        ("zombie:tomato_can", 6, 1, 3), ("zombie:meat_can", 4, 1, 2),
        ("minecraft:bread", 8, 2, 5), ("zombie:hardtack", 7, 2, 6),
        ("zombie:bandage", 3, 1, 2), ("zombie:ammo", 2, 2, 5),
        ("minecraft:torch", 3, 2, 6), ("minecraft:coal", 3, 2, 5),
    ],
    "medical": [
        ("zombie:bandage", 9, 1, 4), ("zombie:blank_syringe", 6, 1, 3),
        ("zombie:suppressant", 2, 1, 1), ("minecraft:glass_bottle", 6, 1, 4),
        ("minecraft:honey_bottle", 2, 1, 2), ("minecraft:paper", 3, 1, 4),
        ("zombie:tomato_can", 2, 1, 2),
    ],
    "fishing": [
        ("minecraft:cooked_cod", 8, 2, 5), ("minecraft:cooked_salmon", 6, 1, 4),
        ("zombie:meat_can", 4, 1, 2), ("zombie:tomato_can", 4, 1, 3),
        ("zombie:hardtack", 6, 2, 6), ("minecraft:torch", 2, 1, 3),
    ],
    "quarry": [
        ("zombie:iron_shard", 9, 2, 8), ("minecraft:iron_ingot", 4, 1, 3),
        ("zombie:engine", 1, 1, 1), ("zombie:fuel_can", 2, 1, 2),
        ("zombie:ammo", 3, 2, 6), ("minecraft:coal", 5, 2, 8),
        ("minecraft:redstone", 3, 1, 5),
    ],
    "residential": [
        ("minecraft:bread", 8, 2, 5), ("zombie:meat_can", 5, 1, 2),
        ("zombie:tomato_can", 5, 1, 3), ("zombie:hardtack", 6, 2, 6),
        ("zombie:bandage", 3, 1, 2), ("minecraft:torch", 2, 2, 5),
        ("minecraft:iron_nugget", 2, 2, 6),
    ],
    "military": [
        ("zombie:ammo", 9, 3, 9), ("minecraft:iron_ingot", 4, 1, 3),
        ("zombie:bandage", 4, 1, 3), ("minecraft:arrow", 3, 4, 12),
        ("minecraft:crossbow", 1, 1, 1), ("zombie:k47", 1, 1, 1),
        ("zombie:v9", 1, 1, 1), ("minecraft:shield", 2, 1, 1),
    ],
    "lakeside": [
        ("minecraft:cooked_cod", 8, 2, 5), ("minecraft:cooked_salmon", 8, 2, 5),
        ("minecraft:salmon", 3, 1, 3), ("zombie:tomato_can", 4, 1, 3),
        ("zombie:hardtack", 4, 2, 5), ("minecraft:lantern", 2, 1, 2),
    ],
    "fuel": [
        ("zombie:engine", 1, 1, 1), ("zombie:fuel_can", 5, 1, 2),
        ("zombie:iron_shard", 8, 2, 8), ("zombie:ammo", 3, 2, 6),
        ("minecraft:iron_ingot", 4, 1, 3), ("minecraft:redstone", 2, 1, 4),
        ("minecraft:coal", 5, 3, 8),
    ],
    "industrial": [
        ("zombie:mutant_flesh", 4, 1, 3), ("zombie:iron_shard", 9, 2, 8),
        ("zombie:ammo", 4, 2, 7), ("zombie:fuel_can", 2, 1, 2),
        ("minecraft:iron_ingot", 4, 1, 3), ("minecraft:redstone", 3, 1, 5),
        ("zombie:stabilizer", 1, 1, 1),
    ],
    "garrison": [
        ("zombie:ammo", 9, 4, 12), ("zombie:city_map", 3, 1, 1),
        ("zombie:bandage", 4, 1, 3), ("minecraft:iron_ingot", 4, 1, 4),
        ("minecraft:crossbow", 1, 1, 1), ("zombie:k47", 1, 1, 1),
        ("minecraft:shield", 2, 1, 1),
    ],
    "transit": [
        ("zombie:city_map", 5, 1, 1), ("zombie:blank_syringe", 4, 1, 2),
        ("minecraft:paper", 8, 2, 6), ("zombie:ammo", 2, 2, 5),
        ("zombie:bandage", 3, 1, 2), ("minecraft:compass", 1, 1, 1),
        ("minecraft:clock", 1, 1, 1),
    ],
    "metro": [
        ("zombie:ammo", 8, 2, 8), ("zombie:city_map", 3, 1, 1),
        ("minecraft:iron_ingot", 5, 1, 4), ("minecraft:redstone", 4, 2, 6),
        ("zombie:bandage", 3, 1, 2), ("zombie:tomato_can", 3, 1, 2),
        ("minecraft:compass", 1, 1, 1),
    ],
    "metro_military": [
        ("zombie:ammo", 8, 3, 10), ("zombie:bandage", 4, 1, 3),
        ("minecraft:iron_ingot", 4, 1, 4), ("minecraft:redstone", 4, 2, 6),
        ("zombie:city_map", 2, 1, 1), ("minecraft:crossbow", 1, 1, 1),
        ("zombie:m60", 1, 1, 1),
    ],
    "east_metro": [
        ("zombie:suppressant", 2, 1, 1), ("zombie:tomato_can", 6, 1, 3),
        ("zombie:ammo", 4, 2, 7), ("zombie:bandage", 4, 1, 3),
        ("zombie:blank_syringe", 4, 1, 3), ("zombie:meat_can", 4, 1, 2),
        ("zombie:stabilizer", 1, 1, 1), ("zombie:city_map", 2, 1, 1),
    ],
}

ITEM_ROW = re.compile(
    r"^item replace block (-?[0-9]+) (-?[0-9]+) (-?[0-9]+) container[.][0-9]+ with [a-z0-9_:]+ [0-9]+$"
)


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit("Usage: generate_city_loot.py <source-datapacks-dir> <output-dir>")
    source, output = Path(sys.argv[1]), Path(sys.argv[2])
    if output.exists():
        shutil.rmtree(output)
    output.parent.mkdir(parents=True, exist_ok=True)
    shutil.copytree(source, output)

    data_pack = output / "zombie"
    functions = data_pack / "data" / "zombie" / "function" / "world"
    total_chests = 0
    for name, table in CITY_TABLES.items():
        function_file = functions / f"{name}.mcfunction"
        lines = function_file.read_text(encoding="utf-8").splitlines()
        seen: set[str] = set()
        rewritten: list[str] = []
        for line in lines:
            match = ITEM_ROW.match(line)
            if not match:
                rewritten.append(line)
                continue
            position = " ".join(match.group(i) for i in range(1, 4))
            if position not in seen:
                rewritten.append(f"loot insert {position} loot zombie:chests/{table}")
                seen.add(position)
        if not seen:
            raise RuntimeError(f"No chest loot rows were found in {function_file}")
        function_file.write_text(chr(10).join(rewritten) + chr(10), encoding="utf-8")
        total_chests += len(seen)

    loot_root = data_pack / "data" / "zombie" / "loot_table" / "chests"
    loot_root.mkdir(parents=True, exist_ok=True)
    for name, entries in LOOT.items():
        payload = {
            "type": "minecraft:chest",
            "pools": [{
                "rolls": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0},
                "entries": [{
                    "type": "minecraft:item",
                    "name": item,
                    "weight": weight,
                    "functions": [{
                        "function": "minecraft:set_count",
                        "count": {"type": "minecraft:uniform", "min": minimum, "max": maximum},
                    }],
                } for item, weight, minimum, maximum in entries],
            }],
        }
        (loot_root / f"{name}.json").write_text(
            json.dumps(payload, ensure_ascii=False, indent=2) + chr(10), encoding="utf-8"
        )

    print(f"Generated {len(LOOT)} role-specific loot tables for {total_chests} building chests.")


if __name__ == "__main__":
    main()

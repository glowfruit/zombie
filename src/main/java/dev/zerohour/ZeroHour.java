package dev.zerohour;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ZeroHour implements ModInitializer {
    public static final String MOD_ID = "zombie";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item V9 = item("v9", 1);
    public static final Item K47 = item("k47", 1);
    public static final Item M60 = item("m60", 1);
    public static final Item M24 = item("m24", 1);
    public static final Item S14 = item("s14", 1);
    public static final Item H50 = item("h50", 1);
    public static final Item P12 = item("p12", 1);
    public static final Item D12 = item("d12", 1);
    public static final Item A12 = item("a12", 1);
    public static final Item AMMO = item("ammo", 64);
    public static final Item IRON_SHARD = item("iron_shard", 64);
    public static final Item TOMATO_CAN = item("tomato_can", 16);
    public static final Item MEAT_CAN = item("meat_can", 16);
    public static final Item HARDTACK = item("hardtack", 64);
    public static final Item RAW_STEW = item("raw_stew", 16);
    public static final Item MEAT_STEW = item("meat_stew", 16);
    public static final Item BANDAGE = item("bandage", 16);
    public static final Item BLANK_SYRINGE = item("blank_syringe", 16);
    public static final Item BLOOD_SYRINGE = item("blood_syringe", 16);
    public static final Item SUPPRESSANT = item("suppressant", 16);
    public static final Item MUTANT_FLESH = item("mutant_flesh", 16);
    public static final Item STABILIZER = item("stabilizer", 16);
    public static final Item ENGINEERING_TABLE = item("engineering_table", 64);
    public static final Item ENGINE = item("engine", 1);
    public static final Item MOTORCYCLE = item("motorcycle", 1);

    private static Item item(String path, int stackSize) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, path);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item value = new Item(new Item.Properties().setId(key).stacksTo(stackSize));
        return Registry.register(BuiltInRegistries.ITEM, id, value);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("ZERO HOUR: Infection Protocol item registry initialized.");
    }
}

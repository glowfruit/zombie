package dev.zerohour;

import net.minecraft.world.item.SpyglassItem;

public final class GunItem extends SpyglassItem {
    private final boolean sniper;

    public GunItem(Properties properties, boolean sniper) {
        super(properties);
        this.sniper = sniper;
    }

    public boolean isSniper() {
        return sniper;
    }
}

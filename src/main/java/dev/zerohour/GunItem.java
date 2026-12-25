package dev.zerohour;

import net.minecraft.world.item.SpyglassItem;

/** A firearm item with server-authoritative weapon tuning and reload settings. */
public final class GunItem extends SpyglassItem {
    private final String gunId;
    private final boolean sniper;

    public GunItem(Properties properties, String gunId, boolean sniper) {
        super(properties);
        this.gunId = gunId;
        this.sniper = sniper;
    }

    public String gunId() {
        return gunId;
    }

    public boolean isSniper() {
        return sniper;
    }

    public boolean isShotgun() {
        return gunId.equals("p12") || gunId.equals("d12") || gunId.equals("a12");
    }

    public int magazineSize() {
        return switch (gunId) {
            case "v9" -> 24;
            case "k47" -> 30;
            case "m60" -> 60;
            case "m24" -> 5;
            case "s14" -> 10;
            case "h50" -> 5;
            case "p12" -> 8;
            case "d12" -> 2;
            case "a12" -> 20;
            default -> 1;
        };
    }

    public int reloadTicks() {
        return switch (gunId) {
            case "v9", "k47", "a12" -> 32;
            case "m60" -> 48;
            case "m24", "p12" -> 42;
            case "s14" -> 38;
            case "h50" -> 58;
            case "d12" -> 26;
            default -> 40;
        };
    }

    public int fireDelayTicks() {
        return switch (gunId) {
            case "v9" -> 3;
            case "k47" -> 4;
            case "m60", "a12" -> 2;
            case "s14" -> 5;
            case "p12" -> 12;
            case "d12" -> 18;
            case "m24" -> 20;
            default -> 30;
        };
    }

    public float recoilPitch() {
        return switch (gunId) {
            case "v9" -> 0.45F;
            case "k47" -> 0.85F;
            case "m60" -> 0.62F;
            case "m24" -> 1.35F;
            case "s14" -> 1.0F;
            case "h50" -> 2.35F;
            case "p12" -> 1.45F;
            case "d12" -> 1.9F;
            case "a12" -> 1.05F;
            default -> 0.6F;
        };
    }

    public float recoilYaw() {
        return switch (gunId) {
            case "m60", "h50", "d12" -> 0.28F;
            case "p12", "a12", "k47" -> 0.18F;
            default -> 0.10F;
        };
    }

    public int pelletsPerShot() {
        return isShotgun() ? 8 : 1;
    }

    public float spread() {
        if (isSniper()) return gunId.equals("h50") ? 0.0015F : 0.0025F;
        if (isShotgun()) return gunId.equals("d12") ? 0.105F : 0.085F;
        return gunId.equals("m60") || gunId.equals("a12") ? 0.018F : 0.010F;
    }
}

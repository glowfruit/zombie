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

    /** Only the SMG, assault rifle, LMG and automatic shotgun fire while held. */
    public boolean isAutomatic() {
        return gunId.equals("v9") || gunId.equals("k47")
                || gunId.equals("m60") || gunId.equals("a12");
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
            case "h50" -> 24;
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

    /** Hip-fire is less accurate; aiming through the optic tightens the shot cone. */
    public float spread(boolean aiming) {
        float base = isSniper()
                ? (gunId.equals("h50") ? 0.0015F : 0.0025F)
                : (isShotgun()
                    ? (gunId.equals("d12") ? 0.105F : 0.085F)
                    : (gunId.equals("m60") || gunId.equals("a12") ? 0.018F : 0.010F));
        if (isSniper()) return aiming ? base : base * 4.0F;
        if (isShotgun()) return aiming ? base * 0.88F : base;
        return aiming ? base * 0.52F : base;
    }

    public double damage() {
        return switch (gunId) {
            case "v9" -> 5.0D;
            case "k47" -> 8.0D;
            case "m60" -> 6.0D;
            case "m24" -> 22.0D;
            case "s14" -> 14.0D;
            case "h50" -> 30.0D;
            case "p12" -> 16.0D;
            case "d12" -> 20.0D;
            case "a12" -> 12.0D;
            default -> 4.0D;
        };
    }

    public double maxRange() {
        return switch (gunId) {
            case "h50" -> 120.0D;
            case "m24" -> 100.0D;
            case "s14" -> 85.0D;
            case "k47" -> 48.0D;
            case "m60" -> 40.0D;
            case "v9" -> 28.0D;
            case "p12" -> 12.0D;
            case "a12" -> 10.0D;
            default -> 8.0D;
        };
    }

    public double headshotMultiplier() {
        if (isSniper()) return 2.0D;
        if (isShotgun()) return 1.35D;
        return 1.65D;
    }
}

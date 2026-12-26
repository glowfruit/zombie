package dev.zerohour.client;

import dev.zerohour.GunItem;
import dev.zerohour.MotorcycleItem;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.animal.equine.Horse;

/** Weapon optic, ammunition counter and reload feedback. */
public final class AimingHud {
    private AimingHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("zombie", "weapon_reticle"),
                AimingHud::render
        );
    }

    private static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        int cx = width / 2;
        int cy = height / 2;

        if (mc.player.getVehicle() instanceof Horse bike
                && bike.entityTags().contains("zh_motorcycle")) {
            int fuel = MotorcycleItem.fuelLevel(bike);
            int percent = Math.max(0, Math.min(100,
                    Math.round(100.0F * fuel / MotorcycleItem.maximumFuel())));
            String dashboard = "오토바이   연료 " + percent + "%   H 경적   L 전조등";
            graphics.text(mc.font, dashboard,
                    cx - mc.font.width(dashboard) / 2, height - 42, 0xFFFFD28A);
            graphics.fill(cx - 62, height - 30, cx + 62, height - 26, 0xCC17191A);
            graphics.fill(cx - 61, height - 29,
                    cx - 61 + Math.round(122 * percent / 100.0F), height - 27,
                    percent > 20 ? 0xFFE0A45B : 0xFFFF4B40);
        }

        if (mc.player.getMainHandItem().getItem() instanceof GunItem heldGun) {
            int remaining = ZeroHourClient.reloadTicksRemaining(mc);
            int magazine = ZeroHourClient.syncedMagazine(heldGun);
            int capacity = ZeroHourClient.syncedCapacity(heldGun);
            int reserve = ZeroHourClient.syncedReserve(heldGun);
            String ammoText = heldGun.gunId().toUpperCase()
                    + "  " + magazine + "/" + capacity
                    + "   예비 " + reserve
                    + "   " + (heldGun.isAutomatic() ? "AUTO" : "SEMI");
            graphics.text(mc.font, ammoText,
                    cx - mc.font.width(ammoText) / 2, height - 28, 0xFFE8E2D2);

            if (remaining > 0) {
                int barWidth = 88;
                float progress = 1.0F - remaining / (float) heldGun.reloadTicks();
                graphics.fill(cx - barWidth / 2, cy + 38, cx + barWidth / 2, cy + 42, 0xCC17191A);
                graphics.fill(cx - barWidth / 2 + 1, cy + 39,
                        cx - barWidth / 2 + 1 + (int) ((barWidth - 2) * progress), cy + 41, 0xFFE0A45B);
                graphics.text(mc.font, "재장전 중", cx - mc.font.width("재장전 중") / 2,
                        cy + 27, 0xFFFFD6A0);
            }
        }

        if (mc.player.isUsingItem()) {
            ItemStack used = mc.player.getUseItem();
            if (used.getItem() instanceof GunItem gun) {
                if (!gun.isSniper()) {
                    // Red-dot optic for every non-sniper firearm.
                    int red = 0xFFFF3C32;
                    graphics.fill(cx - 2, cy - 2, cx + 3, cy + 3, red);
                    graphics.fill(cx - 10, cy, cx - 6, cy + 1, 0xCFFF5D52);
                    graphics.fill(cx + 6, cy, cx + 10, cy + 1, 0xCFFF5D52);
                    graphics.fill(cx, cy - 10, cx + 1, cy - 6, 0xCFFF5D52);
                    graphics.fill(cx, cy + 6, cx + 1, cy + 10, 0xCFFF5D52);
                } else {
                    // Four-times scope: shaded lens corners and a graduated reticle.
                    int dark = 0xB8000000;
                    graphics.fill(0, 0, cx - 110, cy - 110, dark);
                    graphics.fill(cx + 110, 0, width, cy - 110, dark);
                    graphics.fill(0, cy + 110, cx - 110, height, dark);
                    graphics.fill(cx + 110, cy + 110, width, height, dark);

                    int line = 0xDDE6E0C8;
                    graphics.fill(cx - 90, cy, cx - 7, cy + 1, line);
                    graphics.fill(cx + 7, cy, cx + 90, cy + 1, line);
                    graphics.fill(cx, cy - 90, cx + 1, cy - 7, line);
                    graphics.fill(cx, cy + 7, cx + 1, cy + 90, line);
                    graphics.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFFFFD6A0);
                    for (int i = 1; i <= 4; i++) {
                        int offset = i * 18;
                        graphics.fill(cx - 5, cy - offset, cx + 6, cy - offset + 1, line);
                        graphics.fill(cx - 5, cy + offset, cx + 6, cy + offset + 1, line);
                        graphics.fill(cx - offset, cy - 5, cx - offset + 1, cy + 6, line);
                        graphics.fill(cx + offset, cy - 5, cx + offset + 1, cy + 6, line);
                    }
                }
            }
        }

        if (ZeroHourClient.hitMarkerActive(mc)) {
            int marker = 0xF5FFFFFF;
            graphics.fill(cx - 7, cy - 7, cx - 4, cy - 4, marker);
            graphics.fill(cx + 4, cy - 7, cx + 7, cy - 4, marker);
            graphics.fill(cx - 7, cy + 4, cx - 4, cy + 7, marker);
            graphics.fill(cx + 4, cy + 4, cx + 7, cy + 7, marker);
        }
    }
}

package dev.zerohour.client;

import dev.zerohour.GunItem;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Reticle for firearm aim mode: red dot for general weapons, fine crosshair for 4x rifles. */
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
        if (mc.player == null || !mc.player.isUsingItem()) return;

        ItemStack used = mc.player.getUseItem();
        if (!(used.getItem() instanceof GunItem gun)) return;

        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int cy = mc.getWindow().getGuiScaledHeight() / 2;

        if (!gun.isSniper()) {
            // Red-dot optic: compact emitter dot with four short hash marks.
            int red = 0xFFFF3C32;
            graphics.fill(cx - 2, cy - 2, cx + 3, cy + 3, red);
            graphics.fill(cx - 10, cy, cx - 6, cy + 1, 0xCFFF5D52);
            graphics.fill(cx + 6, cy, cx + 10, cy + 1, 0xCFFF5D52);
            graphics.fill(cx, cy - 10, cx + 1, cy - 6, 0xCFFF5D52);
            graphics.fill(cx, cy + 6, cx + 1, cy + 10, 0xCFFF5D52);
        } else {
            // 4x scope: darkened lens corners, fine graduated crosshair and centre pip.
            int dark = 0xB8000000;
            graphics.fill(0, 0, cx - 110, cy - 110, dark);
            graphics.fill(cx + 110, 0, mc.getWindow().getGuiScaledWidth(), cy - 110, dark);
            graphics.fill(0, cy + 110, cx - 110, mc.getWindow().getGuiScaledHeight(), dark);
            graphics.fill(cx + 110, cy + 110, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), dark);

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

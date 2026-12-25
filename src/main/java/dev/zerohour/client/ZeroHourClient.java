package dev.zerohour.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zerohour.GunFirePayload;
import dev.zerohour.GunItem;
import dev.zerohour.GunReloadPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ZeroHourClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("zombie", "weapons"));
    private static final KeyMapping RELOAD_KEY =
            new KeyMapping("key.zombie.reload", InputConstants.KEY_R, CATEGORY);

    private static long nextShotTick;
    private static long localReloadFinishTick = -1L;
    private static float recoilPitchRecovery;
    private static float recoilYawRecovery;

    @Override
    public void onInitializeClient() {
        AimingHud.register();
        KeyMappingHelper.registerKeyMapping(RELOAD_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                nextShotTick = 0L;
                localReloadFinishTick = -1L;
                recoilPitchRecovery = 0.0F;
                recoilYawRecovery = 0.0F;
                return;
            }

            // Smoothly settle the view after each shot.
            if (recoilPitchRecovery > 0.0F) {
                float recovery = Math.min(0.18F, recoilPitchRecovery);
                client.player.setXRot(Math.min(89.5F, client.player.getXRot() + recovery));
                recoilPitchRecovery -= recovery;
            }
            if (recoilYawRecovery != 0.0F) {
                float recovery = Math.max(-0.045F, Math.min(0.045F, recoilYawRecovery));
                client.player.setYRot(client.player.getYRot() + recovery);
                recoilYawRecovery -= recovery;
            }

            if (client.screen != null) return;

            if (RELOAD_KEY.consumeClick()) {
                if (client.player.getMainHandItem().getItem() instanceof GunItem gun) {
                    ClientPlayNetworking.send(new GunReloadPayload(0));
                    localReloadFinishTick = client.level.getGameTime() + gun.reloadTicks();
                } else {
                    client.player.displayClientMessage(Component.literal("재장전할 총을 주무기에 들어야 한다."), true);
                }
            }

            if (client.options.keyAttack.isDown()
                    && client.player.getMainHandItem().getItem() instanceof GunItem gun) {
                long now = client.level.getGameTime();
                if (now >= nextShotTick) {
                    ClientPlayNetworking.send(new GunFirePayload(0));
                    nextShotTick = now + gun.fireDelayTicks();

                    // Local view kick; server still validates ammunition, cadence and hit results.
                    float pitch = gun.recoilPitch();
                    float yaw = (client.player.getRandom().nextFloat() - 0.5F) * gun.recoilYaw() * 2.0F;
                    client.player.setXRot(Math.max(-89.5F, Math.min(89.5F, client.player.getXRot() - pitch)));
                    client.player.setYRot(client.player.getYRot() + yaw);
                    recoilPitchRecovery += pitch;
                    recoilYawRecovery -= yaw;
                }
            } else if (!client.options.keyAttack.isDown()) {
                nextShotTick = Math.min(nextShotTick, client.level.getGameTime());
            }
        });
    }

    public static int reloadTicksRemaining(Minecraft client) {
        if (client.level == null || localReloadFinishTick < 0L) return 0;
        long remaining = localReloadFinishTick - client.level.getGameTime();
        if (remaining <= 0L) {
            localReloadFinishTick = -1L;
            return 0;
        }
        return (int) remaining;
    }
}

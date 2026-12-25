package dev.zerohour.client;

import dev.zerohour.GunFirePayload;
import dev.zerohour.GunItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class ZeroHourClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AimingHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;
            // Server-side cadence is authoritative; holding left mouse fires continuously.
            if (client.options.keyAttack.isDown()
                    && client.player.getMainHandItem().getItem() instanceof GunItem) {
                ClientPlayNetworking.send(new GunFirePayload(0));
            }
        });
    }
}

package dev.zerohour.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zerohour.GunFirePayload;
import dev.zerohour.GunItem;
import dev.zerohour.GunReloadPayload;
import dev.zerohour.GunStatePayload;
import dev.zerohour.MotorcycleActionPayload;
import dev.zerohour.MotorcycleStatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.resources.Identifier;

public final class ZeroHourClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("zombie", "weapons"));
    private static final KeyMapping.Category VEHICLE_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("zombie", "vehicles"));
    private static final KeyMapping HORN_KEY =
            new KeyMapping("key.zombie.vehicle_horn", InputConstants.KEY_H, VEHICLE_CATEGORY);
    private static final KeyMapping LIGHTS_KEY =
            new KeyMapping("key.zombie.vehicle_lights", InputConstants.KEY_L, VEHICLE_CATEGORY);

    private static final KeyMapping RELOAD_KEY =
            new KeyMapping("key.zombie.reload", InputConstants.KEY_R, CATEGORY);

    private static long nextShotTick;
    private static long localReloadFinishTick = -1L;
    private static long hitMarkerUntil = -1L;
    private static float recoilPitchRecovery;
    private static float recoilYawRecovery;
    private static boolean attackWasDown;

    private static String syncedGunId = "";
    private static int syncedMagazine;
    private static int syncedCapacity;
    private static int syncedReserve;
    private static int motorcycleFuel;
    private static int motorcycleMaxFuel = 12000;
    private static boolean motorcycleLights;

    @Override
    public void onInitializeClient() {
        AimingHud.register();
        KeyMappingHelper.registerKeyMapping(RELOAD_KEY);
        KeyMappingHelper.registerKeyMapping(HORN_KEY);
        KeyMappingHelper.registerKeyMapping(LIGHTS_KEY);
        ClientPlayNetworking.registerGlobalReceiver(
                GunStatePayload.TYPE,
                (payload, context) -> receiveGunState(payload)
        );
        ClientPlayNetworking.registerGlobalReceiver(
                MotorcycleStatePayload.TYPE,
                (payload, context) -> {
                    motorcycleFuel = payload.fuel();
                    motorcycleMaxFuel = Math.max(1, payload.maxFuel());
                    motorcycleLights = payload.lights();
                }
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                nextShotTick = 0L;
                localReloadFinishTick = -1L;
                hitMarkerUntil = -1L;
                recoilPitchRecovery = 0.0F;
                recoilYawRecovery = 0.0F;
                attackWasDown = false;
                syncedGunId = "";
                syncedMagazine = 0;
                syncedCapacity = 0;
                syncedReserve = 0;
                motorcycleFuel = 0;
                motorcycleMaxFuel = 12000;
                motorcycleLights = false;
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

            if (client.player.getVehicle() instanceof Horse bike && isMotorcycle(bike)) {
                if (HORN_KEY.consumeClick()) {
                    ClientPlayNetworking.send(new MotorcycleActionPayload(1));
                }
                if (LIGHTS_KEY.consumeClick()) {
                    ClientPlayNetworking.send(new MotorcycleActionPayload(2));
                }
            } else {
                HORN_KEY.consumeClick();
                LIGHTS_KEY.consumeClick();
            }

            if (RELOAD_KEY.consumeClick()) {
                if (client.player.getMainHandItem().getItem() instanceof GunItem gun) {
                    ClientPlayNetworking.send(new GunReloadPayload(0));
                    localReloadFinishTick = client.level.getGameTime() + gun.reloadTicks();
                } else {
                    client.player.sendOverlayMessage(Component.literal("재장전할 총을 주무기에 들어야 한다."));
                }
            }

            boolean attackDown = client.options.keyAttack.isDown();
            if (client.player.getMainHandItem().getItem() instanceof GunItem gun) {
                long now = client.level.getGameTime();
                boolean trigger = gun.isAutomatic() ? attackDown : attackDown && !attackWasDown;
                if (trigger && now >= nextShotTick) {
                    ClientPlayNetworking.send(new GunFirePayload(0));
                    nextShotTick = now + gun.fireDelayTicks();

                    // Aiming steadies the sight picture; the server still decides damage and hits.
                    boolean aiming = client.player.isUsingItem()
                            && client.player.getUseItem().getItem() instanceof GunItem used
                            && used.gunId().equals(gun.gunId());
                    float aimControl = aiming ? 0.72F : 1.0F;
                    float pitch = gun.recoilPitch() * aimControl;
                    float yaw = (client.player.getRandom().nextFloat() - 0.5F)
                            * gun.recoilYaw() * 2.0F * aimControl;
                    client.player.setXRot(Math.max(-89.5F,
                            Math.min(89.5F, client.player.getXRot() - pitch)));
                    client.player.setYRot(client.player.getYRot() + yaw);
                    recoilPitchRecovery += pitch;
                    recoilYawRecovery -= yaw;
                }
            } else if (!attackDown) {
                nextShotTick = Math.min(nextShotTick, client.level.getGameTime());
            }
            attackWasDown = attackDown;
        });
    }

    public static boolean isMotorcycle(Horse horse) {
        return horse.getCustomName() != null
                && horse.getCustomName().getString().equals("ZERO HOUR Motorcycle");
    }

    public static int motorcycleFuelPercent() {
        return Math.max(0, Math.min(100,
                Math.round(100.0F * motorcycleFuel / Math.max(1, motorcycleMaxFuel))));
    }

    public static boolean motorcycleLightsOn() {
        return motorcycleLights;
    }

    private static void receiveGunState(GunStatePayload payload) {
        syncedGunId = payload.gunId();
        syncedMagazine = payload.magazine();
        syncedCapacity = payload.capacity();
        syncedReserve = payload.reserve();

        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            localReloadFinishTick = payload.reloadTicks() > 0
                    ? client.level.getGameTime() + payload.reloadTicks()
                    : -1L;
            if (payload.hit()) hitMarkerUntil = client.level.getGameTime() + 6L;
        }
    }

    public static boolean hasGunState(GunItem gun) {
        return gun.gunId().equals(syncedGunId);
    }

    public static int syncedMagazine(GunItem gun) {
        return hasGunState(gun) ? syncedMagazine : 0;
    }

    public static int syncedCapacity(GunItem gun) {
        return hasGunState(gun) ? syncedCapacity : gun.magazineSize();
    }

    public static int syncedReserve(GunItem gun) {
        return hasGunState(gun) ? syncedReserve : 0;
    }

    public static boolean hitMarkerActive(Minecraft client) {
        return client.level != null && client.level.getGameTime() < hitMarkerUntil;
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

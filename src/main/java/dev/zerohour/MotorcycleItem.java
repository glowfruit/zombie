package dev.zerohour;

import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

public final class MotorcycleItem extends Item {
    private static final int START_FUEL = 12000;
    private static final int MAX_FUEL = 36000;
    private static final double RIDE_SPEED = 0.34D;
    private static final double EMPTY_SPEED = 0.07D;

    public MotorcycleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.FAIL;

        if (player.getVehicle() instanceof Horse current && current.entityTags().contains("zh_motorcycle")) {
            player.stopRiding();
            player.sendSystemMessage(Component.literal("오토바이에서 내렸다."));
            return InteractionResult.SUCCESS;
        }
        if (player.isPassenger()) {
            player.sendSystemMessage(Component.literal("다른 탈것에서 먼저 내려야 한다."));
            return InteractionResult.FAIL;
        }

        Horse parked = level.getEntitiesOfClass(Horse.class, player.getBoundingBox().inflate(5.0D),
                entity -> entity.entityTags().contains("zh_motorcycle") && entity.getPassengers().isEmpty())
                .stream().findFirst().orElse(null);
        if (parked != null) {
            player.startRiding(parked);
            player.sendSystemMessage(Component.literal("오토바이에 탑승했다. W/A/S/D로 운전하고 스페이스로 점프한다."));
            return InteractionResult.SUCCESS;
        }

        Horse bike = EntityTypes.HORSE.create(serverLevel, EntitySpawnReason.COMMAND);
        if (bike == null) {
            player.sendSystemMessage(Component.literal("오토바이를 소환하지 못했다."));
            return InteractionResult.FAIL;
        }

        bike.setPos(player.getX(), player.getY(), player.getZ());
        bike.setYRot(player.getYRot());
        bike.setXRot(0.0F);
        bike.setTamed(true);
        bike.setOwner(player);
        bike.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        bike.setPersistenceRequired();
        bike.setPermanentlyInvulnerable(true);
        bike.setInvisible(true);
        bike.setCustomName(Component.literal("ZERO HOUR Motorcycle"));
        bike.setCustomNameVisible(false);
        bike.addTag("zh_motorcycle");
        setTag(bike, "zh_fuel_", START_FUEL);
        setTag(bike, "zh_fuel_tick_", level.getGameTime());
        setSpeed(bike, RIDE_SPEED);
        serverLevel.addFreshEntity(bike);

        ArmorStand visual = EntityTypes.ARMOR_STAND.create(serverLevel, EntitySpawnReason.COMMAND);
        if (visual != null) {
            visual.setPos(bike.getX(), bike.getY() - 0.65D, bike.getZ());
            visual.setYRot(bike.getYRot());
            visual.setXRot(0.0F);
            visual.setInvisible(true);
            visual.setNoGravity(true);
            visual.setPermanentlyInvulnerable(true);
            visual.setNoBasePlate(true);
            visual.setShowArms(false);
            visual.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ZeroHour.MOTORCYCLE));
            visual.addTag(visualTag(bike));
            serverLevel.addFreshEntity(visual);
        }

        player.startRiding(bike);
        serverLevel.playSound(null, bike.blockPosition(), SoundEvents.MINECART_RIDING,
                SoundSource.NEUTRAL, 0.8F, 0.7F);
        player.sendSystemMessage(Component.literal("오토바이를 꺼냈다. 연료 10분분이 들어 있다. W/A/S/D로 운전하고 스페이스로 점프한다."));
        return InteractionResult.SUCCESS;
    }

    public static void tick(Horse bike, Player rider) {
        long now = bike.level().getGameTime();
        long last = readTag(bike, "zh_fuel_tick_", now);
        int fuel = (int) readTag(bike, "zh_fuel_", START_FUEL);
        double motionX = bike.getDeltaMovement().x;
        double motionZ = bike.getDeltaMovement().z;
        boolean moving = motionX * motionX + motionZ * motionZ > 0.0004D;
        if (moving && now - last >= 20L) {
            long elapsedSeconds = (now - last) / 20L;
            fuel = Math.max(0, fuel - (int) elapsedSeconds);
            setTag(bike, "zh_fuel_", fuel);
            setTag(bike, "zh_fuel_tick_", now);
        } else if (!moving && now != last) {
            setTag(bike, "zh_fuel_tick_", now);
        }

        setSpeed(bike, fuel > 0 ? RIDE_SPEED : EMPTY_SPEED);
        if (fuel == 0 && !bike.entityTags().contains("zh_fuel_empty_notice")) {
            bike.addTag("zh_fuel_empty_notice");
            rider.sendSystemMessage(Component.literal("연료가 떨어졌다. 연료통을 사용해 보충해야 한다."));
        } else if (fuel > 0) {
            bike.removeTag("zh_fuel_empty_notice");
        }

        if (bike.level() instanceof ServerLevel level) {
            if (bike.entityTags().contains("zh_motorcycle_lights") && now % 4L == 0L) {
                net.minecraft.world.phys.Vec3 direction = bike.getLookAngle();
                for (int distance = 2; distance <= 12; distance += 2) {
                    double x = bike.getX() + direction.x * distance;
                    double y = bike.getY() + 0.55D + direction.y * distance;
                    double z = bike.getZ() + direction.z * distance;
                    level.sendParticles(ParticleTypes.END_ROD, x, y, z,
                            1, 0.015D, 0.015D, 0.015D, 0.0D);
                }
            }
            String tag = visualTag(bike);
            ArmorStand visual = level.getEntitiesOfClass(ArmorStand.class, bike.getBoundingBox().inflate(4.0D),
                    entity -> entity.entityTags().contains(tag)).stream().findFirst().orElse(null);
            if (visual != null) {
                visual.setPos(bike.getX(), bike.getY() - 0.65D, bike.getZ());
                visual.setYRot(bike.getYRot());
                visual.setYHeadRot(bike.getYRot());
            }
        }
    }

    public static int fuelLevel(Horse bike) {
        return (int) readTag(bike, "zh_fuel_", START_FUEL);
    }

    public static int maximumFuel() {
        return MAX_FUEL;
    }

    public static boolean lightsOn(Horse bike) {
        return bike.entityTags().contains("zh_motorcycle_lights");
    }

    public static void handleAction(ServerPlayer player, int action) {
        if (!(player.getVehicle() instanceof Horse bike)
                || !bike.entityTags().contains("zh_motorcycle")) {
            player.sendSystemMessage(Component.literal("오토바이에 탑승한 상태에서만 사용할 수 있다."), true);
            return;
        }
        if (action == 1) {
            player.level().playSound(null, bike.blockPosition(), SoundEvents.RAVAGER_ROAR,
                    SoundSource.NEUTRAL, 0.72F, 1.25F);
            player.sendSystemMessage(Component.literal("경적을 울렸다."), true);
        } else if (action == 2) {
            if (bike.entityTags().contains("zh_motorcycle_lights")) {
                bike.removeTag("zh_motorcycle_lights");
                player.sendSystemMessage(Component.literal("전조등을 껐다."), true);
            } else {
                bike.addTag("zh_motorcycle_lights");
                player.sendSystemMessage(Component.literal("전조등을 켰다."), true);
            }
        }
    }

    public static boolean addFuel(Horse bike, int amount) {
        int fuel = (int) readTag(bike, "zh_fuel_", START_FUEL);
        if (fuel >= MAX_FUEL) return false;
        setTag(bike, "zh_fuel_", Math.min(MAX_FUEL, fuel + amount));
        setTag(bike, "zh_fuel_tick_", bike.level().getGameTime());
        bike.removeTag("zh_fuel_empty_notice");
        setSpeed(bike, RIDE_SPEED);
        bike.level().playSound(null, bike.blockPosition(), SoundEvents.BUCKET_FILL,
                SoundSource.PLAYERS, 0.7F, 0.8F);
        return true;
    }

    private static void setSpeed(Horse bike, double speed) {
        var attribute = bike.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null) attribute.setBaseValue(speed);
    }

    private static String visualTag(Horse bike) {
        return "zh_motorcycle_visual_" + bike.getUUID().toString().replace("-", "");
    }

    private static long readTag(net.minecraft.world.entity.Entity entity, String prefix, long fallback) {
        for (String tag : entity.entityTags()) {
            if (tag.startsWith(prefix)) {
                try { return Long.parseLong(tag.substring(prefix.length())); }
                catch (NumberFormatException ignored) { return fallback; }
            }
        }
        return fallback;
    }

    private static void setTag(net.minecraft.world.entity.Entity entity, String prefix, long value) {
        for (String tag : new ArrayList<>(entity.entityTags())) {
            if (tag.startsWith(prefix)) entity.removeTag(tag);
        }
        entity.addTag(prefix + value);
    }
}

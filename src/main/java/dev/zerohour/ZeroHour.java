package dev.zerohour;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ZeroHour implements ModInitializer {
    public static final String MOD_ID = "zombie";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item V9 = gun("v9", 800, false);
    public static final Item K47 = gun("k47", 1100, false);
    public static final Item M60 = gun("m60", 1600, false);
    public static final Item M24 = gun("m24", 700, true);
    public static final Item S14 = gun("s14", 1000, true);
    public static final Item H50 = gun("h50", 500, true);
    public static final Item P12 = gun("p12", 750, false);
    public static final Item D12 = gun("d12", 450, false);
    public static final Item A12 = gun("a12", 900, false);

    public static final Item AMMO = item("ammo", 64);
    public static final Item IRON_SHARD = item("iron_shard", 64);
    public static final Item TOMATO_CAN = food("tomato_can", 16, 5, 0.30F, false);
    public static final Item MEAT_CAN = food("meat_can", 16, 8, 0.375F, false);
    public static final Item HARDTACK = food("hardtack", 64, 2, 0.25F, true);
    public static final Item RAW_STEW = item("raw_stew", 16);
    public static final Item MEAT_STEW = food("meat_stew", 16, 9, 0.5556F, false);
    public static final Item BANDAGE = register("bandage", new BandageItem(properties("bandage").stacksTo(16)));
    public static final Item BLANK_SYRINGE = item("blank_syringe", 16);
    public static final Item BLOOD_SYRINGE = item("blood_syringe", 16);
    public static final Item SUPPRESSANT = register("suppressant", new SuppressantItem(properties("suppressant").stacksTo(16)));
    public static final Item MUTANT_FLESH = item("mutant_flesh", 16);
    public static final Item STABILIZER = item("stabilizer", 16);
    public static final Item CURE = register("cure", new CureItem(properties("cure").stacksTo(1)));
    public static final Item ENGINEERING_TABLE = item("engineering_table", 64);
    public static final Item ENGINE = item("engine", 1);
    public static final Item MOTORCYCLE = register("motorcycle", new MotorcycleItem(properties("motorcycle").stacksTo(1)));
    public static final Item FUEL_CAN = register("fuel_can", new FuelCanItem(properties("fuel_can").stacksTo(16)));
    public static final Item CITY_MAP = register("city_map", new RouteMapItem(properties("city_map").stacksTo(1)));

    private static final Map<UUID, Long> LAST_SHOT = new HashMap<>();
    private static final Map<UUID, Long> LAST_GUN_SYNC = new HashMap<>();

    private static Item.Properties properties(String path) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, path));
        return new Item.Properties().setId(key);
    }

    private static Item register(String path, Item value) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, path), value);
    }

    private static Item item(String path, int stackSize) {
        return register(path, new Item(properties(path).stacksTo(stackSize)));
    }

    private static Item food(String path, int stackSize, int nutrition, float saturation, boolean fast) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
        Consumable consumable = Consumable.builder()
                .consumeSeconds(fast ? 0.4F : 1.6F)
                .build();
        return register(path, new Item(properties(path).stacksTo(stackSize).food(food.build(), consumable)));
    }

    private static Item gun(String path, int durability, boolean sniper) {
        return register(path, new GunItem(properties(path).stacksTo(1).durability(durability), path, sniper));
    }

    @Override
    public void onInitialize() {
        ZombieSystem.register();
        PayloadTypeRegistry.serverboundPlay().register(GunFirePayload.TYPE, GunFirePayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(GunReloadPayload.TYPE, GunReloadPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(GunStatePayload.TYPE, GunStatePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GunFirePayload.TYPE, (payload, context) -> fire(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(GunReloadPayload.TYPE, (payload, context) -> reload(context.player()));

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack held = player.getItemInHand(hand);
            if (!level.isClientSide() && held.is(FUEL_CAN)
                    && entity instanceof Horse bike && bike.entityTags().contains("zh_motorcycle")) {
                if (MotorcycleItem.addFuel(bike, 7200)) {
                    held.shrink(1);
                    player.sendSystemMessage(Component.literal("연료통을 주입했다. 오토바이 연료가 보충되었다."));
                } else {
                    player.sendSystemMessage(Component.literal("연료가 이미 가득 차 있다."));
                }
                return InteractionResult.SUCCESS;
            }
            if (!level.isClientSide() && held.is(BLANK_SYRINGE)
                    && entity instanceof Zombie zombie && zombie.isAlive()) {
                held.shrink(1);
                ItemStack sample = new ItemStack(BLOOD_SYRINGE);
                if (!player.getInventory().add(sample)) {
                    player.sendSystemMessage(Component.literal("인벤토리가 가득 차서 혈액 주사기를 받지 못했다."));
                    held.grow(1);
                    return InteractionResult.FAIL;
                }
                player.sendSystemMessage(Component.literal("감염체 혈액을 주사기에 채취했다."));
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickWeaponReloads(server);
            tickGunStateSync(server);
            tickInfection(server);
            tickMotorcycles(server);
        });
        LOGGER.info("ZERO HOUR 0.2.0 for Minecraft 26.4.1 loaded.");
    }

    private static void tickMotorcycles(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getVehicle() instanceof Horse bike && bike.entityTags().contains("zh_motorcycle")) {
                MotorcycleItem.tick(bike, player);
            }
        }
    }

    private static void reload(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof GunItem gun)) {
            player.sendSystemMessage(Component.literal("재장전할 총을 주무기에 들어야 한다."), true);
            return;
        }

        long now = player.level().getGameTime();
        String finishPrefix = "zh_reload_finish_" + gun.gunId() + "_";
        if (longTag(player, finishPrefix, -1L) >= now) {
            player.sendSystemMessage(Component.literal("이미 재장전 중이다."), true);
            return;
        }

        int loaded = intTag(player, "zh_mag_" + gun.gunId() + "_", 0);
        int missing = gun.magazineSize() - loaded;
        if (missing <= 0) {
            player.sendSystemMessage(Component.literal("탄창이 이미 가득 찼다."), true);
            return;
        }

        int rounds = Math.min(missing, countAmmo(player));
        if (rounds <= 0) {
            player.sendSystemMessage(Component.literal("공용 탄약이 없다."), true);
            return;
        }

        consumeAmmo(player, rounds);
        setLongTag(player, "zh_reload_rounds_" + gun.gunId() + "_", rounds);
        setLongTag(player, finishPrefix, now + gun.reloadTicks());
        player.sendSystemMessage(Component.literal("재장전 중..."), true);
        sendGunState(player, false);
    }

    private static void tickWeaponReloads(MinecraftServer server) {
        List<Item> guns = List.of(V9, K47, M60, M24, S14, H50, P12, D12, A12);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            long now = player.level().getGameTime();
            for (Item item : guns) {
                GunItem gun = (GunItem) item;
                String id = gun.gunId();
                String finishPrefix = "zh_reload_finish_" + id + "_";
                long finishAt = longTag(player, finishPrefix, -1L);
                if (finishAt < 0L || now < finishAt) continue;

                int reservedRounds = intTag(player, "zh_reload_rounds_" + id + "_", 0);
                int currentRounds = intTag(player, "zh_mag_" + id + "_", 0);
                int total = Math.min(gun.magazineSize(), currentRounds + reservedRounds);
                setLongTag(player, "zh_mag_" + id + "_", total);
                removeTagPrefix(player, finishPrefix);
                removeTagPrefix(player, "zh_reload_rounds_" + id + "_");
                player.sendSystemMessage(Component.literal(
                        gun.gunId().toUpperCase() + " 재장전 완료  [" + total + "/" + gun.magazineSize() + "]"
                ), true);
                if (player.getMainHandItem().getItem() == item) sendGunState(player, false);
            }
        }
    }

    private static void fire(ServerPlayer player) {
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof GunItem gun)) return;

        long now = player.level().getGameTime();
        String reloadPrefix = "zh_reload_finish_" + gun.gunId() + "_";
        if (longTag(player, reloadPrefix, -1L) >= now) {
            sendGunState(player, false);
            return;
        }

        int magazine = intTag(player, "zh_mag_" + gun.gunId() + "_", 0);
        if (magazine <= 0) {
            player.sendSystemMessage(Component.literal("탄창이 비었다. R 키를 눌러 재장전하라."), true);
            sendGunState(player, false);
            return;
        }

        long previous = LAST_SHOT.getOrDefault(player.getUUID(), Long.MIN_VALUE / 2);
        if (now - previous < gun.fireDelayTicks()) return;
        LAST_SHOT.put(player.getUUID(), now);
        setLongTag(player, "zh_mag_" + gun.gunId() + "_", magazine - 1);

        ServerLevel level = player.level();
        Vec3 start = player.getEyePosition();
        Vec3 baseDirection = player.getLookAngle().normalize();
        double maxRange = gun.maxRange();
        int pellets = gun.pelletsPerShot();
        double perPelletDamage = gun.damage() / (double) pellets;
        boolean aiming = player.isUsingItem()
                && player.getUseItem().getItem() instanceof GunItem used
                && used.gunId().equals(gun.gunId());
        float shotSpread = gun.spread(aiming);
        boolean confirmedHit = false;

        for (int pellet = 0; pellet < pellets; pellet++) {
            Vec3 direction = baseDirection.add(
                    (player.getRandom().nextFloat() - 0.5F) * shotSpread * 2.0F,
                    (player.getRandom().nextFloat() - 0.5F) * shotSpread * 2.0F,
                    (player.getRandom().nextFloat() - 0.5F) * shotSpread * 2.0F
            ).normalize();

            Vec3 end = start.add(direction.scale(maxRange));
            BlockHitResult wallHit = level.clip(new ClipContext(
                    start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
            ));
            Vec3 rayEnd = wallHit.getType() == HitResult.Type.BLOCK
                    ? wallHit.getLocation() : end;
            double clearRange = start.distanceTo(rayEnd);

            AABB search = player.getBoundingBox()
                    .expandTowards(direction.scale(clearRange))
                    .inflate(1.5D + clearRange * shotSpread);
            var targets = level.getEntitiesOfClass(LivingEntity.class, search,
                    target -> target.isAlive() && target != player && !(target instanceof Player));
            LivingEntity closest = null;
            Vec3 closestPoint = null;
            double closestDistance = Double.MAX_VALUE;

            // Intersect the shot with each target's real hitbox, not just its eye-position cone.
            for (LivingEntity target : targets) {
                var intersection = target.getBoundingBox().inflate(0.04D).clip(start, rayEnd);
                if (intersection.isEmpty()) continue;
                double distance = start.distanceTo(intersection.get());
                if (distance < closestDistance) {
                    closest = target;
                    closestPoint = intersection.get();
                    closestDistance = distance;
                }
            }

            Vec3 tracerEnd = closestPoint != null ? closestPoint : rayEnd;
            spawnTracer(level, start, tracerEnd, gun.isSniper());

            if (closest != null && closestPoint != null) {
                double falloff = gun.isShotgun()
                        ? Math.max(0.25D, 1.0D - closestDistance / maxRange * 0.65D)
                        : 1.0D;
                boolean headshot = closestPoint.y >= closest.getBoundingBox().minY
                        + closest.getBbHeight() * 0.78D;
                double headMultiplier = headshot ? gun.headshotMultiplier() : 1.0D;
                boolean damaged = closest.hurt(level.damageSources().playerAttack(player),
                        (float) (perPelletDamage * falloff * headMultiplier));
                if (damaged) {
                    confirmedHit = true;
                    level.sendParticles(ParticleTypes.CRIT, closestPoint.x, closestPoint.y,
                            closestPoint.z, 1, 0.035D, 0.035D, 0.035D, 0.01D);
                    if (headshot) {
                        level.sendParticles(ParticleTypes.CRIT, closestPoint.x, closestPoint.y,
                                closestPoint.z, 3, 0.09D, 0.09D, 0.09D, 0.025D);
                    }
                }
            } else if (wallHit.getType() == HitResult.Type.BLOCK) {
                Vec3 impact = wallHit.getLocation();
                level.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z,
                        2, 0.035D, 0.035D, 0.035D, 0.01D);
            }
        }

        float pitch = gun.isSniper() ? 0.55F
                : (gun.isShotgun() ? 0.72F : (gun.gunId().equals("m60") ? 0.62F : 0.92F));
        float volume = gun.isShotgun() ? 1.15F : 0.9F;
        float variedPitch = pitch + player.getRandom().nextFloat() * 0.08F;
        if (gun.isShotgun()) {
            level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE,
                    SoundSource.PLAYERS, volume, variedPitch);
        } else if (gun.isSniper()) {
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW,
                    SoundSource.PLAYERS, volume, variedPitch);
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT,
                    SoundSource.PLAYERS, volume, variedPitch);
        }
        level.sendParticles(ParticleTypes.SMOKE, start.x + baseDirection.x * 0.7D,
                start.y + baseDirection.y * 0.7D, start.z + baseDirection.z * 0.7D,
                gun.isShotgun() ? 5 : 2, 0.04D, 0.04D, 0.04D, 0.015D);
        level.sendParticles(ParticleTypes.FLAME, start.x + baseDirection.x * 0.75D,
                start.y + baseDirection.y * 0.75D, start.z + baseDirection.z * 0.75D,
                gun.isShotgun() ? 3 : 1, 0.015D, 0.015D, 0.015D, 0.005D);

        // A short-lived brass-coloured item particle gives non-shotgun weapons a visible casing.
        if (!gun.isShotgun()) {
            Vec3 right = new Vec3(-baseDirection.z, 0.0D, baseDirection.x).normalize();
            Vec3 casing = start.add(right.scale(0.28D)).add(0.0D, -0.08D, 0.0D);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.GOLD_NUGGET),
                    casing.x, casing.y, casing.z, 1, 0.025D, 0.025D, 0.025D, 0.11D);
        }

        weapon.setDamageValue(weapon.getDamageValue() + 1);
        if (weapon.getDamageValue() >= weapon.getMaxDamage()) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.sendSystemMessage(Component.literal("총기가 파손되었다."), true);
        }
        sendGunState(player, confirmedHit);
    }

    private static void spawnTracer(ServerLevel level, Vec3 start, Vec3 end, boolean sniper) {
        double distance = start.distanceTo(end);
        int steps = Math.min(30, Math.max(0, (int) (distance / (sniper ? 5.0D : 3.5D))));
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) (steps + 1);
            Vec3 point = start.add(end.subtract(start).scale(t));
            level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void tickGunStateSync(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            long now = player.level().getGameTime();
            long last = LAST_GUN_SYNC.getOrDefault(player.getUUID(), Long.MIN_VALUE / 2);
            if (now - last < 5L) continue;
            if (player.getMainHandItem().getItem() instanceof GunItem) {
                sendGunState(player, false);
            }
        }
    }

    private static void sendGunState(ServerPlayer player, boolean hit) {
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof GunItem gun)) return;
        long now = player.level().getGameTime();
        long finishAt = longTag(player, "zh_reload_finish_" + gun.gunId() + "_", -1L);
        int reloadRemaining = finishAt > now
                ? (int) Math.min(Integer.MAX_VALUE, finishAt - now) : 0;
        int magazine = intTag(player, "zh_mag_" + gun.gunId() + "_", 0);
        ServerPlayNetworking.send(player, new GunStatePayload(
                gun.gunId(), magazine, gun.magazineSize(), countAmmo(player), reloadRemaining, hit
        ));
        LAST_GUN_SYNC.put(player.getUUID(), now);
    }

    private static int countAmmo(ServerPlayer player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(AMMO)) total += stack.getCount();
        }
        return total;
    }

    private static void consumeAmmo(ServerPlayer player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(AMMO)) continue;
            int used = Math.min(remaining, stack.getCount());
            stack.shrink(used);
            remaining -= used;
        }
    }

    private static void removeTagPrefix(Player player, String prefix) {
        for (String tag : new ArrayList<>(player.entityTags())) {
            if (tag.startsWith(prefix)) player.removeTag(tag);
        }
    }

    private static int countAmmo(ServerPlayer player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(AMMO)) total += stack.getCount();
        }
        return total;
    }

    private static void consumeAmmo(ServerPlayer player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(AMMO)) continue;
            int used = Math.min(remaining, stack.getCount());
            stack.shrink(used);
            remaining -= used;
        }
    }

    private static void removeTagPrefix(Player player, String prefix) {
        for (String tag : new ArrayList<>(player.entityTags())) {
            if (tag.startsWith(prefix)) player.removeTag(tag);
        }
    }

    private static boolean isSniper(ItemStack stack) {
        return stack.getItem() instanceof GunItem gun && gun.isSniper();
    }

    private static boolean isShotgun(ItemStack stack) {
        return stack.is(P12) || stack.is(D12) || stack.is(A12);
    }

    private static int fireDelay(ItemStack stack) {
        if (stack.is(V9)) return 2;
        if (stack.is(K47)) return 3;
        if (stack.is(M60) || stack.is(A12)) return 1;
        if (stack.is(S14)) return 4;
        if (stack.is(P12)) return 9;
        if (stack.is(D12)) return 16;
        if (stack.is(M24)) return 18;
        return 28;
    }

    private static double damage(ItemStack stack) {
        if (stack.is(V9)) return 5;
        if (stack.is(K47)) return 8;
        if (stack.is(M60)) return 6;
        if (stack.is(M24)) return 22;
        if (stack.is(S14)) return 14;
        if (stack.is(H50)) return 30;
        if (stack.is(P12)) return 16;
        if (stack.is(D12)) return 20;
        if (stack.is(A12)) return 12;
        return 4;
    }

    private static double range(ItemStack stack) {
        if (stack.is(H50)) return 120;
        if (stack.is(M24)) return 100;
        if (stack.is(S14)) return 85;
        if (stack.is(K47)) return 48;
        if (stack.is(M60)) return 40;
        if (stack.is(V9)) return 28;
        if (stack.is(P12)) return 12;
        if (stack.is(A12)) return 10;
        return 8;
    }

    private static void tickInfection(MinecraftServer server) {
        long worldTime = server.overworld().getGameTime();
        boolean minute = worldTime % 1200L == 0L;
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                long respawnAt = longTag(player, "zh_respawn_at_", -1L);
                if (respawnAt >= 0L && worldTime >= respawnAt) {
                    clearInfection(player);
                    player.setGameMode(GameType.SURVIVAL);
                    player.setHealth(player.getMaxHealth());
                    player.removeTag("zh_waiting_7d");
                    player.sendSystemMessage(Component.literal("7일이 지났다. 격리 후 생존 지점으로 돌아왔다."), false);
                }

                if (player.entityTags().contains("zh_waiting_7d")) continue;
                long suppressantUntil = longTag(player, "zh_suppress_until_", -1L);
                if (player.entityTags().contains("zh_suppressed")
                        && suppressantUntil >= 0L && worldTime >= suppressantUntil) {
                    player.removeTag("zh_suppressed");
                    removeTagPrefix(player, "zh_suppress_until_");
                    player.sendSystemMessage(Component.literal("감염 억제제의 효과가 끝났다. 침식이 다시 진행된다."));
                }

                if (!player.entityTags().contains("zh_infected")) continue;
                int contamination = intTag(player, "zh_contamination_", 0);
                if (worldTime % 20L == 0L) {
                    if (contamination >= 30) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.HUNGER, 45, 0, true, false, true));
                    }
                    if (contamination >= 80) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.WEAKNESS, 45, 0, true, false, true));
                    }
                    if (contamination >= 130) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.DARKNESS, 45, 0, true, false, true));
                    }
                    if (contamination >= 180) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.SLOWNESS, 45, 1, true, false, true));
                    }
                }

                if (minute) {
                    if (contamination >= 60 && player.getRandom().nextInt(100) < 12) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.NAUSEA, 160, 0));
                    }
                    if (contamination >= 120 && player.getRandom().nextInt(100) < 10) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.POISON, 100, 0));
                    }
                    if (contamination >= 170 && player.getRandom().nextInt(100) < 8) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.POISON, 160, 1));
                    }
                    if (!player.entityTags().contains("zh_suppressed")) {
                        contamination++;
                        setLongTag(player, "zh_contamination_", contamination);
                        if (contamination == 30) {
                            player.sendSystemMessage(Component.literal("감염 1단계: 식욕이 사라지고 몸이 무거워진다."));
                        } else if (contamination == 80) {
                            player.sendSystemMessage(Component.literal("감염 2단계: 근력 저하와 메스꺼움이 시작된다."));
                        } else if (contamination == 130) {
                            player.sendSystemMessage(Component.literal("감염 3단계: 시야가 흔들리고 독성이 혈액에 퍼진다."));
                        } else if (contamination == 180) {
                            player.sendSystemMessage(Component.literal("감염 말기: 움직임이 둔해진다. 즉시 치료제를 찾아라."));
                        }
                        if (contamination >= 200) transformPlayer(player, worldTime);
                    }
                }
            }
        }
    }

    private static void transformPlayer(ServerPlayer player, long worldTime) {
        if (player.entityTags().contains("zh_waiting_7d")) return;
        Entity created = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                .get(Identifier.fromNamespaceAndPath("minecraft", "zombie"))
                .orElseThrow()
                .value()
                .create(player.level(), EntitySpawnReason.COMMAND);
        if (created instanceof Zombie infected) {
            infected.setCustomName(Component.literal("감염된 " + player.getName().getString()));
            infected.setCustomNameVisible(true);
            infected.setPersistenceRequired();
            infected.setPos(player.position());
            infected.addTag("zh_former_player");
            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.addFreshEntity(infected);
            }
        }
        player.addTag("zh_waiting_7d");
        setLongTag(player, "zh_respawn_at_", worldTime + 168000L);
        player.setGameMode(GameType.SPECTATOR);
        player.sendSystemMessage(Component.literal("침식이 한계에 도달했다. 7일 동안 격리된다."));
        if (player.level() instanceof ServerLevel serverLevel) {
            player.kill(serverLevel);
        }
    }

    private static void clearInfection(ServerPlayer player) {
        for (String tag : new ArrayList<>(player.entityTags())) {
            if (tag.equals("zh_infected") || tag.equals("zh_suppressed")
                    || tag.startsWith("zh_exposure_") || tag.startsWith("zh_contamination_")
                    || tag.startsWith("zh_respawn_at_") || tag.startsWith("zh_suppress_until_")) player.removeTag(tag);
        }
        player.removeEffect(net.minecraft.world.effect.MobEffects.DARKNESS);
        player.removeEffect(net.minecraft.world.effect.MobEffects.NAUSEA);
        player.removeEffect(net.minecraft.world.effect.MobEffects.POISON);
    }

    private static int intTag(Player player, String prefix, int fallback) {
        long value = longTag(player, prefix, fallback);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }

    private static long longTag(Player player, String prefix, long fallback) {
        for (String tag : player.entityTags()) {
            if (tag.startsWith(prefix)) {
                try {
                    return Long.parseLong(tag.substring(prefix.length()));
                } catch (NumberFormatException ignored) {
                    return fallback;
                }
            }
        }
        return fallback;
    }

    private static void setLongTag(Player player, String prefix, long value) {
        for (String tag : new ArrayList<>(player.entityTags())) {
            if (tag.startsWith(prefix)) player.removeTag(tag);
        }
        player.addTag(prefix + value);
    }
}

package dev.zerohour;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ZombieSystem {
    private ZombieSystem() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ZombieSystem::afterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(ZombieSystem::afterDeath);
        ServerTickEvents.END_SERVER_TICK.register(ZombieSystem::tick);
    }


    /*
     * Special-infected AI. This runs only on the logical server and only scans
     * the active 48-block area around players, avoiding a world-wide entity scan.
     */
    private static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            Set<UUID> handled = new HashSet<>();
            for (ServerPlayer watcher : level.players()) {
                for (Zombie zombie : level.getEntitiesOfClass(
                        Zombie.class, watcher.getBoundingBox().inflate(48.0D),
                        entity -> entity.isAlive() && (entity.entityTags().contains("zh_infected_mob") || entity.entityTags().contains("zh_boss")))) {
                    if (!handled.add(zombie.getUUID())) continue;
                    ServerPlayer target = nearestPlayer(zombie, level.players());
                    if (target != null) tickVariant(zombie, target, level);
                }
            }
        }
    }

    private static ServerPlayer nearestPlayer(Zombie zombie, List<ServerPlayer> players) {
        ServerPlayer nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (ServerPlayer player : players) {
            if (player.isSpectator() || !player.isAlive()) continue;
            double distance = zombie.distanceToSqr(player);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = player;
            }
        }
        return nearest;
    }


    private static void syncBossDisplayName(Zombie boss, long now) {
        String baseName;
        String phaseName;
        if (boss.entityTags().contains("zh_boss_army")) {
            baseName = "철갑 중대장"; phaseName = "최후의 저항";
        } else if (boss.entityTags().contains("zh_boss_factory")) {
            baseName = "배양 모체"; phaseName = "폭주";
        } else if (boss.entityTags().contains("zh_boss_lab")) {
            baseName = "실험체 00"; phaseName = "봉인 해제";
        } else if (boss.entityTags().contains("zh_boss_capitol")) {
            baseName = "선동자"; phaseName = "군중 폭동";
        } else if (boss.entityTags().contains("zh_boss_hospital")) {
            baseName = "수술 감독관"; phaseName = "응급 절개";
        } else {
            return;
        }
        StringBuilder label = new StringBuilder(baseName);
        if (boss.entityTags().contains("zh_phase_two")) label.append(" — ").append(phaseName);
        if (readLongTag(boss, "zh_boss_hit_until_", 0L) > now) label.append(" [피격]");
        String display = label.toString();
        if (!boss.getName().getString().equals(display)) {
            boss.setCustomName(Component.literal(display));
            boss.setCustomNameVisible(true);
        }
    }

    private static void tickVariant(Zombie zombie, ServerPlayer player, ServerLevel level) {
        long now = level.getGameTime();
        syncBossDisplayName(zombie, now);
        double distance = zombie.distanceToSqr(player);

        // CRAWLER: keeps a low, prone swim pose on dry land and lunges faster near prey.
        if (zombie.entityTags().contains("zh_crawler")) {
            zombie.setPose(Pose.SWIMMING);
            if (distance <= 9.0D * 9.0D && now % 30L == 0L) {
                zombie.addEffect(new MobEffectInstance(MobEffects.SPEED, 36, 0, true, false));
                level.playSound(null, zombie.blockPosition(), SoundEvents.SPIDER_AMBIENT,
                        SoundSource.HOSTILE, 0.65F, 0.72F);
            }
        }

        // COMMON INFECTED: groups of four or more move as a rushing horde.
        if (zombie.entityTags().contains("zh_common") && now % 40L == 0L) {
            int nearbyAllies = level.getEntitiesOfClass(
                    Zombie.class, zombie.getBoundingBox().inflate(5.0D),
                    ally -> ally.isAlive() && ally.entityTags().contains("zh_infected_mob")
            ).size();
            if (nearbyAllies >= 4) {
                zombie.addEffect(new MobEffectInstance(MobEffects.SPEED, 55, 0, true, false));
            }
        }

        // RUNNER: gains a short sprint burst when it gets close to a player.
        if (zombie.entityTags().contains("zh_runner")
                && distance <= 14.0D * 14.0D && now % 24L == 0L) {
            zombie.addEffect(new MobEffectInstance(MobEffects.SPEED, 32, 3, true, false));
        }

        // CLIMBER: actively pushes upward while its path is blocked by a wall.
        if (zombie.entityTags().contains("zh_climber")
                && zombie.horizontalCollision && distance < 32.0D * 32.0D && now % 4L == 0L) {
            Vec3 toward = new Vec3(player.getX() - zombie.getX(), 0.0D,
                    player.getZ() - zombie.getZ());
            if (toward.lengthSqr() > 1.0E-5D) {
                toward = toward.normalize();
                Vec3 old = zombie.getDeltaMovement();
                zombie.setDeltaMovement(
                        old.x * 0.55D + toward.x * 0.20D,
                        Math.max(old.y, 0.34D),
                        old.z * 0.55D + toward.z * 0.20D
                );
                level.sendParticles(ParticleTypes.CRIT, zombie.getX(),
                        zombie.getY() + 0.15D, zombie.getZ(), 3, 0.2D, 0.1D, 0.2D, 0.02D);
            }
        }

        // ACID: spits a short-lived toxic splash at visible targets at medium range.
        if (zombie.entityTags().contains("zh_acid")
                && distance >= 25.0D && distance <= 196.0D
                && zombie.hasLineOfSight(player)
                && now >= readLongTag(zombie, "zh_acid_next_", 0L)) {
            double sx = zombie.getX();
            double sy = zombie.getEyeY() - 0.15D;
            double sz = zombie.getZ();
            double dx = player.getX() - sx;
            double dy = player.getY() + 0.6D - sy;
            double dz = player.getZ() - sz;
            for (int i = 1; i <= 6; i++) {
                double t = i / 7.0D;
                level.sendParticles(ParticleTypes.SPIT,
                        sx + dx * t, sy + dy * t, sz + dz * t,
                        3, 0.12D, 0.12D, 0.12D, 0.01D);
            }
            AreaEffectCloud spit = new AreaEffectCloud(level,
                    player.getX(), player.getY() + 0.1D, player.getZ());
            spit.setRadius(1.65F);
            spit.setDuration(42);
            spit.setWaitTime(0);
            spit.setRadiusOnUse(-0.18F);
            spit.setRadiusPerTick(-0.025F);
            spit.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
            spit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 0));
            level.addFreshEntity(spit);
            level.playSound(null, zombie.blockPosition(), SoundEvents.LLAMA_SPIT,
                    SoundSource.HOSTILE, 1.1F, 0.65F);
            writeLongTag(zombie, "zh_acid_next_", now + 100L);
        }

        // BRUTE: a heavy close-range ground slam with knockback and a brief slow.
        if (zombie.entityTags().contains("zh_brute")
                && distance <= 10.0D
                && now >= readLongTag(zombie, "zh_brute_slam_next_", 0L)) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 1));
            Vec3 away = new Vec3(player.getX() - zombie.getX(), 0.0D,
                    player.getZ() - zombie.getZ());
            if (away.lengthSqr() > 1.0E-5D) {
                away = away.normalize().scale(0.48D);
                player.setDeltaMovement(player.getDeltaMovement().add(away.x, 0.22D, away.z));
            }
            level.sendParticles(ParticleTypes.CLOUD, player.getX(),
                    player.getY() + 0.15D, player.getZ(), 16, 0.9D, 0.15D, 0.9D, 0.05D);
            level.playSound(null, zombie.blockPosition(), SoundEvents.RAVAGER_ATTACK,
                    SoundSource.HOSTILE, 1.25F, 0.72F);
            writeLongTag(zombie, "zh_brute_slam_next_", now + 75L);
        }

        // BLOATER: visible leaking spores warn players before its toxic death burst.
        if (zombie.entityTags().contains("zh_bloater") && now % 12L == 0L) {
            level.sendParticles(ParticleTypes.POOF, zombie.getX(),
                    zombie.getY() + 0.85D, zombie.getZ(), 4, 0.32D, 0.42D, 0.32D, 0.01D);
        }

        // HOWLER: a periodic warning call; the datapack handles nearby reinforcements.
        if (zombie.entityTags().contains("zh_howler")
                && distance <= 24.0D * 24.0D
                && now >= readLongTag(zombie, "zh_howler_next_call_", 0L)) {
            level.playSound(null, zombie.blockPosition(), SoundEvents.RAVAGER_ROAR,
                    SoundSource.HOSTILE, 1.35F, 0.62F);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                    zombie.getX(), zombie.getEyeY(), zombie.getZ(),
                    8, 0.45D, 0.35D, 0.45D, 0.02D);
            writeLongTag(zombie, "zh_howler_next_call_", now + 160L);
        }

        // AMBUSHER: stays hidden at range, but becomes visible before a close attack.
        if (zombie.entityTags().contains("zh_ambusher")) {
            if (distance <= 13.0D * 13.0D) {
                zombie.removeEffect(MobEffects.INVISIBILITY);
            } else if ((zombie.getTarget() == null || !zombie.getTarget().isAlive())
                    && !zombie.hasEffect(MobEffects.INVISIBILITY)) {
                zombie.addEffect(new MobEffectInstance(
                        MobEffects.INVISIBILITY, 40, 0, true, false));
            }
        }
    }

    private static long readLongTag(net.minecraft.world.entity.Entity entity,
                                    String prefix, long fallback) {
        for (String tag : entity.entityTags()) {
            if (tag.startsWith(prefix)) {
                try { return Long.parseLong(tag.substring(prefix.length())); }
                catch (NumberFormatException ignored) { return fallback; }
            }
        }
        return fallback;
    }

    private static void writeLongTag(net.minecraft.world.entity.Entity entity,
                                     String prefix, long value) {
        removePrefix(entity, prefix);
        entity.addTag(prefix + value);
    }

    private static void afterDamage(LivingEntity victim, DamageSource source,
                                    float baseDamageTaken, float damageTaken, boolean blocked) {
        if (victim instanceof Zombie boss && damageTaken > 0.0F
                && (boss.entityTags().contains("zh_boss_army")
                || boss.entityTags().contains("zh_boss_factory")
                || boss.entityTags().contains("zh_boss_lab")
                || boss.entityTags().contains("zh_boss_capitol")
                || boss.entityTags().contains("zh_boss_hospital"))) {
            writeLongTag(boss, "zh_boss_hit_until_", boss.level().getGameTime() + 9L);
        }

        if (!(victim instanceof ServerPlayer player) || blocked || damageTaken <= 0.0F) return;
        if (!(source.getEntity() instanceof Zombie zombie)) return;
        if (player.entityTags().contains("zh_infected")
                || player.entityTags().contains("zh_waiting_7d")) return;

        int exposure = readTag(player, "zh_exposure_", 0);
        int chance = infectionChance(zombie, exposure);
        setTag(player, "zh_exposure_", Math.min(20, exposure + 1));

        if (zombie.entityTags().contains("zh_acid")) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        } else if (zombie.entityTags().contains("zh_bloater")) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
        } else if (zombie.entityTags().contains("zh_brute")) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0));
        }

        if (player.getRandom().nextInt(100) < chance) {
            player.addTag("zh_infected");
            setTag(player, "zh_contamination_", 0);
            removePrefix(player, "zh_exposure_");
            player.sendSystemMessage(Component.literal("감염되었다. 억제제는 진행을 늦출 뿐이며, 최종 치료제가 필요하다."));
        } else if (exposure == 2 || exposure == 5 || exposure == 9) {
            player.sendSystemMessage(Component.literal("감염 위험이 누적되고 있다. 물린 상처를 방치하지 마라."));
        }
    }

    private static int infectionChance(Zombie zombie, int exposure) {
        int base = 6;
        if (zombie.entityTags().contains("zh_runner")) base = 9;
        else if (zombie.entityTags().contains("zh_crawler")) base = 8;
        else if (zombie.entityTags().contains("zh_brute")) base = 22;
        else if (zombie.entityTags().contains("zh_soldier")) base = 8;
        else if (zombie.entityTags().contains("zh_acid")) base = 18;
        else if (zombie.entityTags().contains("zh_bloater")) base = 14;
        else if (zombie.entityTags().contains("zh_howler")) base = 12;
        else if (zombie.entityTags().contains("zh_ambusher")) base = 16;
        else if (zombie.entityTags().contains("zh_climber")) base = 11;
        return Math.min(85, base + exposure * 5);
    }

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Zombie zombie) || !(entity.level() instanceof ServerLevel level)) return;

        if (zombie.entityTags().contains("zh_bloater")) {
            spawnToxicCloud(zombie, level, 4.0F, 120, 1);
            zombie.spawnAtLocation(level, ZeroHour.MUTANT_FLESH);
        } else if (zombie.entityTags().contains("zh_acid")) {
            spawnToxicCloud(zombie, level, 3.0F, 80, 0);
            if (zombie.getRandom().nextBoolean()) zombie.spawnAtLocation(level, ZeroHour.MUTANT_FLESH);
        } else if (zombie.entityTags().contains("zh_brute")) {
            zombie.spawnAtLocation(level, ZeroHour.MUTANT_FLESH);
        } else if (zombie.entityTags().contains("zh_soldier")) {
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 2 + zombie.getRandom().nextInt(3)));
        }

        if (zombie.entityTags().contains("zh_boss_army")) {
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.M60));
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 24));
        } else if (zombie.entityTags().contains("zh_boss_factory")) {
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.MUTANT_FLESH, 3));
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 12));
        } else if (zombie.entityTags().contains("zh_boss_lab")) {
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.STABILIZER, 2));
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.BLOOD_SYRINGE));
        } else if (zombie.entityTags().contains("zh_boss_capitol")) {
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.SUPPRESSANT, 2));
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 16));
        } else if (zombie.entityTags().contains("zh_boss_hospital")) {
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.H50));
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 20));
            zombie.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.BANDAGE, 4));
        }

        if (zombie.entityTags().contains("zh_howler")) {
            level.playSound(null, zombie.blockPosition(), SoundEvents.RAVAGER_ROAR,
                    SoundSource.HOSTILE, 1.7F, 0.65F);
            for (Zombie ally : level.getEntitiesOfClass(Zombie.class, zombie.getBoundingBox().inflate(14.0D),
                    target -> target.isAlive() && target.entityTags().contains("zh_infected_mob"))) {
                ally.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 1));
            }
        }
    }

    private static void spawnToxicCloud(Zombie zombie, ServerLevel level, float radius,
                                        int duration, int amplifier) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, zombie.getX(), zombie.getY(), zombie.getZ());
        cloud.setRadius(radius);
        cloud.setDuration(duration);
        cloud.setWaitTime(0);
        cloud.setRadiusOnUse(-0.04F);
        cloud.setRadiusPerTick(-radius / (float) duration);
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, amplifier));
        cloud.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0));
        level.addFreshEntity(cloud);
        level.sendParticles(ParticleTypes.POOF, zombie.getX(), zombie.getY() + 0.5D, zombie.getZ(),
                18, radius * 0.35D, 0.35D, radius * 0.35D, 0.03D);
    }

    private static int readTag(net.minecraft.world.entity.Entity entity, String prefix, int fallback) {
        for (String tag : entity.entityTags()) {
            if (tag.startsWith(prefix)) {
                try { return Integer.parseInt(tag.substring(prefix.length())); }
                catch (NumberFormatException ignored) { return fallback; }
            }
        }
        return fallback;
    }

    private static void setTag(net.minecraft.world.entity.Entity entity, String prefix, int value) {
        removePrefix(entity, prefix);
        entity.addTag(prefix + value);
    }

    private static void removePrefix(net.minecraft.world.entity.Entity entity, String prefix) {
        for (String tag : new ArrayList<>(entity.entityTags())) {
            if (tag.startsWith(prefix)) entity.removeTag(tag);
        }
    }
}

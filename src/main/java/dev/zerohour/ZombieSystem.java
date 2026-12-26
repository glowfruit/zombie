package dev.zerohour;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;

public final class ZombieSystem {
    private ZombieSystem() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ZombieSystem::afterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(ZombieSystem::afterDeath);
    }

    private static void afterDamage(LivingEntity victim, DamageSource source,
                                    float baseDamageTaken, float damageTaken, boolean blocked) {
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

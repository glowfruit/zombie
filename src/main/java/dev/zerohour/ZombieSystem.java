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
        if (!(source.getEntity() instanceof LivingEntity attacker)) return;
        if (!(attacker instanceof Zombie) && !attacker.entityTags().contains("zh_infected_mob")
                && !attacker.entityTags().contains("zh_boss")) return;
        if (player.entityTags().contains("zh_infected")
                || player.entityTags().contains("zh_waiting_7d")) return;

        int exposure = readTag(player, "zh_exposure_", 0);
        int chance = infectionChance(attacker, exposure);
        setTag(player, "zh_exposure_", Math.min(20, exposure + 1));

        if (attacker.entityTags().contains("zh_acid")) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        } else if (attacker.entityTags().contains("zh_bloater")) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
        } else if (attacker.entityTags().contains("zh_brute")) {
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

    private static int infectionChance(LivingEntity infected, int exposure) {
        int base = 6;
        if (infected.entityTags().contains("zh_boss_factory")) base = 26;
        else if (infected.entityTags().contains("zh_boss_lab")) base = 22;
        else if (infected.entityTags().contains("zh_boss_hospital")) base = 20;
        else if (infected.entityTags().contains("zh_boss_army")) base = 18;
        else if (infected.entityTags().contains("zh_boss_capitol")) base = 16;
        else if (infected.entityTags().contains("zh_runner")) base = 9;
        else if (infected.entityTags().contains("zh_crawler")) base = 8;
        else if (infected.entityTags().contains("zh_brute")) base = 22;
        else if (infected.entityTags().contains("zh_soldier")) base = 8;
        else if (infected.entityTags().contains("zh_acid")) base = 18;
        else if (infected.entityTags().contains("zh_bloater")) base = 14;
        else if (infected.entityTags().contains("zh_howler")) base = 12;
        else if (infected.entityTags().contains("zh_ambusher")) base = 16;
        else if (infected.entityTags().contains("zh_climber")) base = 11;
        return Math.min(85, base + exposure * 5);
    }

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        LivingEntity infected = entity;
        boolean infectedRole = infected.entityTags().contains("zh_infected_mob")
                || infected.entityTags().contains("zh_boss_army")
                || infected.entityTags().contains("zh_boss_factory")
                || infected.entityTags().contains("zh_boss_lab")
                || infected.entityTags().contains("zh_boss_capitol")
                || infected.entityTags().contains("zh_boss_hospital");
        if (!infectedRole) return;

        if (infected.entityTags().contains("zh_bloater")) {
            spawnToxicCloud(infected, level, 4.0F, 120, 1);
            infected.spawnAtLocation(level, ZeroHour.MUTANT_FLESH);
        } else if (infected.entityTags().contains("zh_acid")) {
            spawnToxicCloud(infected, level, 3.0F, 80, 0);
            if (infected.getRandom().nextBoolean()) infected.spawnAtLocation(level, ZeroHour.MUTANT_FLESH);
        } else if (infected.entityTags().contains("zh_brute")) {
            infected.spawnAtLocation(level, ZeroHour.MUTANT_FLESH);
        } else if (infected.entityTags().contains("zh_soldier")) {
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 2 + infected.getRandom().nextInt(3)));
        }

        if (infected.entityTags().contains("zh_boss_army")) {
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.M60));
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 24));
        } else if (infected.entityTags().contains("zh_boss_factory")) {
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.MUTANT_FLESH, 3));
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 12));
        } else if (infected.entityTags().contains("zh_boss_lab")) {
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.STABILIZER, 2));
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.BLOOD_SYRINGE));
        } else if (infected.entityTags().contains("zh_boss_capitol")) {
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.SUPPRESSANT, 2));
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 16));
        } else if (infected.entityTags().contains("zh_boss_hospital")) {
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.H50));
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.AMMO, 20));
            infected.spawnAtLocation(level, new net.minecraft.world.item.ItemStack(ZeroHour.BANDAGE, 4));
        }

        if (infected.entityTags().contains("zh_howler")) {
            level.playSound(null, infected.blockPosition(), SoundEvents.RAVAGER_ROAR,
                    SoundSource.HOSTILE, 1.7F, 0.65F);
            for (Zombie ally : level.getEntitiesOfClass(Zombie.class, infected.getBoundingBox().inflate(14.0D),
                    target -> target.isAlive() && target.entityTags().contains("zh_infected_mob"))) {
                ally.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 1));
            }
        }
    }

    private static void spawnToxicCloud(LivingEntity infected, ServerLevel level, float radius,
                                        int duration, int amplifier) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, infected.getX(), infected.getY(), infected.getZ());
        cloud.setRadius(radius);
        cloud.setDuration(duration);
        cloud.setWaitTime(0);
        cloud.setRadiusOnUse(-0.04F);
        cloud.setRadiusPerTick(-radius / (float) duration);
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, amplifier));
        cloud.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0));
        level.addFreshEntity(cloud);
        level.sendParticles(ParticleTypes.POOF, infected.getX(), infected.getY() + 0.5D, infected.getZ(),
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

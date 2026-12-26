package dev.zerohour.client.mixin;

import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copies entity-type tags into the immutable client render-state snapshot. */
@Mixin(AbstractZombieRenderer.class)
public abstract class AbstractZombieRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void zeroHour$copyVariant(Zombie entity, ZombieRenderState state,
                                      float partialTick, CallbackInfo ci) {
        int variant = 0;
        if (entity.entityTags().contains("zh_runner")) variant = 1;
        else if (entity.entityTags().contains("zh_brute")) variant = 2;
        else if (entity.entityTags().contains("zh_acid")) variant = 3;
        else if (entity.entityTags().contains("zh_bloater")) variant = 4;
        else if (entity.entityTags().contains("zh_climber")) variant = 5;
        else if (entity.entityTags().contains("zh_crawler")) variant = 6;
        else if (entity.entityTags().contains("zh_howler")) variant = 7;
        else if (entity.entityTags().contains("zh_ambusher")) variant = 8;

        ((ZombieRenderStateMixin) (Object) state).zeroHour$variant = variant;
    }
}

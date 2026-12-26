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
        String displayName = entity.getName().getString();
        int variant = 0;
        if (displayName.contains("철갑 중대장")) variant = 9;
        else if (displayName.contains("배양 모체")) variant = 10;
        else if (displayName.contains("실험체 00")) variant = 11;
        else if (displayName.contains("선동자")) variant = 12;
        else if (displayName.contains("수술 감독관")) variant = 13;
        else if (displayName.contains("질주 감염자")) variant = 1;
        else if (displayName.contains("거대 감염자")) variant = 2;
        else if (displayName.contains("산성 감염자")) variant = 3;
        else if (displayName.contains("팽창 감염자")) variant = 4;
        else if (displayName.contains("벽타기 감염자")) variant = 5;
        else if (displayName.contains("기어다니는 감염자")) variant = 6;
        else if (displayName.contains("울부짖는 감염자")) variant = 7;
        else if (displayName.contains("잠복 감염자")) variant = 8;

        ZombieRenderStateMixin bossState = (ZombieRenderStateMixin) (Object) state;
        bossState.zeroHour$variant = variant;
        bossState.zeroHour$bossPhaseTwo = displayName.contains(" — ");
        bossState.zeroHour$bossHit = displayName.contains("[피격]");
    }
}

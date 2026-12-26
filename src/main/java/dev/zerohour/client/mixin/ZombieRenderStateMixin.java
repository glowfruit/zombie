package dev.zerohour.client.mixin;

import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Client-only render-state bridge for ZERO HOUR's named infected variants. */
@Mixin(ZombieRenderState.class)
public abstract class ZombieRenderStateMixin {
    @Unique
    public int zeroHour$variant;

    @Unique
    public boolean zeroHour$bossPhaseTwo;

    @Unique
    public boolean zeroHour$bossHit;
}

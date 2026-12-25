package dev.zerohour.client.mixin;

import dev.zerohour.GunItem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces SpyglassItem's ten-times zoom with the requested firearm optic magnification. */
@Mixin(Camera.class)
public abstract class CameraAimMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void zombie$setWeaponMagnification(float partialTicks, CallbackInfoReturnable<Float> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.isUsingItem()) return;

        ItemStack used = minecraft.player.getUseItem();
        if (!(used.getItem() instanceof GunItem gun)) return;

        float configuredFov = minecraft.options.fov().get().floatValue();
        cir.setReturnValue(gun.isSniper() ? configuredFov / 4.0F : configuredFov);
    }
}

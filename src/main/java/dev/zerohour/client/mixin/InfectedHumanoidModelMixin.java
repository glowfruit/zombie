package dev.zerohour.client.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds class-specific body language to the normal humanoid rig. Every frame's
 * vanilla animation is preserved, then a small pose offset is applied.
 */
@Mixin(HumanoidModel.class)
public abstract class InfectedHumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void zeroHour$infectedPose(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof ZombieRenderState zombieState)) return;
        int variant = ((ZombieRenderStateMixin) (Object) zombieState).zeroHour$variant;

        switch (variant) {
            case 1 -> { // Runner: forward lean and pumping arms.
                body.xRot += 0.18F;
                rightArm.xRot -= 0.18F;
                leftArm.xRot -= 0.18F;
                rightArm.zRot -= 0.08F;
                leftArm.zRot += 0.08F;
            }
            case 2 -> { // Brute: broad, heavy shoulders.
                body.xRot += 0.08F;
                rightArm.zRot -= 0.28F;
                leftArm.zRot += 0.28F;
                rightArm.xRot -= 0.12F;
                leftArm.xRot -= 0.12F;
            }
            case 3 -> { // Acid: one arm held forward to aim its spit.
                head.zRot += 0.10F;
                body.xRot += 0.08F;
                rightArm.xRot -= 0.75F;
                rightArm.zRot -= 0.16F;
            }
            case 4 -> { // Bloater: slumped torso and hanging arms.
                body.xRot -= 0.12F;
                head.xRot += 0.12F;
                rightArm.xRot *= 0.72F;
                leftArm.xRot *= 0.72F;
                rightArm.zRot -= 0.14F;
                leftArm.zRot += 0.14F;
            }
            case 5 -> { // Climber: arms raised for wall grabs.
                body.xRot += 0.14F;
                rightArm.xRot = Math.min(rightArm.xRot, -1.85F);
                leftArm.xRot = Math.min(leftArm.xRot, -1.85F);
                rightArm.zRot -= 0.18F;
                leftArm.zRot += 0.18F;
            }
            case 6 -> { // Crawler: low, near-prone silhouette.
                body.xRot = Math.max(body.xRot, 1.12F);
                head.xRot -= 0.42F;
                rightArm.xRot = Math.min(rightArm.xRot, -1.15F);
                leftArm.xRot = Math.min(leftArm.xRot, -1.15F);
                rightLeg.xRot = Math.max(rightLeg.xRot, 0.28F);
                leftLeg.xRot = Math.max(leftLeg.xRot, 0.28F);
            }
            case 7 -> { // Howler: chest open, arms thrown up before a call.
                head.xRot -= 0.28F;
                rightArm.xRot = -2.10F;
                leftArm.xRot = -2.10F;
                rightArm.zRot -= 0.38F;
                leftArm.zRot += 0.38F;
            }
            case 8 -> { // Ambusher: hunched, low-profile stalking pose.
                body.xRot += 0.24F;
                head.xRot += 0.16F;
                rightArm.xRot -= 0.18F;
                leftArm.xRot -= 0.18F;
            }
            default -> { }
        }
    }
}

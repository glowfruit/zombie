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
            case 1 -> { // Runner: lean, narrow frame and pumping arms.
                body.xScale = 0.88F;
                body.yScale = 0.96F;
                body.zScale = 0.94F;
                rightArm.xScale = 0.92F;
                leftArm.xScale = 0.92F;
                body.xRot += 0.18F;
                rightArm.xRot -= 0.18F;
                leftArm.xRot -= 0.18F;
                rightArm.zRot -= 0.08F;
                leftArm.zRot += 0.08F;
            }
            case 2 -> { // Brute: broad torso and heavy limbs.
                body.xScale = 1.28F;
                body.yScale = 1.10F;
                body.zScale = 1.16F;
                rightArm.xScale = 1.16F;
                leftArm.xScale = 1.16F;
                rightLeg.xScale = 1.08F;
                leftLeg.xScale = 1.08F;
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
            case 4 -> { // Bloater: swollen torso, thick arms and a heavy slump.
                body.xScale = 1.38F;
                body.yScale = 1.12F;
                body.zScale = 1.30F;
                rightArm.xScale = 1.10F;
                leftArm.xScale = 1.10F;
                body.xRot -= 0.12F;
                head.xRot += 0.12F;
                rightArm.xRot *= 0.72F;
                leftArm.xRot *= 0.72F;
                rightArm.zRot -= 0.14F;
                leftArm.zRot += 0.14F;
            }
            case 5 -> { // Climber: long reach and arms raised for wall grabs.
                rightArm.yScale = 1.12F;
                leftArm.yScale = 1.12F;
                body.xScale = 0.94F;
                body.xRot += 0.14F;
                rightArm.xRot = Math.min(rightArm.xRot, -1.85F);
                leftArm.xRot = Math.min(leftArm.xRot, -1.85F);
                rightArm.zRot -= 0.18F;
                leftArm.zRot += 0.18F;
            }
            case 6 -> { // Crawler: long, low torso and compact limbs.
                body.xScale = 1.12F;
                body.yScale = 0.72F;
                body.zScale = 1.18F;
                rightArm.yScale = 0.90F;
                leftArm.yScale = 0.90F;
                body.xRot = Math.max(body.xRot, 1.12F);
                head.xRot -= 0.42F;
                rightArm.xRot = Math.min(rightArm.xRot, -1.15F);
                leftArm.xRot = Math.min(leftArm.xRot, -1.15F);
                rightLeg.xRot = Math.max(rightLeg.xRot, 0.28F);
                leftLeg.xRot = Math.max(leftLeg.xRot, 0.28F);
            }
            case 7 -> { // Howler: elongated head and arms thrown up before a call.
                head.yScale = 1.14F;
                head.xRot -= 0.28F;
                rightArm.xRot = -2.10F;
                leftArm.xRot = -2.10F;
                rightArm.zRot -= 0.38F;
                leftArm.zRot += 0.38F;
            }
            case 8 -> { // Ambusher: narrow, hunched, low-profile stalking pose.
                body.xScale = 0.90F;
                body.yScale = 0.96F;
                body.xRot += 0.24F;
                head.xRot += 0.16F;
                rightArm.xRot -= 0.18F;
                leftArm.xRot -= 0.18F;
            }
            default -> { }
        }
    }
}

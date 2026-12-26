package dev.zerohour.client.mixin;

import dev.zerohour.client.InfectedModelGeometry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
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
        // The same humanoid model instance is reused for many entities. Reset scales first,
        // otherwise a boss's enlarged silhouette could leak onto the next infected render.
        head.xScale = head.yScale = head.zScale = 1.0F;
        body.xScale = body.yScale = body.zScale = 1.0F;
        rightArm.xScale = rightArm.yScale = rightArm.zScale = 1.0F;
        leftArm.xScale = leftArm.yScale = leftArm.zScale = 1.0F;
        rightLeg.xScale = rightLeg.yScale = rightLeg.zScale = 1.0F;
        leftLeg.xScale = leftLeg.yScale = leftLeg.zScale = 1.0F;
        int variant = ((ZombieRenderStateMixin) (Object) zombieState).zeroHour$variant;

        InfectedModelGeometry.setVisible(body, "brute_shoulder_left", variant == 2);
        InfectedModelGeometry.setVisible(body, "brute_shoulder_right", variant == 2);
        InfectedModelGeometry.setVisible(head, "acid_tendril_left", variant == 3);
        InfectedModelGeometry.setVisible(head, "acid_tendril_right", variant == 3);
        InfectedModelGeometry.setVisible(body, "bloater_belly", variant == 4);
        InfectedModelGeometry.setVisible(rightArm, "climber_claw_right", variant == 5);
        InfectedModelGeometry.setVisible(leftArm, "climber_claw_left", variant == 5);
        InfectedModelGeometry.setVisible(rightArm, "crawler_claw_right", variant == 6);
        InfectedModelGeometry.setVisible(leftArm, "crawler_claw_left", variant == 6);
        InfectedModelGeometry.setVisible(body, "howler_throat", variant == 7);
        InfectedModelGeometry.setVisible(head, "howler_crest", variant == 7);
        InfectedModelGeometry.setVisible(body, "ambusher_spine", variant == 8);
        InfectedModelGeometry.setVisible(body, "boss_army_left_pauldron", variant == 9);
        InfectedModelGeometry.setVisible(body, "boss_army_right_pauldron", variant == 9);
        InfectedModelGeometry.setVisible(body, "boss_army_medal", variant == 9);
        InfectedModelGeometry.setVisible(head, "boss_army_crest", variant == 9);
        InfectedModelGeometry.setVisible(body, "boss_factory_bulge", variant == 10);
        InfectedModelGeometry.setVisible(body, "boss_factory_tendril_left", variant == 10);
        InfectedModelGeometry.setVisible(body, "boss_factory_tendril_right", variant == 10);
        InfectedModelGeometry.setVisible(head, "boss_lab_growth", variant == 11);
        InfectedModelGeometry.setVisible(rightArm, "boss_lab_claw_right", variant == 11);
        InfectedModelGeometry.setVisible(leftArm, "boss_lab_claw_left", variant == 11);
        InfectedModelGeometry.setVisible(head, "boss_capitol_crown", variant == 12);
        InfectedModelGeometry.setVisible(body, "boss_capitol_collar", variant == 12);
        InfectedModelGeometry.setVisible(head, "boss_hospital_mask", variant == 13);
        InfectedModelGeometry.setVisible(rightArm, "boss_hospital_blade", variant == 13);
        InfectedModelGeometry.setVisible(body, "boss_hospital_strap", variant == 13);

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
                InfectedModelGeometry.ensure(body, "brute_shoulder_left",
                        CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                        PartPose.offset(-4.6F, -4.5F, 0.0F)).visible = true;
                InfectedModelGeometry.ensure(body, "brute_shoulder_right",
                        CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                        PartPose.offset(4.6F, -4.5F, 0.0F)).visible = true;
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
                InfectedModelGeometry.ensure(head, "acid_tendril_left",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-0.8F, -1.0F, -1.0F, 1.6F, 4.0F, 2.0F),
                        PartPose.offset(-3.3F, 1.0F, 0.0F)).visible = true;
                InfectedModelGeometry.ensure(head, "acid_tendril_right",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-0.8F, -1.0F, -1.0F, 1.6F, 4.0F, 2.0F),
                        PartPose.offset(3.3F, 1.0F, 0.0F)).visible = true;
                head.zRot += 0.10F;
                body.xRot += 0.08F;
                rightArm.xRot -= 0.75F;
                rightArm.zRot -= 0.16F;
            }
            case 4 -> { // Bloater: swollen torso, thick arms and a heavy slump.
                InfectedModelGeometry.ensure(body, "bloater_belly",
                        CubeListBuilder.create().texOffs(16, 16).addBox(-4.6F, -1.0F, -2.2F, 9.2F, 8.5F, 5.6F),
                        PartPose.offset(0.0F, 1.8F, -1.0F)).visible = true;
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
                InfectedModelGeometry.ensure(rightArm, "climber_claw_right",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 8.0F, -1.8F, 2.0F, 3.0F, 2.0F),
                        PartPose.offset(0.0F, 0.0F, 0.0F)).visible = true;
                InfectedModelGeometry.ensure(leftArm, "climber_claw_left",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 8.0F, -1.8F, 2.0F, 3.0F, 2.0F),
                        PartPose.offset(0.0F, 0.0F, 0.0F)).visible = true;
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
                InfectedModelGeometry.ensure(rightArm, "crawler_claw_right",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-1.1F, 7.5F, -2.0F, 2.2F, 3.5F, 2.0F),
                        PartPose.offset(0.0F, 0.0F, 0.0F)).visible = true;
                InfectedModelGeometry.ensure(leftArm, "crawler_claw_left",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-1.1F, 7.5F, -2.0F, 2.2F, 3.5F, 2.0F),
                        PartPose.offset(0.0F, 0.0F, 0.0F)).visible = true;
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
                InfectedModelGeometry.ensure(body, "howler_throat",
                        CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, -1.0F, -2.5F, 4.0F, 5.0F, 3.0F),
                        PartPose.offset(0.0F, -2.0F, -2.2F)).visible = true;
                InfectedModelGeometry.ensure(head, "howler_crest",
                        CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 2.5F, 2.0F),
                        PartPose.offset(0.0F, 0.0F, 0.0F)).visible = true;
                head.yScale = 1.14F;
                head.xRot -= 0.28F;
                rightArm.xRot = -2.10F;
                leftArm.xRot = -2.10F;
                rightArm.zRot -= 0.38F;
                leftArm.zRot += 0.38F;
            }
            case 8 -> { // Ambusher: narrow, hunched, low-profile stalking pose.
                InfectedModelGeometry.ensure(body, "ambusher_spine",
                        CubeListBuilder.create().texOffs(16, 32).addBox(-3.0F, -5.2F, 1.2F, 6.0F, 3.0F, 2.0F),
                        PartPose.offset(0.0F, 0.0F, 0.0F)).visible = true;
                body.xScale = 0.90F;
                body.yScale = 0.96F;
                body.xRot += 0.24F;
                head.xRot += 0.16F;
                rightArm.xRot -= 0.18F;
                leftArm.xRot -= 0.18F;
            }
            case 9 -> { // Iron Company Commander: armoured officer.
                InfectedModelGeometry.ensure(body, "boss_army_left_pauldron",
                        CubeListBuilder.create().texOffs(32, 0).addBox(-2.4F,-2.2F,-2.4F,4.8F,4.0F,4.8F),
                        PartPose.offset(-4.6F,-4.5F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(body, "boss_army_right_pauldron",
                        CubeListBuilder.create().texOffs(32, 0).addBox(-2.4F,-2.2F,-2.4F,4.8F,4.0F,4.8F),
                        PartPose.offset(4.6F,-4.5F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(body, "boss_army_medal",
                        CubeListBuilder.create().texOffs(0,32).addBox(-1.5F,-1.5F,-1.0F,3.0F,3.0F,1.5F),
                        PartPose.offset(0.0F,-1.0F,-4.2F)).visible = true;
                InfectedModelGeometry.ensure(head, "boss_army_crest",
                        CubeListBuilder.create().texOffs(32,16).addBox(-1.0F,-3.5F,-1.0F,2.0F,3.0F,2.0F),
                        PartPose.offset(0.0F,0.0F,0.0F)).visible = true;
                body.xScale = 1.12F; rightArm.xScale = 1.10F; leftArm.xScale = 1.10F;
                rightArm.zRot -= 0.15F; leftArm.zRot += 0.15F;
            }
            case 10 -> { // Cultivation Mother: swollen torso and tendrils.
                InfectedModelGeometry.ensure(body, "boss_factory_bulge",
                        CubeListBuilder.create().texOffs(16,16).addBox(-5.0F,-2.0F,-2.7F,10.0F,10.0F,5.4F),
                        PartPose.offset(0.0F,1.2F,-0.8F)).visible = true;
                InfectedModelGeometry.ensure(body, "boss_factory_tendril_left",
                        CubeListBuilder.create().texOffs(0,32).addBox(-1.1F,-1.0F,-1.1F,2.2F,7.0F,2.2F),
                        PartPose.offset(-5.0F,0.0F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(body, "boss_factory_tendril_right",
                        CubeListBuilder.create().texOffs(0,32).addBox(-1.1F,-1.0F,-1.1F,2.2F,7.0F,2.2F),
                        PartPose.offset(5.0F,0.0F,0.0F)).visible = true;
                body.xScale = 1.42F; body.yScale = 1.20F; body.zScale = 1.28F;
                head.xRot += 0.12F; rightArm.zRot -= 0.18F; leftArm.zRot += 0.18F;
            }
            case 11 -> { // Specimen 00: exposed growth and elongated claws.
                InfectedModelGeometry.ensure(head, "boss_lab_growth",
                        CubeListBuilder.create().texOffs(0,32).addBox(-2.0F,-4.0F,-1.4F,4.0F,4.5F,2.8F),
                        PartPose.offset(0.0F,-1.0F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(rightArm, "boss_lab_claw_right",
                        CubeListBuilder.create().texOffs(32,32).addBox(-1.2F,8.0F,-2.2F,2.4F,4.0F,2.4F),
                        PartPose.offset(0.0F,0.0F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(leftArm, "boss_lab_claw_left",
                        CubeListBuilder.create().texOffs(32,32).addBox(-1.2F,8.0F,-2.2F,2.4F,4.0F,2.4F),
                        PartPose.offset(0.0F,0.0F,0.0F)).visible = true;
                body.xScale = 0.92F; body.yScale = 1.10F;
                rightArm.yScale = 1.18F; leftArm.yScale = 1.18F;
                head.xRot -= 0.18F; rightArm.xRot -= 0.22F; leftArm.xRot -= 0.22F;
            }
            case 12 -> { // Agitator: crown and raised collar.
                InfectedModelGeometry.ensure(head, "boss_capitol_crown",
                        CubeListBuilder.create().texOffs(0,32)
                                .addBox(-4.2F,-2.3F,-4.0F,8.4F,2.6F,8.0F)
                                .addBox(-3.2F,-4.5F,-3.0F,1.2F,2.8F,1.2F)
                                .addBox(-0.6F,-5.2F,-3.0F,1.2F,3.5F,1.2F)
                                .addBox(2.0F,-4.5F,-3.0F,1.2F,2.8F,1.2F),
                        PartPose.offset(0.0F,0.0F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(body, "boss_capitol_collar",
                        CubeListBuilder.create().texOffs(16,32).addBox(-5.0F,-2.0F,-1.5F,10.0F,3.0F,3.0F),
                        PartPose.offset(0.0F,-4.7F,0.0F)).visible = true;
                body.xScale = 1.06F; head.yRot += 0.10F;
                rightArm.xRot -= 0.16F; leftArm.xRot -= 0.16F;
            }
            case 13 -> { // Surgery Supervisor: mask, strap and bone saw.
                InfectedModelGeometry.ensure(head, "boss_hospital_mask",
                        CubeListBuilder.create().texOffs(32,32).addBox(-3.8F,-1.0F,-4.2F,7.6F,4.2F,1.8F),
                        PartPose.offset(0.0F,1.5F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(rightArm, "boss_hospital_blade",
                        CubeListBuilder.create().texOffs(0,32).addBox(-0.5F,8.0F,-1.0F,1.0F,8.0F,2.0F),
                        PartPose.offset(0.0F,0.0F,0.0F)).visible = true;
                InfectedModelGeometry.ensure(body, "boss_hospital_strap",
                        CubeListBuilder.create().texOffs(16,32).addBox(-4.4F,-2.0F,-4.2F,8.8F,2.0F,1.8F),
                        PartPose.offset(0.0F,0.0F,0.0F)).visible = true;
                body.xScale = 1.04F; rightArm.xRot -= 0.32F;
                rightArm.zRot -= 0.20F; head.xRot += 0.10F;
            }
            default -> { }
        }

        if (variant >= 9 && variant <= 13) {
            ZombieRenderStateMixin bossState = (ZombieRenderStateMixin) (Object) zombieState;
            if (bossState.zeroHour$bossPhaseTwo) {
                body.xRot += 0.10F; rightArm.xRot -= 0.18F; leftArm.xRot -= 0.18F;
            }
            if (bossState.zeroHour$bossHit) {
                body.xRot += 0.30F; head.xRot -= 0.16F;
                rightArm.xRot -= 0.42F; leftArm.xRot -= 0.42F;
            }
        }
    }
}

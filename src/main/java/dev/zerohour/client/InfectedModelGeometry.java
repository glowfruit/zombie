package dev.zerohour.client;

import dev.zerohour.client.mixin.ModelPartChildrenAccessor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.Map;

/** Lazily bakes and attaches small variant-specific 3D geometry to the vanilla humanoid rig. */
public final class InfectedModelGeometry {
    private static final String PREFIX = "zero_hour$";

    private InfectedModelGeometry() {}

    public static ModelPart ensure(ModelPart parent, String name,
                                   CubeListBuilder cubes, PartPose pose) {
        Map<String, ModelPart> children =
                ((ModelPartChildrenAccessor) (Object) parent).zeroHour$getChildren();
        String key = PREFIX + name;
        ModelPart existing = children.get(key);
        if (existing != null) return existing;

        MeshDefinition mesh = new MeshDefinition();
        PartDefinition piece = mesh.getRoot().addOrReplaceChild("piece", cubes, pose);
        ModelPart baked = piece.bake(64, 64);
        children.put(key, baked);
        return baked;
    }

    public static void setVisible(ModelPart parent, String name, boolean visible) {
        Map<String, ModelPart> children =
                ((ModelPartChildrenAccessor) (Object) parent).zeroHour$getChildren();
        ModelPart part = children.get(PREFIX + name);
        if (part != null) part.visible = visible;
    }
}

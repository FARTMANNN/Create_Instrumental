package com.createinstrumental.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * Jack's two-handed trumpet pose (models-src/trumpet_pose.bbmodel), converted from
 * Blockbench: x and y flip sign, y becomes 24 - y, x/y rotations flip sign.
 * Used whenever a trumpet is held in the main hand. Re-applied after vanilla's idle
 * sway, walking swing and attack swing (see HumanoidModelMixin) so the pose holds still.
 */
public final class TrumpetArmPose {
    private static final float DEG = Mth.DEG_TO_RAD;

    public static final EnumProxy<HumanoidModel.ArmPose> PROXY = new EnumProxy<>(
            HumanoidModel.ArmPose.class, true, (IArmPoseTransformer) TrumpetArmPose::apply);

    /** The entity posed most recently: its held trumpet is drawn next, so the renderer reads its valves. */
    public static LivingEntity lastPosed;

    public static void apply(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        lastPosed = entity;
        boolean right = arm == HumanoidArm.RIGHT;
        var holding = right ? model.rightArm : model.leftArm;
        var support = right ? model.leftArm : model.rightArm;
        float side = right ? 1F : -1F;

        // Holding arm: straight out, angled in a little.
        holding.xRot = -90F * DEG;
        holding.yRot = -17.5F * DEG * side;
        holding.zRot = 0F;

        // Supporting arm: crosses over and cradles the trumpet from below.
        support.x = 7.538F * side;
        support.y = -1.091F;
        support.z = -6.143F;
        support.xRot = -102.38F * DEG;
        support.yRot = 62.81F * DEG * side;
        support.zRot = 15.28F * DEG * side;
    }

    public static HumanoidModel.ArmPose get() {
        return PROXY.getValue();
    }

    private TrumpetArmPose() {}
}

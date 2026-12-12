package com.createinstrumental.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * Trombone pose (Claude's placeholder, for Jack to redo in Blockbench): the holding arm points
 * straight out on the slide brace and reaches forward as the slide goes out; the other arm
 * cradles the bell section under the mouthpiece, as in the trumpet pose.
 *
 * <p>The trombone is drawn from the holding hand, so when the arm reaches forward the whole
 * instrument would follow it. {@link TromboneRenderer} moves the body back by
 * {@link #lastSlideOffset} so only the slide travels with the hand.
 */
public final class TromboneArmPose {
    private static final float DEG = Mth.DEG_TO_RAD;

    /** Slide offset (model pixels, forward) used for the entity posed most recently. */
    public static float lastSlideOffset;

    public static final EnumProxy<HumanoidModel.ArmPose> PROXY = new EnumProxy<>(
            HumanoidModel.ArmPose.class, true, (IArmPoseTransformer) TromboneArmPose::apply);

    public static void apply(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        float offset = entity != null && entity == Minecraft.getInstance().player
                ? PlayingMode.slideOffsetPixels() : 0F;
        apply(model, arm, offset);
    }

    public static void apply(HumanoidModel<?> model, HumanoidArm arm, float slideOffset) {
        boolean right = arm == HumanoidArm.RIGHT;
        var holding = right ? model.rightArm : model.leftArm;
        var support = right ? model.leftArm : model.rightArm;
        float side = right ? 1F : -1F;

        holding.xRot = -90F * DEG;
        holding.yRot = -17.5F * DEG * side;
        holding.zRot = 0F;
        holding.z = -slideOffset;

        support.x = 7.538F * side;
        support.y = -1.091F;
        support.z = -6.143F;
        support.xRot = -102.38F * DEG;
        support.yRot = 62.81F * DEG * side;
        support.zRot = 15.28F * DEG * side;
        lastSlideOffset = slideOffset;
    }

    public static HumanoidModel.ArmPose get() {
        return PROXY.getValue();
    }

    private TromboneArmPose() {}
}
